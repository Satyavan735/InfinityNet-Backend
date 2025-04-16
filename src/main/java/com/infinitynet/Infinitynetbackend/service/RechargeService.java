package com.infinitynet.Infinitynetbackend.service;

import com.infinitynet.Infinitynetbackend.dto.PaymentVerificationRequest;
import com.infinitynet.Infinitynetbackend.model.NetworkConnection;
import com.infinitynet.Infinitynetbackend.model.Recharge;
import com.infinitynet.Infinitynetbackend.repository.BillingDetailRepository;
import com.infinitynet.Infinitynetbackend.repository.InternetRechargeRepository;
import com.infinitynet.Infinitynetbackend.repository.NetworkConnectionRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RechargeService {
    private final String razorpayKeyId;
    private final String razorpayKeySecret;
    private final RazorpayClient razorpayClient;
    private InternetRechargeRepository internetRechargeRepository;
    private final NetworkConnectionRepository networkConnectionRepository;
    private PaymentService paymentService;
    public RechargeService(@Value("${razorpay.key.id}") String razorpayKeyId, @Value("${razorpay.key.secret}") String razorpayKeySecret,  InternetRechargeRepository internetRechargeRepository,PaymentService paymentService,NetworkConnectionRepository networkConnectionRepository) throws RazorpayException {

        this.razorpayKeyId = razorpayKeyId;
        this.razorpayKeySecret = razorpayKeySecret;
        this.razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
        this.paymentService=paymentService;
        this.internetRechargeRepository=internetRechargeRepository;
        this.networkConnectionRepository=networkConnectionRepository;
        System.out.println("Secret Key"+razorpayKeySecret);
        System.out.println("Secret Id"+razorpayKeyId);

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
                String invoiceId="INV"+ UUID.randomUUID().toString().substring(0,8);
                String existingConnectionId = request.getExisting_connection_id();
                // Get the existing connection
                NetworkConnection existingConnection = networkConnectionRepository
                        .findByConnectionId(existingConnectionId)
                        .orElseThrow(() -> new RuntimeException("Existing connection not found"));

                String user_id=request.getUser_id();

                //1. Save Recharge
                saveRecharge(invoiceId,existingConnection,user_id,request);
                // 1. Update Network Connection
                updateNetworkConnection(existingConnection);

                response.put("success",true);
                response.put("message","Payment verified and data stored successfully");
                response.put("invoiceId",invoiceId);
                response.put("connectionId",existingConnectionId);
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

    private void updateNetworkConnection(NetworkConnection existingConnection) {
        existingConnection.setPaymentDate(new Date());
        existingConnection.setDueDate(paymentService.calculateDueDate());
        existingConnection.setStatus("Active");
        networkConnectionRepository.save(existingConnection);
    }

    private void saveRecharge(String invoiceId,NetworkConnection existingConnection, String user_id,PaymentVerificationRequest request) {
        Recharge recharge=new Recharge();

        recharge.setInvoiceId(invoiceId);
        recharge.setConnectionId(existingConnection.getConnectionId());
        recharge.setUserId(user_id);
        recharge.setRazorpayPaymentId(request.getRazorpay_payment_id());
        recharge.setRazorpayOrderId(request.getRazorpay_order_id());
        recharge.setRazorpaySignature(request.getRazorpay_signature());
        recharge.setStatus("paid");
        recharge.setAmount(Double.parseDouble(existingConnection.getPlanPrice().replaceAll("[^\\d.]", "")));
        recharge.setCurrency("INR");
        recharge.setPaymentDate(new Date());
        recharge.setDueDate(paymentService.calculateDueDate());
        recharge.setCustomerName(existingConnection.getCustomerName());
        recharge.setPlanName(existingConnection.getPlanName());

        internetRechargeRepository.save(recharge);
    }

}
