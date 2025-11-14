package com.codewithmosh.store.dtos;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private String token;
    private Long id;
    private String name;
    private String email;
    private String role; 
    private  String phoneNumber;
    private String defaultAddress;// Role của người dùng
    // Có thể thêm các thông tin khác (ví dụ: phone, defaultAddress)
}