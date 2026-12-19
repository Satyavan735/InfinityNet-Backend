package com.infinitynet.Infinitynetbackend.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Document(collection = "billing_details")
public class BillingDetail {
    @Id
    private String id;
    private String invoiceId;
    private String connectionId;
    private String userId;
    private String razorpayPaymentId;
    private String razorpayOrderId;
    private String razorpaySignature;
    private String status;
    private double amount;
    private String currency;
    private Date paymentDate;
    private Date dueDate;
    private String customerName;
    private String customerEmail;
    private String planName;
    private String billingAddress;
    private String paymentType;
    private String securityDeposit;
}
