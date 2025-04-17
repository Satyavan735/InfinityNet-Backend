package com.infinitynet.Infinitynetbackend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "staff_details")
public class StaffDetails {
    @Id
    private String id;
    private String name;
    private String email;
    private String phone;
    private String username;
}
