package com.codewithmosh.store.controller;

import com.codewithmosh.store.dtos.OrderDTO;
import com.codewithmosh.store.services.JwtService;
import com.codewithmosh.store.services.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/orders")
@CrossOrigin(origins = "http://localhost:5173")
public class OrderController {

    private final OrderService orderService;

    // Giả định: User ID sẽ được lấy từ context bảo mật (JWT)
    // Hiện tại, ta sẽ dùng một placeholder userId = 1L
    private final Long HARDCODED_USER_ID = 1L;
    private final JwtService jwtService;

    public OrderController(OrderService orderService, JwtService jwtService) {
        this.orderService = orderService;
        this.jwtService = jwtService;
    }

    // --- READ OPERATIONS ---

    /**
     * GET /orders: Lấy tất cả các đơn hàng.
     */
    @GetMapping
    public List<OrderDTO> getAllOrders() {
        return orderService.findAllOrders();
    }

    /**
     * GET /orders/{id}: Lấy chi tiết đơn hàng theo ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id) {
        return orderService.findOrderDTOById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // --- CREATE OPERATION ---

    /**
     * POST /orders: Tạo đơn hàng mới.
     */
    @PostMapping
    public ResponseEntity<OrderDTO> createOrder(
            @RequestBody OrderDTO orderDTO,
            @RequestHeader("Authorization") String authHeader,
            UriComponentsBuilder uriBuilder
    ) {
        // Bỏ "Bearer " ở đầu token
        String token = authHeader.substring(7);

        // Giải mã để lấy userId
        Long userId = jwtService.extractUserId(token);

        // Gọi service tạo đơn hàng với đúng userId
        OrderDTO createdOrderDTO = orderService.createOrder(orderDTO, userId);

        var uri = uriBuilder.path("/orders/{id}").buildAndExpand(createdOrderDTO.getId()).toUri();

        return ResponseEntity.created(uri).body(createdOrderDTO);
    }


    // --- UPDATE STATUS OPERATION ---

    /**
     * PATCH /orders/{id}/status?value=SHIPPED: Cập nhật trạng thái đơn hàng.
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderDTO> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam("value") String status
    ) {
        // Chỉ cho phép cập nhật trạng thái đơn hàng
        return orderService.updateOrderStatus(id, status)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // --- DELETE OPERATION ---

    /**
     * DELETE /orders/{id}: Xóa đơn hàng.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        if (orderService.deleteOrder(id)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
