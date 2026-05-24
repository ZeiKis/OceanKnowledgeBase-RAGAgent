package com.zekai.aidemo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    
    private Long userId;
    
    private String username;
    
    private String account;
    
    private String token;

    private Integer role;

    private String message;
}
