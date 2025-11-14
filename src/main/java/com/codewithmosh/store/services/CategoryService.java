package com.codewithmosh.store.services;

import com.codewithmosh.store.dtos.CategoryDTO;
import java.util.List;
import java.util.Optional;

public interface CategoryService {

    // READ
    List<CategoryDTO> findAllCategories();
    Optional<CategoryDTO> findCategoryDTOById(Byte id);

    // CREATE
    CategoryDTO createCategory(CategoryDTO categoryDTO);

    // UPDATE
    Optional<CategoryDTO> updateCategory(Byte id, CategoryDTO categoryDTO);

    // DELETE
    boolean deleteCategory(Byte id);
}
