package com.codewithmosh.store.repositories;

import com.codewithmosh.store.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Category ID là kiểu Byte
@Repository
public interface CategoryRepository extends JpaRepository<Category, Byte> {
    // Có sẵn các phương thức cơ bản: findAll, findById, save, deleteById
}
