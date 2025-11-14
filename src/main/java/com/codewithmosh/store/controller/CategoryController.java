package com.codewithmosh.store.controller;

import com.codewithmosh.store.dtos.CategoryDTO;
import com.codewithmosh.store.services.CategoryService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/categories")
@AllArgsConstructor

public class CategoryController {

    private final CategoryService categoryService;


    // --- READ OPERATIONS ---

    /**
     * GET /categories: Lấy tất cả các danh mục.
     */
    @GetMapping
    public List<CategoryDTO> getAllCategories() {
        return categoryService.findAllCategories();
    }

    /**
     * GET /categories/{id}: Lấy danh mục theo ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDTO> getCategoryById(@PathVariable Byte id) {
        // Xử lý 404/200 dựa trên Optional<CategoryDTO> từ Service
        return categoryService.findCategoryDTOById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // --- CREATE OPERATION ---

    /**
     * POST /categories: Tạo danh mục mới.
     * @param categoryDTO Dữ liệu danh mục mới
     * @param uriBuilder Dùng để xây dựng URI cho Response 201 Created
     * @return ResponseEntity 201 Created
     */
    @PostMapping
    public ResponseEntity<CategoryDTO> createCategory(
            @RequestBody CategoryDTO categoryDTO,
            UriComponentsBuilder uriBuilder
    ) {
        CategoryDTO createdCategoryDTO = categoryService.createCategory(categoryDTO);

        // Xây dựng URI cho Location header
        var uri = uriBuilder.path("/categories/{id}").buildAndExpand(createdCategoryDTO.getId()).toUri();

        return ResponseEntity.created(uri).body(createdCategoryDTO);
    }

    // --- UPDATE OPERATION ---

    /**
     * PUT /categories/{id}: Cập nhật thông tin danh mục.
     * @return ResponseEntity 200 OK hoặc 404 Not Found
     */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryDTO> updateCategory(
            @PathVariable Byte id,
            @RequestBody CategoryDTO categoryDTO
    ) {
        // Xử lý 404/200 dựa trên Optional<CategoryDTO> từ Service
        return categoryService.updateCategory(id, categoryDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // --- DELETE OPERATION ---

    /**
     * DELETE /categories/{id}: Xóa một danh mục.
     * @return ResponseEntity 204 No Content nếu xóa thành công, hoặc 404 Not Found.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Byte id) {

        boolean deleted = categoryService.deleteCategory(id);

        // Xử lý Response 204/404
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
