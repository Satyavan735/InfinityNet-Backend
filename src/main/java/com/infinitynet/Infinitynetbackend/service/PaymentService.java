package com.infinitynet.Infinitynetbackend.service;

import com.infinitynet.Infinitynetbackend.dto.CreateOrderRequest;
import com.infinitynet.Infinitynetbackend.dto.PaymentVerificationRequest;
import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import com.infinitynet.Infinitynetbackend.model.NetworkConnection;
import com.infinitynet.Infinitynetbackend.model.Recharge;
import com.infinitynet.Infinitynetbackend.repository.BillingDetailRepository;
import com.infinitynet.Infinitynetbackend.repository.InternetRechargeRepository;
import com.infinitynet.Infinitynetbackend.repository.NetworkConnectionRepository;
import com.infinitynet.Infinitynetbackend.util.RazorpaySignatureValidator;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.bson.internal.BsonUtil;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PaymentService {
//    @Value("${razorpay-key-id}")
//    private String razorpayKeyId;
//
//    @Value("${razorpay-key-secret}")
//    private String razorpayKeySecret;
    private final String razorpayKeyId;
    private final String razorpayKeySecret;
    private final RazorpayClient razorpayClient;
    private final BillingDetailRepository billingDetailRepository;
    private final NetworkConnectionRepository networkConnectionRepository;
    private  final InternetRechargeRepository internetRechargeRepository;
    public PaymentService(@Value("${razorpay.key.id}") String razorpayKeyId, @Value("${razorpay.key.secret}") String razorpayKeySecret,BillingDetailRepository billingDetailRepository,NetworkConnectionRepository networkConnectionRepository,InternetRechargeRepository internetRechargeRepository) throws RazorpayException {

        this.razorpayKeyId = razorpayKeyId;
        this.razorpayKeySecret = razorpayKeySecret;
        this.razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
        this.billingDetailRepository=billingDetailRepository;
        this.networkConnectionRepository=networkConnectionRepository;
        this.internetRechargeRepository=internetRechargeRepository;
        System.out.println("Secret Key"+razorpayKeySecret);
        System.out.println("Secret Id"+razorpayKeyId);

    }

    public Map<String,Object> createOrder(CreateOrderRequest request)throws RazorpayException {
//        RazorpayClient razorpay=new RazorpayClient(razorpayKeyId,razorpayKeySecret);
        JSONObject orderRequest=new JSONObject();
        orderRequest.put("amount",request.getAmount()*100);//amount in paise
        orderRequest.put("currency",request.getCurrency());
        orderRequest.put("receipt",request.getReceipt());
        orderRequest.put("payment_capture",1);

        if(request.getNotes()!=null){
            orderRequest.put("notes",new JSONObject(request.getNotes()));
        }
        Order order=razorpayClient.orders.create(orderRequest);
        Map<String,Object> response=new HashMap<>();
        response.put("id",order.get("id"));
        response.put("amount",order.get("amount"));
        response.put("currency",order.get("currency"));
        response.put("status",order.get("status"));
        return response;
    }

    public Map<String,Object> verifyPayment(PaymentVerificationRequest request){
        Map<String,Object> response=new HashMap<>();
        try {
            //Create JSON object for verification
            JSONObject verificationData=new JSONObject();
            verificationData.put("razorpay_payment_id",request.getRazorpay_payment_id());
            verificationData.put("razorpay_order_id",request.getRazorpay_order_id());
            verificationData.put("razorpay_signature",request.getRazorpay_signature());

            //Verify using Razorpay SDK
            boolean isValid= Utils.verifyPaymentSignature(verificationData,this.razorpayKeySecret);

            if(isValid){
                //Generate IDs
                String invoiceId="INV"+UUID.randomUUID().toString().substring(0,8);
                String connectionId="CON"+UUID.randomUUID().toString().substring(0,8);
                //Extract form data
                Map<String,Object> personalDetails=(Map<String, Object>) request.getFormData().get("personalDetails");
                Map<String,Object> addressDetails=(Map<String, Object>) request.getFormData().get("addressDetails");
                Map<String,Object> planDetails=request.getPlanDetails();
                String user_id=request.getUser_id();

                //1. Save Network Connection
                saveNetworkConnection(invoiceId,connectionId,personalDetails,addressDetails,planDetails,user_id);
                //2. Save Billing Details
                saveBillingDetails(invoiceId,connectionId,user_id,request,personalDetails,planDetails,addressDetails);


                response.put("success",true);
                response.put("message","Payment verified and data stored successfully");
                response.put("invoiceId",invoiceId);
                response.put("connectionId",connectionId);
            }else {
                response.put("success",false);
                response.put("message","Payment verification failed: invalid signature");
            }

        } catch (Exception e) {
            response.put("success",false);
            response.put("message","Payment verification error:"+e.getMessage());
            e.printStackTrace();
        }
        return response;
    }

    private void saveNetworkConnection(String invoiceId, String connectionId,
                                    Map<String, Object> personalDetails,
                                    Map<String, Object> addressDetails,
                                    Map<String, Object> planDetails,String user_id) {
        NetworkConnection connection=new NetworkConnection();

        connection.setUserId(user_id);
        connection.setInvoiceId(invoiceId);
        connection.setConnectionId(connectionId);
        connection.setConnectionDate(new Date());
        connection.setStatus("Pending");
        connection.setPaymentDate(new Date());
        connection.setDueDate(calculateDueDate());
        //Personal Details
        connection.setCustomerName(personalDetails.get("name").toString());
        connection.setEmail(personalDetails.get("email").toString());
        connection.setPhone(personalDetails.get("phone").toString());
        connection.setAlternateNumber(personalDetails.get("alternate_number").toString());

        //Address Details
        connection.setAddress(addressDetails.get("address").toString());
        connection.setHouseNo(addressDetails.get("house_no").toString());
        connection.setCity(addressDetails.get("city").toString());
        connection.setState(addressDetails.get("state").toString());
        connection.setZip(addressDetails.get("zip").toString());
        connection.setCountry(addressDetails.get("country").toString());
        connection.setDistrict(addressDetails.get("district").toString());
        connection.setTal(addressDetails.get("tal").toString());
        connection.setFloor(addressDetails.get("floor").toString());
        connection.setSaveAddress(addressDetails.get("saveAddress").toString());
        //Plan Details
        connection.setPlanName(planDetails.get("title").toString());
        connection.setPlanPrice(planDetails.get("price").toString());
        connection.setSecuritydeposit(planDetails.get("securityDeposit").toString());
        connection.setPlanFeatures(((List<String>) planDetails.get("description")).toArray(new String[0]));
        networkConnectionRepository.save(connection);
    }

    private void saveBillingDetails(String invoiceId, String connectionId,String user_id, PaymentVerificationRequest request,
                                       Map<String, Object> personalDetails,
                                       Map<String, Object> planDetails,
                                       Map<String, Object> addressDetails) {
        BillingDetail billingDetail=new BillingDetail();
        billingDetail.setInvoiceId(invoiceId);
        billingDetail.setConnectionId(connectionId);
        billingDetail.setUserId(user_id);
        billingDetail.setRazorpayPaymentId(request.getRazorpay_payment_id());
        billingDetail.setRazorpayOrderId(request.getRazorpay_order_id());
        billingDetail.setRazorpaySignature(request.getRazorpay_signature());
        billingDetail.setStatus("paid");
        billingDetail.setAmount(Double.parseDouble(planDetails.get("price").toString().replaceAll("[^\\d.]", "")));
        billingDetail.setCurrency("INR");
        billingDetail.setPaymentDate(new Date());
        billingDetail.setDueDate(calculateDueDate());
        billingDetail.setCustomerName(personalDetails.get("name").toString());
        billingDetail.setCustomerEmail(personalDetails.get("email").toString());
        billingDetail.setPlanName(planDetails.get("title").toString());
        billingDetail.setSecurityDeposit(planDetails.get("securityDeposit").toString());
        //Format  billing address
        String billingAddress=String.format("%s, %s, %s, %s, %s - %s",
                addressDetails.get("house_no"),
                addressDetails.get("address"),
                addressDetails.get("city"),
                addressDetails.get("state"),
                addressDetails.get("country"),
                addressDetails.get("zip")
                );
        billingDetail.setBillingAddress(billingAddress);
        billingDetail.setPaymentType("purchased");
        billingDetailRepository.save(billingDetail);
        Recharge recharge=new Recharge();

        recharge.setInvoiceId(invoiceId);
        recharge.setConnectionId(connectionId);
        recharge.setUserId(user_id);
        recharge.setRazorpayPaymentId(request.getRazorpay_payment_id());
        recharge.setRazorpayOrderId(request.getRazorpay_order_id());
        recharge.setRazorpaySignature(request.getRazorpay_signature());
        recharge.setStatus("paid");
        recharge.setAmount(Double.parseDouble(planDetails.get("price").toString().replaceAll("[^\\d.]", "")));
        recharge.setCurrency("INR");
        recharge.setPaymentDate(new Date());
        recharge.setDueDate(calculateDueDate());
        recharge.setCustomerName(personalDetails.get("name").toString());
        recharge.setPlanName(planDetails.get("title").toString());

        internetRechargeRepository.save(recharge);

    }

    public Date calculateDueDate() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, 1); // Due after 1 month
        return calendar.getTime();
    }
    //Get connection details by connection ID
    public NetworkConnection getConnectionDetails(String connectionId){
        return networkConnectionRepository.findByConnectionId(connectionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Connection not found with id: " + connectionId));
    }
    //Get combined invoice and connection details
    public Map<String,Object> getInvoiceDetails(String invoiceId){
        BillingDetail billing=billingDetailRepository.findByInvoiceId(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Invoice not found with id: " + invoiceId));
        NetworkConnection connection = networkConnectionRepository.findByInvoiceId(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Connection not found for invoice: " + invoiceId));

        Map<String, Object> response = new HashMap<>();
        response.put("billing", billing);
        response.put("connection", connection);
        return response;
    }

    //#############################
    public Map<String,Object> createUpgradeOrder(CreateOrderRequest request, String existingConnectionId) throws RazorpayException {
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", request.getAmount()*100); // amount in paise
        orderRequest.put("currency", request.getCurrency());
        orderRequest.put("receipt", request.getReceipt());
        orderRequest.put("payment_capture", 1);

        // Add metadata to identify this as an upgrade
        JSONObject notes = new JSONObject();
        notes.put("type", "upgrade");
        notes.put("existing_connection_id", existingConnectionId);
        orderRequest.put("notes", notes);

        Order order = razorpayClient.orders.create(orderRequest);

        Map<String,Object> response = new HashMap<>();
        response.put("id", order.get("id"));
        response.put("amount", order.get("amount"));
        response.put("currency", order.get("currency"));
        response.put("status", order.get("status"));
        return response;
    }

    public Map<String,Object> verifyUpgradePayment(PaymentVerificationRequest request) {
        Map<String,Object> response = new HashMap<>();
        try {
            // Verify payment signature
            JSONObject verificationData = new JSONObject();
            verificationData.put("razorpay_payment_id", request.getRazorpay_payment_id());
            verificationData.put("razorpay_order_id", request.getRazorpay_order_id());
            verificationData.put("razorpay_signature", request.getRazorpay_signature());

            boolean isValid = Utils.verifyPaymentSignature(verificationData, this.razorpayKeySecret);

            if(isValid) {
                // Get the existing connection details from notes
//                JSONObject orderNotes = request.getNotes();
//                String existingConnectionId = orderNotes.getString("existing_connection_id");
                // Get the existing connection ID - now from the request object directly
                String existingConnectionId = request.getExisting_connection_id();
                // Get the existing connection
                NetworkConnection existingConnection = networkConnectionRepository
                        .findByConnectionId(existingConnectionId)
                        .orElseThrow(() -> new RuntimeException("Existing connection not found"));

                // Generate new invoice ID
                String newInvoiceId = "INV" + UUID.randomUUID().toString().substring(0,8);

                // 1. Update Network Connection
                updateNetworkConnectionForUpgrade(
                        existingConnection,
                        newInvoiceId,
                        request.getPlanDetails()
                );

                // 2. Save Billing Details for upgrade
                saveUpgradeBillingDetails(
                        newInvoiceId,
                        request,
                        existingConnection,
                        request.getPlanDetails()
                );

                response.put("success", true);
                response.put("message", "Payment verified and plan upgraded successfully");
                response.put("invoiceId", newInvoiceId);
                response.put("connectionId", existingConnectionId);
            } else {
                response.put("success", false);
                response.put("message", "Payment verification failed: invalid signature");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Payment verification error: " + e.getMessage());
            e.printStackTrace();
        }
        return response;
    }

    private void updateNetworkConnectionForUpgrade(
            NetworkConnection existingConnection,
            String newInvoiceId,
            Map<String, Object> planDetails
    ) {
        // Update only the fields that change during upgrade
        existingConnection.setInvoiceId(newInvoiceId);
        existingConnection.setConnectionDate(new Date());
        existingConnection.setPaymentDate(new Date());
        existingConnection.setDueDate(calculateDueDate());
        existingConnection.setStatus("Plan Upgraded");
        existingConnection.setPlanName(planDetails.get("title").toString());
        existingConnection.setPlanPrice(planDetails.get("price").toString());
        existingConnection.setSecuritydeposit(planDetails.get("securityDeposit").toString());
        existingConnection.setPlanFeatures(
                ((List<String>) planDetails.get("description")).toArray(new String[0])
        );

        networkConnectionRepository.save(existingConnection);
    }

    private void saveUpgradeBillingDetails(
            String newInvoiceId,
            PaymentVerificationRequest request,
            NetworkConnection existingConnection,
            Map<String, Object> planDetails
    ) {
        BillingDetail billingDetail = new BillingDetail();
        billingDetail.setInvoiceId(newInvoiceId);
        billingDetail.setConnectionId(existingConnection.getConnectionId());
        billingDetail.setUserId(existingConnection.getUserId());
        billingDetail.setRazorpayPaymentId(request.getRazorpay_payment_id());
        billingDetail.setRazorpayOrderId(request.getRazorpay_order_id());
        billingDetail.setRazorpaySignature(request.getRazorpay_signature());
        billingDetail.setStatus("paid");
        billingDetail.setAmount(Double.parseDouble(
                planDetails.get("price").toString().replaceAll("[^\\d.]", "")));
        billingDetail.setCurrency("INR");
        billingDetail.setPaymentDate(new Date());
        billingDetail.setDueDate(calculateDueDate());
        billingDetail.setCustomerName(existingConnection.getCustomerName());
        billingDetail.setCustomerEmail(existingConnection.getEmail());
        billingDetail.setPlanName(planDetails.get("title").toString());
        billingDetail.setSecurityDeposit(planDetails.get("securityDeposit").toString());
        // Format billing address from existing connection
        String billingAddress = String.format("%s, %s, %s, %s, %s - %s",
                existingConnection.getHouseNo(),
                existingConnection.getAddress(),
                existingConnection.getCity(),
                existingConnection.getState(),
                existingConnection.getCountry(),
                existingConnection.getZip()
        );
        billingDetail.setBillingAddress(billingAddress);

        // Mark as upgrade payment
        billingDetail.setPaymentType("upgrade");

        billingDetailRepository.save(billingDetail);

        Recharge recharge=new Recharge();
        recharge.setInvoiceId(newInvoiceId);
        recharge.setConnectionId(existingConnection.getConnectionId());
        recharge.setUserId(existingConnection.getUserId());
        recharge.setRazorpayPaymentId(request.getRazorpay_payment_id());
        recharge.setRazorpayOrderId(request.getRazorpay_order_id());
        recharge.setRazorpaySignature(request.getRazorpay_signature());
        recharge.setStatus("paid");
        recharge.setAmount(Double.parseDouble(
                planDetails.get("price").toString().replaceAll("[^\\d.]", "")));
        recharge.setCurrency("INR");
        recharge.setPaymentDate(new Date());
        recharge.setDueDate(calculateDueDate());
        recharge.setCustomerName(existingConnection.getCustomerName());
        recharge.setPlanName(planDetails.get("title").toString());
        internetRechargeRepository.save(recharge);
    }
}
