package com.infinitynet.Infinitynetbackend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "internet-recharge")
public class Recharge {
    @Id
    private String id;
    private String invoiceId;
    private String connectionId;
    private String razorpayPaymentId;
    private String razorpayOrderId;
    private String razorpaySignature;
    private String userId;
    private String status;
    private double amount;
    private String currency;
    private Date paymentDate;
    private Date dueDate;
    private String customerName;
    private String planName;
}
