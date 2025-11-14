package com.codewithmosh.store.services.impl;

import com.codewithmosh.store.dtos.ProductDTO;
import com.codewithmosh.store.entities.Category;
import com.codewithmosh.store.entities.Product;
import com.codewithmosh.store.mappers.ProductMapper;
import com.codewithmosh.store.repositories.CategoryRepository;
import com.codewithmosh.store.repositories.ProductRepository;
import com.codewithmosh.store.services.ProductService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
@AllArgsConstructor
@Service
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;// Sử dụng Mapper để chuyển đổi Entity -> DTO
    private final CategoryRepository categoryRepository;

    @Override
    public List<ProductDTO> findAllProducts(Optional<Byte> categoryId) {
        List<Product> products;
        if (categoryId.isPresent()) {
            // Lọc theo Category ID
            products = productRepository.findByCategoryId(categoryId.get());
        } else {
            // Trả về tất cả sản phẩm
            products = productRepository.findAllWidthCategory(); // Giữ nguyên tên method từ code gốc
        }
        // Ánh xạ danh sách Entity Product sang danh sách ProductDTO
        return products.stream()
                .map(productMapper::toDTO)
                .toList();
    }

    @Override
    public Optional<ProductDTO> findProductDTOById(Long id) {
        // 1. Tìm kiếm Entity Product
        Optional<Product> productOptional = productRepository.findById(id);

        // 2. Chuyển đổi Optional<Product> thành Optional<ProductDTO>
        return productOptional
                .map(productMapper::toDTO); // .map() sẽ chỉ chạy nếu Optional không rỗng
    }

    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {

        // 1. Kiểm tra CategoryId có hợp lệ không
        Category category = categoryRepository.findById(productDTO.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with ID: " + productDTO.getCategoryId()));

        // 2. Map DTO sang Entity (Lúc này Entity chưa có Category và ID)
        Product product = productMapper.toEntity(productDTO);

        // 3. Gán Entity Category đã tồn tại vào Product
        product.setCategory(category);

        // 4. Lưu Entity vào DB
        Product savedProduct = productRepository.save(product);

        // 5. Map Entity đã lưu (có ID, created_at, updated_at) trở lại DTO để trả về
        return productMapper.toDTO(savedProduct);
    }

    @Override
    public Optional<ProductDTO> updateProduct(Long id, ProductDTO productDTO) {

        // 1. Kiểm tra sản phẩm có tồn tại không
        Optional<Product> productOptional = productRepository.findById(id);

        if (productOptional.isEmpty()) {
            return Optional.empty(); // Trả về Optional rỗng nếu không tìm thấy ID
        }

        Product existingProduct = productOptional.get();

        // 2. Kiểm tra CategoryId mới có hợp lệ không. Ném Exception nếu không tìm thấy.
        Category category = categoryRepository.findById(productDTO.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with ID: " + productDTO.getCategoryId()));

        // 3. Ánh xạ DTO vào Entity hiện có (chỉ cập nhật các trường)
        productMapper.update(productDTO, existingProduct);

        // 4. Cập nhật mối quan hệ Category
        existingProduct.setCategory(category);

        // 5. Lưu Entity đã cập nhật
        Product updatedProduct = productRepository.save(existingProduct);

        // 6. Chuyển đổi Entity đã lưu sang DTO và bọc trong Optional
        return Optional.of(productMapper.toDTO(updatedProduct));
    }
    @Override
    @Transactional // Đảm bảo hoạt động xóa được thực hiện trong một transaction
    public boolean deleteProduct(Long id) {
        // 1. Kiểm tra sản phẩm có tồn tại không
        Optional<Product> productOptional = productRepository.findById(id);

        if (productOptional.isEmpty()) {
            return false; // Không tìm thấy sản phẩm
        }

        // 2. Xóa sản phẩm
        productRepository.delete(productOptional.get());

        return true; // Xóa thành công
    }

    @Override
    public List<ProductDTO> searchProductsByName(String name) {
        // Nếu search rỗng, trả về tất cả sản phẩm
        if (name == null || name.isEmpty()) {
            return findAllProducts(Optional.empty());
        }

        // Gọi repository tìm theo tên, ignore case
        List<Product> products = productRepository.findByNameContainingIgnoreCase(name);

        // Map sang DTO
        return products.stream()
                .map(productMapper::toDTO)
                .toList();
    }

    //filter
    @Override
    public List<ProductDTO> filterProducts(Optional<Byte> categoryId,
                                           Optional<Double> minPrice,
                                           Optional<Double> maxPrice) {
        List<Product> products = productRepository.filterProducts(
                categoryId.orElse(null),
                minPrice.orElse(null),
                maxPrice.orElse(null)
        );

        return products.stream().map(productMapper::toDTO).toList();
    }


}
