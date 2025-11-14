package com.codewithmosh.store.mappers;


import com.codewithmosh.store.dtos.ResgisterUserRequest;
import com.codewithmosh.store.dtos.UpdateUserRequest;
import com.codewithmosh.store.dtos.UserDTO;
import com.codewithmosh.store.entities.Role;
import com.codewithmosh.store.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper
{
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    UserDTO toDto(User user);
    User toEntity(ResgisterUserRequest request);

    // --- Map khi cập nhật ---
    @Mapping(target = "role", expression = "java(mapRole(request.getRole(), user.getRole()))")
    void update(UpdateUserRequest request, @MappingTarget User user);

    // --- Custom method để convert String → Enum ---
    default Role mapRole(String roleString, Role currentRole) {
        if (roleString == null || roleString.isBlank()) {
            return currentRole; // giữ nguyên nếu không truyền
        }
        try {
            return Role.valueOf(roleString.toUpperCase()); // convert hợp lệ
        } catch (IllegalArgumentException ex) {
            return currentRole; // nếu frontend gửi sai (VD "admiin"), không đổi
        }
    }

}

