package com.codewithmosh.store.dtos;


import com.codewithmosh.store.entities.Role;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;


//class DTO tránh hiển thị các thông tin nhạy cảm được ánh xạ với entity User
@AllArgsConstructor
@Getter
public class UserDTO {
    private Long id;
    private String name;
    private String email;
    @JsonFormat(pattern = "yyyy-MM-dd HH-mm-ss")
    private LocalDateTime createdAt;
    private Role role;
    @JsonIgnore //không đọc thuộc tính mật khẩu
    private String password;
}
