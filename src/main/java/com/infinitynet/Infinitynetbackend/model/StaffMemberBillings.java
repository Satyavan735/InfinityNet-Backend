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
@Document(collection = "staff_members_billings")
public class StaffMemberBillings {
    @Id
    private String id;
    private String staffid;
    private String staffname;
    private String invoiceId;
    private String amount;
    private Date   date;
    private String paymentStatus;

}
