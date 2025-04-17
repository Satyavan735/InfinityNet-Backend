package com.infinitynet.Infinitynetbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StaffMemberBillingsRequest {
    private String staffid;
    private String staffname;
    private String invoiceId;
    private String amount;
    private Date date;
    private String paymentStatus;
}

