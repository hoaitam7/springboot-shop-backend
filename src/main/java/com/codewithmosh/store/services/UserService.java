package com.codewithmosh.store.services;

import com.codewithmosh.store.dtos.ChangePasswordRequest;
import com.codewithmosh.store.dtos.UpdateUserRequest;
import com.codewithmosh.store.dtos.UserDTO;

import java.util.Optional;

public interface UserService {
    /**
     * Xóa người dùng theo ID.
     * @param id ID của người dùng cần xóa.
     * @return true nếu người dùng được tìm thấy và xóa thành công, false nếu không tìm thấy.
     */
    boolean deleteUser(Long id);
    Iterable<UserDTO> findAllUsers(String sort);
    // Phương thức mới: trả về Optional<UserDTO> để Service xử lý việc không tìm thấy
    Optional<UserDTO> findUserById(long id);
    Optional<UserDTO> updateUser(Long id, UpdateUserRequest request);
    ChangePasswordResult changePassword(Long id, ChangePasswordRequest request);
}