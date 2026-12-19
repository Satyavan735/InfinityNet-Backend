package com.infinitynet.Infinitynetbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NetworkConnectionRequest {
    private String status;
    private String alias;
}
