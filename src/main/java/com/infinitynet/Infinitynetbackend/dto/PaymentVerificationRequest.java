package com.infinitynet.Infinitynetbackend.dto;

import lombok.Data;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

@Data
public class PaymentVerificationRequest {
    private String razorpay_payment_id;
    private String razorpay_order_id;
    private String razorpay_signature;
    private String user_id;
//    private JSONObject notes; // Add this field
    private String existing_connection_id;

    private Map<String, Object> formData=new HashMap<>();;
    private Map<String,Object> planDetails=new HashMap<>();
}
