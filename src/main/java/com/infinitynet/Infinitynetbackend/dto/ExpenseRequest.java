package com.infinitynet.Infinitynetbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseRequest {

    private double amount;
    private String type_of_expense;
    private Date date;
    private String created_by;
}
