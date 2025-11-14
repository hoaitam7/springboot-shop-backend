package com.codewithmosh.store.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// DTO dùng cho cả Request (tạo/cập nhật) và Response (trả về)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDTO {

    // Sử dụng Byte, tương ứng với kiểu dữ liệu trong Entity
    private Byte id;

    // Tên của danh mục
    private String name;
}
