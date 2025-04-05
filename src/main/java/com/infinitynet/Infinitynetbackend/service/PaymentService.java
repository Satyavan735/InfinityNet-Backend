package com.infinitynet.Infinitynetbackend.service;

import com.infinitynet.Infinitynetbackend.dto.CreateOrderRequest;
import com.infinitynet.Infinitynetbackend.dto.PaymentVerificationRequest;
import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import com.infinitynet.Infinitynetbackend.model.NetworkConnection;
import com.infinitynet.Infinitynetbackend.repository.BillingDetailRepository;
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

    public PaymentService(@Value("${razorpay.key.id}") String razorpayKeyId, @Value("${razorpay.key.secret}") String razorpayKeySecret,BillingDetailRepository billingDetailRepository,NetworkConnectionRepository networkConnectionRepository) throws RazorpayException {

        this.razorpayKeyId = razorpayKeyId;
        this.razorpayKeySecret = razorpayKeySecret;
        this.razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
        this.billingDetailRepository=billingDetailRepository;
        this.networkConnectionRepository=networkConnectionRepository;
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

                //1. Save Network Connection
                saveNetworkConnection(invoiceId,connectionId,personalDetails,addressDetails,planDetails);
                //2. Save Billing Details
                saveBillingDetails(invoiceId,request,personalDetails,planDetails,addressDetails);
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
                                    Map<String, Object> planDetails) {
        NetworkConnection connection=new NetworkConnection();
        connection.setInvoiceId(invoiceId);
        connection.setConnectionId(connectionId);
        connection.setConnectionDate(new Date());
        connection.setStatus("active");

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
        connection.setPlanFeatures(((List<String>) planDetails.get("description")).toArray(new String[0]));
        networkConnectionRepository.save(connection);
    }

    private void saveBillingDetails(String invoiceId, PaymentVerificationRequest request,
                                       Map<String, Object> personalDetails,
                                       Map<String, Object> planDetails,
                                       Map<String, Object> addressDetails) {
        BillingDetail billingDetail=new BillingDetail();
        billingDetail.setInvoiceId(invoiceId);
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
        billingDetailRepository.save(billingDetail);

    }

    private Date calculateDueDate() {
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
}
