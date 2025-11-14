package com.codewithmosh.store.services.impl;

import com.codewithmosh.store.dtos.ChangePasswordRequest;
import com.codewithmosh.store.dtos.UpdateUserRequest;
import com.codewithmosh.store.dtos.UserDTO;
import com.codewithmosh.store.entities.User;
import com.codewithmosh.store.mappers.UserMapper;
import com.codewithmosh.store.repositories.UserRepository;
import com.codewithmosh.store.services.ChangePasswordResult;
import com.codewithmosh.store.services.UserService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

@Service // Đánh dấu đây là Service Component của Spring
@AllArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper; // Entity -> DTO

    @Override
    public Iterable<UserDTO> findAllUsers(String sort) {
        // 1. Logic kiểm tra và chuẩn hóa tham số sắp xếp
        if (!Set.of("name", "email").contains(sort)) {
            sort = "name";
        }
        // 2. Gọi Repository để lấy dữ liệu đã được sắp xếp
        // Đây là business logic: sắp xếp dữ liệu
        return userRepository.findAll(Sort.by(sort))
                .stream()
                // 3. Logic chuyển đổi từ Entity sang DTO
                .map(userMapper::toDto)
                .toList();
    }

    @Override
    public Optional<UserDTO> findUserById(long id) {
        // Logic nghiệp vụ:
        // 1. Gọi Repository để tìm kiếm Entity
        // 2. Nếu tìm thấy, chuyển Entity sang DTO
        // 3. Trả về Optional<UserDTO>
        return userRepository.findById(id)
                .map(userMapper::toDto); // Dùng .map() của Optional để chuyển đổi nếu có
    }

    @Override
    public Optional<UserDTO> updateUser(Long id, UpdateUserRequest request) {
        // 1. Tìm kiếm Entity
        return userRepository.findById(id)
                .map(user -> {
                    // 2. Logic cập nhật: Ánh xạ dữ liệu từ Request vào Entity đã tìm thấy
                    userMapper.update(request, user);
                    // 3. Logic lưu thay đổi vào DB (và nhận về Entity đã lưu)
                    userRepository.save(user);
                    // 4. Chuyển Entity đã lưu thành DTO để trả về
                    return userMapper.toDto(user);
                });
        // Nếu findById(id) không tìm thấy, Optional sẽ rỗng (empty)
    }

    public boolean deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return true;
        }
        return false;
    }


    @Override
    public ChangePasswordResult changePassword(Long id, ChangePasswordRequest request) {
        // 1. Tìm kiếm Entity
        var user = userRepository.findById(id).orElse(null);

        if (user == null) {
            return ChangePasswordResult.USER_NOT_FOUND;
        }

        // 2. Logic Xác thực (Sử dụng PasswordEncoder.matches() trong thực tế)
        // Hiện tại dùng so sánh chuỗi đơn giản như code của bạn:
        if (!user.getPassword().equals(request.getOldPassword())) {
            // Nếu mật khẩu cũ không khớp
            return ChangePasswordResult.INVALID_OLD_PASSWORD;
        }

        // 3. Logic Cập nhật mật khẩu (và mã hóa mật khẩu mới trong thực tế)
        // user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPassword(request.getNewPassword());

        // 4. Lưu thay đổi
        userRepository.save(user);

        return ChangePasswordResult.SUCCESS;
    }


}
