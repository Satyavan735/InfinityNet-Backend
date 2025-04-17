package com.infinitynet.Infinitynetbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServerDetailsRequest {
    private String ipaddress;
    private String hostname;
    private String alias;
    private String status;
    private String serverType;
    private String service;
    private String mac;
    private String uptime;
    private String username;
    private String password;
}
