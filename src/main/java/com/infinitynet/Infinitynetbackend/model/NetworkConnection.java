package com.infinitynet.Infinitynetbackend.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Document(collection = "network_connections")
public class NetworkConnection {
    @Id
    private String id;
    private String invoiceId;
    private String connectionId;
    private String userId;
    private Date connectionDate;
    private String status;// "active", "inactive", "pending"
    private Date paymentDate;
    private Date dueDate;
    //Personal Details
    private String customerName;
    private String email;
    private String phone;
    private String alternateNumber;

    //Address details
    private String address;
    private String houseNo;
    private String city;
    private String state;
    private String zip;
    private String country;
    private String district;
    private String tal;
    private String floor;
    private String saveAddress;


    //Plan details
    private String planName;
    private String planPrice;
    private String securitydeposit;
    private String[] planFeatures;
    //server details
    private String alias;
}
