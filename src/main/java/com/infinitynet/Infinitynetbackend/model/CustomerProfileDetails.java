package com.infinitynet.Infinitynetbackend.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "customer_profile_details")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerProfileDetails {
    @Id
    private String id;
    private String name;
    private String email;
    private String profileImagePath; // Stores GridFS File ID
    private String phone;
    private String alternateNumber;
    private String district;
    private String tal;
    private String area;
    private String houseNo;
    private String floor;
    private String extra;
}
