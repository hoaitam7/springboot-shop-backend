package com.codewithmosh.store.services;

import com.codewithmosh.store.dtos.LoginRequest;
import com.codewithmosh.store.dtos.LoginResponse;
import com.codewithmosh.store.dtos.ResgisterUserRequest; // Sử dụng tên DTO chính xác
import com.codewithmosh.store.entities.Role; // 🛑 ĐÃ THÊM IMPORT ROLE
import com.codewithmosh.store.entities.User;
import com.codewithmosh.store.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@AllArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    // Sử dụng ResgisterUserRequest
    public User register(ResgisterUserRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());

        // MÃ HÓA MẬT KHẨU
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setRole(Role.CUSTOMER);

        return userRepository.save(user);
    }

    public LoginResponse authenticateAndGetToken(LoginRequest request) {

        // 1. Xác thực bằng AuthenticationManager
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        if (authentication.isAuthenticated()) {
            // 2. Lấy User Entity từ DB
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new UsernameNotFoundException(
                            "User not found for email: " + request.getEmail()
                    ));

            // 3. Tạo JWT Token
            String token = jwtService.generateToken(user);

            // 4. Trả về LoginResponse
            return LoginResponse.builder()
                    .token(token)
                    .id(user.getId())
                    .name(user.getName())
                    .email(user.getEmail())
                    .role(user.getRole().name())
                    .phoneNumber(user.getPhoneNumber())
                    .defaultAddress(user.getDefaultAddress())// Lấy tên Enum dưới dạng String
                    .build();
        } else {
            throw new RuntimeException("Xác thực thất bại");
        }
    }
}
