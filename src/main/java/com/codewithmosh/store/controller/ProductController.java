package com.codewithmosh.store.controller;


import com.codewithmosh.store.dtos.ProductDTO;
import com.codewithmosh.store.entities.Product;
import com.codewithmosh.store.mappers.ProductMapper;
import com.codewithmosh.store.repositories.CategoryRepository;
import com.codewithmosh.store.repositories.ProductRepository;
import com.codewithmosh.store.services.ProductService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Optional;
@RestController
@RequestMapping("/products")
@AllArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductRepository productRepository;

    //method trả về danh sách sản phẩm DTO
    // Method đã được viết lại theo kiến trúc Service
    @GetMapping
    public List<ProductDTO> getAllProducts(
            @RequestParam(name = "categoryId", required = false) Optional<Byte> categoryId,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "minPrice", required = false) Optional<Double> minPrice,
            @RequestParam(name = "maxPrice", required = false) Optional<Double> maxPrice
    ) {
        if (search != null && !search.isEmpty()) {
            // gọi Service mới search theo tên
            return productService.searchProductsByName(search);
        }
        // 2. Nếu có categoryId và có khoảng giá → gọi filterProducts()
        if (categoryId.isPresent() && (minPrice.isPresent() || maxPrice.isPresent())) {
            return productService.filterProducts(categoryId, minPrice, maxPrice);
        }
        // nếu không search, trả về tất cả (hoặc theo category nếu có)
        return productService.findAllProducts(categoryId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        // Gọi Service để tìm và chuyển đổi sang DTO
        Optional<ProductDTO> productDTO = productService.findProductDTOById(id);

        // Controller xử lý Response HTTP
        // .map() sẽ trả về ResponseEntity.ok(dto) nếu có giá trị.
        // .orElseGet() sẽ chạy nếu Optional rỗng, trả về ResponseEntity.notFound().build().
        return productDTO
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
    //method tạo 1 sản phẩm
    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(
            @RequestBody ProductDTO productDTO,
            UriComponentsBuilder uriBuilder
    ) {
        // 1. Gọi Service để thực hiện toàn bộ logic nghiệp vụ (kiểm tra Category, mapping, lưu)
        // Nếu Category không tồn tại, Service sẽ ném ra Exception
        ProductDTO createdProductDTO = productService.createProduct(productDTO);

        // 2. Xây dựng URI cho sản phẩm mới và trả về Response 201 Created
        var uri = uriBuilder.path("/products/{id}").buildAndExpand(createdProductDTO.getId()).toUri();

        return ResponseEntity.created(uri).body(createdProductDTO);
    }
    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductDTO productDTO
    ) {
        // Gọi Service để thực hiện cập nhật
        Optional<ProductDTO> updatedProductDTO = productService.updateProduct(id, productDTO);

        // Xử lý Response 200/404
        return updatedProductDTO
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id
    ) {
        // Gọi Service và nhận kết quả boolean
        boolean deleted = productService.deleteProduct(id);

        // Controller xử lý Response HTTP 204/404
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

}
