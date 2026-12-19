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
@Document(collection = "complaint_details")
public class ConnectionIssue {
    @Id
    private String id;
    private String connectionId;
    private String userId;
    private String customerName;
    private String customerEmail;
    private String issue;
    private String status;
    private Date   date;
    private String staff;

}
