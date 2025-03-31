package com.infinitynet.Infinitynetbackend.service;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String message;
    private String token;
    private String role;
    private UserDTO user_data;
}

