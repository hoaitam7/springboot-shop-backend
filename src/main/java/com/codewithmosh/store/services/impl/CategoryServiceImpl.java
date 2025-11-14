package com.codewithmosh.store.services.impl;

import com.codewithmosh.store.dtos.CategoryDTO;
import com.codewithmosh.store.entities.Category;
import com.codewithmosh.store.repositories.CategoryRepository;
import com.codewithmosh.store.services.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Phương thức ánh xạ thủ công (Thay thế cho MapStruct)
    private CategoryDTO toDTO(Category category) {
        return new CategoryDTO(category.getId(), category.getName());
    }

    private Category toEntity(CategoryDTO dto) {
        Category entity = new Category();
        entity.setId(dto.getId());
        entity.setName(dto.getName());
        return entity;
    }

    // --- READ OPERATIONS ---

    @Override
    public List<CategoryDTO> findAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<CategoryDTO> findCategoryDTOById(Byte id) {
        return categoryRepository.findById(id)
                .map(this::toDTO);
    }

    // --- CREATE OPERATION ---

    @Override
    @Transactional
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        // ID trong DTO nhập vào phải là null/0
        categoryDTO.setId(null);
        Category categoryToSave = toEntity(categoryDTO);

        Category savedCategory = categoryRepository.save(categoryToSave);
        return toDTO(savedCategory);
    }

    // --- UPDATE OPERATION ---

    @Override
    @Transactional
    public Optional<CategoryDTO> updateCategory(Byte id, CategoryDTO categoryDTO) {

        Optional<Category> existingCategoryOptional = categoryRepository.findById(id);

        if (existingCategoryOptional.isEmpty()) {
            return Optional.empty(); // Không tìm thấy để cập nhật
        }

        Category existingCategory = existingCategoryOptional.get();

        // Cập nhật trường name
        existingCategory.setName(categoryDTO.getName());

        Category updatedCategory = categoryRepository.save(existingCategory);

        return Optional.of(toDTO(updatedCategory));
    }

    // --- DELETE OPERATION ---

    @Override
    @Transactional
    public boolean deleteCategory(Byte id) {
        // Dùng JpaRepository.existsById để kiểm tra nhanh hơn
        if (!categoryRepository.existsById(id)) {
            return false;
        }

        // Nếu tồn tại, thực hiện xóa
        categoryRepository.deleteById(id);
        return true;
    }
}
