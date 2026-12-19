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
@Document(collection = "server_details")
public class ServerDetails {
    @Id
    private String id;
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
