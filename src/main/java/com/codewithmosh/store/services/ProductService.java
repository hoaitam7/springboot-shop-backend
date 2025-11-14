package com.codewithmosh.store.services;

import com.codewithmosh.store.dtos.ProductDTO;
import com.codewithmosh.store.entities.Product;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    /**
     * Trả về danh sách tất cả sản phẩm hoặc lọc theo danh mục.
     * @param categoryId ID của danh mục (tùy chọn).
     * @return Danh sách ProductDTO.
     */
    List<ProductDTO> findAllProducts(Optional<Byte> categoryId);
    Optional<ProductDTO> findProductDTOById(Long id);
    ProductDTO createProduct(ProductDTO productDTO);
    Optional<ProductDTO> updateProduct(Long id, ProductDTO productDTO);
    boolean deleteProduct(Long id);
    List<ProductDTO> searchProductsByName(String name);

    List<ProductDTO> filterProducts(Optional<Byte> categoryId,
                                    Optional<Double> minPrice,
                                    Optional<Double> maxPrice);}
