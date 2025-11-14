package com.codewithmosh.store.repositories;

import com.codewithmosh.store.dtos.ProductDTO;
import com.codewithmosh.store.entities.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @EntityGraph(attributePaths = "category")
    List<Product> findByCategoryId(Byte id);
    //method tùy chỉnh mới
    @EntityGraph(attributePaths = "category")
    //attributePaths = "category" nghĩa là khi load Product,
    // luôn lấy luôn dữ liệu liên quan của category.
    //Spring Data JPA annotation
    // để kiểm soát fetch strategy
    // (cách dữ liệu liên kết được load từ database).
    @Query("SELECT p FROM Product p") //JPQL (Java Persistence Query Language)
    List<Product> findAllWidthCategory();
    List<Product> findByNameContainingIgnoreCase(String name);
    // ✅ Lọc theo khoảng giá
//    List<Product> findByPriceBetween(double minPrice, double maxPrice);

    @EntityGraph(attributePaths = "category")
    @Query("""
        SELECT p FROM Product p
        WHERE (:categoryId IS NULL OR p.category.id = :categoryId)
        AND (:minPrice IS NULL OR p.price >= :minPrice)
        AND (:maxPrice IS NULL OR p.price <= :maxPrice)
    """)
    List<Product> filterProducts(@Param("categoryId") Byte categoryId,
                                 @Param("minPrice") Double minPrice,
                                 @Param("maxPrice") Double maxPrice);

}