package com.infinitynet.Infinitynetbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IssueRequest {

    private String connectionId;
    private String userId;
    private String customerName;
    private String customerEmail;
    private String issue;
    private String status;
    private String Date;
    private String staff;
}
