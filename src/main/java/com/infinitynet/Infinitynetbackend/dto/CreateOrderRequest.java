package com.infinitynet.Infinitynetbackend.dto;

import lombok.Data;

import java.util.Map;

@Data
public class CreateOrderRequest {
    private int amount;
    private String currency;
    private String receipt;
    private Map<String,String> notes;
}
