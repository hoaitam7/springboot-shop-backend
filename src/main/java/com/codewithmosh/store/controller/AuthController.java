package com.codewithmosh.store.controller;

import com.codewithmosh.store.dtos.LoginRequest;
import com.codewithmosh.store.dtos.LoginResponse;
// Import Service chứa logic Auth
import  com.codewithmosh.store.dtos.ResgisterUserRequest;
import com.codewithmosh.store.services.AuthService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/auth") // Đặt base URL là /auth
public class AuthController {

    private final AuthService authService;
    // Giả định bạn đã tạo AuthService để chứa logic xác thực và JWT

    /**
     * Endpoint: POST /auth/login
     * Dùng để xác thực người dùng (email và password) và trả về Token JWT.
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        // 1. Gọi Service để xác thực và lấy Token
        LoginResponse response = authService.authenticateAndGetToken(request);

        // 2. Trả về 200 OK kèm theo Token và thông tin User
        // Nếu xác thực thất bại, Service (hoặc lớp Security) sẽ tự động ném ra lỗi 401
        return ResponseEntity.ok(response);
    }

    // Bạn cũng có thể đặt endpoint đăng ký tại đây nếu muốn:
    // Endpoint Đăng ký
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody ResgisterUserRequest request) {
        authService.register(request);
        return ResponseEntity.ok("User registered successfully");
    }
    // @PostMapping("/register")
    // public ResponseEntity<?> register(@RequestBody ResgisterUserRequest request) { ... }
}