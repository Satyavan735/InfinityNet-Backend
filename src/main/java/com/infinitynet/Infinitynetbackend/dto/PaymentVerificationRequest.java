package com.infinitynet.Infinitynetbackend.dto;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class PaymentVerificationRequest {
    private String razorpay_payment_id;
    private String razorpay_order_id;
    private String razorpay_signature;
    private Map<String, Object> formData=new HashMap<>();;
    private Map<String,Object> planDetails=new HashMap<>();
}
