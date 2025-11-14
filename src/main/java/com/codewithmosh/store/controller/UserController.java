package com.codewithmosh.store.controller;


import com.codewithmosh.store.dtos.ChangePasswordRequest;
import com.codewithmosh.store.dtos.ResgisterUserRequest;
import com.codewithmosh.store.dtos.UpdateUserRequest;
import com.codewithmosh.store.dtos.UserDTO;
import com.codewithmosh.store.mappers.UserMapper;
import com.codewithmosh.store.repositories.UserRepository;
import com.codewithmosh.store.services.ChangePasswordResult;
import com.codewithmosh.store.services.UserService;
import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Set;

import static com.codewithmosh.store.services.ChangePasswordResult.*;

@RestController
@AllArgsConstructor
@RequestMapping("/users")

public class UserController {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserService userService; // Inject Service vào Controller

    // Lấy tất cả người dùng
    @GetMapping()
    public Iterable<UserDTO> getAllUsers(
            // Chỉ xử lý việc lấy tham số từ URL
            @RequestParam(required = false, defaultValue = "name", name = "sort") String sort
    ) {
        // Gọi Service để thực hiện toàn bộ logic nghiệp vụ
        return userService.findAllUsers(sort);
    }

    // Lấy 1 người dùng theo ID
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable long id) {
        // 1. Gọi Service để lấy dữ liệu. Service trả về Optional<UserDTO>
        var userDtoOptional = userService.findUserById(id);
        // 2. Logic HTTP: kiểm tra và trả về mã trạng thái
        if (userDtoOptional.isEmpty()) { // Tức là không tìm thấy người dùng
            return ResponseEntity.notFound().build(); // Trả về 404 Not Found
        }
        // 3. Trả về 200 OK với UserDTO
        return ResponseEntity.ok(userDtoOptional.get());
    }

    //tạo 1 người dùng
    @PostMapping
    public ResponseEntity<UserDTO> createUser(
            @RequestBody ResgisterUserRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        var user = userMapper.toEntity(request);
        userRepository.save(user);
        var userDTO = userMapper.toDto(user);
        var uri = uriBuilder.path("/users/{id}").buildAndExpand(user.getId()).toUri();
        return ResponseEntity.created(uri).body(userDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable(name = "id") Long id,
            @RequestBody UpdateUserRequest request
    ){
        // 1. Gọi Service để thực hiện toàn bộ logic nghiệp vụ (tìm kiếm, cập nhật, lưu)
        var updatedUserDtoOptional = userService.updateUser(id, request);
        // 2. Xử lý kết quả trả về từ Service
        if (updatedUserDtoOptional.isEmpty()) {
            return ResponseEntity.notFound().build(); // Trả về 404 nếu không tìm thấy ID
        }
        // Trả về 200 OK kèm theo DTO của người dùng đã được cập nhật
        return ResponseEntity.ok(updatedUserDtoOptional.get());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id){
        // 1. Gọi Service để thực hiện logic xóa
        boolean isDeleted = userService.deleteUser(id);
        // 2. Xử lý kết quả trả về từ Service
        if (!isDeleted) {
            return ResponseEntity.notFound().build(); // Trả về 404 Not Found
        }
        // Trả về 204 No Content, đây là mã chuẩn cho DELETE thành công
        return ResponseEntity.noContent().build();
    }
    //change pass
    @PostMapping("/{id}/change-password")
    public ResponseEntity<Void> changePassword(
            @PathVariable Long id,
            @RequestBody ChangePasswordRequest request
    ) {
        // 1. Gọi Service để thực hiện logic
        ChangePasswordResult result = userService.changePassword(id, request);

        // 2. Xử lý kết quả trả về
        return switch (result) {
            case SUCCESS -> ResponseEntity.noContent().build(); // 204 No Content
            case USER_NOT_FOUND -> ResponseEntity.notFound().build(); // 404 Not Found
            case INVALID_OLD_PASSWORD -> new ResponseEntity<>(HttpStatus.UNAUTHORIZED); // 401 Unauthorized
        };
    }
}
