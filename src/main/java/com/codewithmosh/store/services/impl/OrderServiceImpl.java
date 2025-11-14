package com.codewithmosh.store.services.impl;

import com.codewithmosh.store.dtos.OrderDTO;
import com.codewithmosh.store.dtos.OrderItemDTO;
import com.codewithmosh.store.entities.Order;
import com.codewithmosh.store.entities.OrderItem;
import com.codewithmosh.store.entities.Product;
import com.codewithmosh.store.entities.User;
import com.codewithmosh.store.repositories.OrderRepository;
import com.codewithmosh.store.repositories.OrderItemRepository;
import com.codewithmosh.store.repositories.ProductRepository;
import com.codewithmosh.store.repositories.UserRepository;
import com.codewithmosh.store.services.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.RoundingMode;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderServiceImpl(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                            ProductRepository productRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // --- MAPPERS ---
    private OrderDTO toDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setStatus(order.getStatus().name());
        dto.setOrderDate(order.getOrderDate());

        // Chuyển Double (getTotalAmount) sang Double (không cần chuyển đổi)
        dto.setTotalAmount(order.getTotalAmount());

        // Lấy User ID
        dto.setUserId(order.getUser().getId());

        // CHÚ Ý: Tại đây, .getItems() phải được tải trong transaction (nhờ JOIN FETCH)
        List<OrderItemDTO> itemDTOs = order.getItems().stream()
                .map(this::toItemDTO)
                .collect(Collectors.toList());
        dto.setItems(itemDTOs);
        return dto;
    }

    private OrderItemDTO toItemDTO(OrderItem item) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setProductId(item.getProduct().getId());
        dto.setQuantity(item.getQuantity());

        // Do item.getUnitPrice() là Double, chúng ta gán trực tiếp
        dto.setUnitPrice(item.getUnitPrice().doubleValue());

        // FIX LỖI: Chuyển Double từ item.getUnitPrice() sang BigDecimal để tính toán
        BigDecimal unitPrice = BigDecimal.valueOf(item.getUnitPrice().doubleValue());

        BigDecimal subTotal = unitPrice.multiply(new BigDecimal(item.getQuantity()));

        // Chuyển BigDecimal (subTotal) sang Double
        dto.setSubTotal(subTotal.doubleValue());

        dto.setProductName(item.getProduct().getName());
        return dto;
    }

    // --- READ OPERATIONS ---

    @Override
    @Transactional(readOnly = true) // Cần có Transaction để đảm bảo session mở cho FETCH JOIN
    public List<OrderDTO> findAllOrders() {
        // SỬA ĐỔI: Sử dụng findAllOrdersWithItems() để tránh LazyInitializationException
        return orderRepository.findAllOrdersWithItems().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true) // Cần có Transaction để đảm bảo session mở cho FETCH JOIN
    public Optional<OrderDTO> findOrderDTOById(Long id) {
        // SỬA ĐỔI: Sử dụng findByIdWithItems() để tránh LazyInitializationException
        return orderRepository.findByIdWithItems(id).map(this::toDTO);
    }

    @Override
    @Transactional(readOnly = true) // Thêm Transactional để đảm bảo .getItems() được tải
    public List<OrderDTO> findOrdersByUserId(Long userId) {
        // Phương thức này hiện tại chỉ dùng findByUserId (không có JOIN FETCH)
        // Nếu user truy cập OrderItem, nó sẽ gây lỗi.
        // Để sửa lỗi tiềm ẩn này, chúng ta cần tạo thêm phương thức JOIN FETCH trong Repository.
        // Hiện tại, tạm thời giữ nguyên và thêm @Transactional.
        return orderRepository.findByUserId(userId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    // --- CREATE OPERATION ---

    @Override
    @Transactional
    public OrderDTO createOrder(OrderDTO orderDTO, Long userId) {

        // 1. Kiểm tra User
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        // 2. Tạo Entity Order
        Order order = new Order();
        order.setUser(user);
        order.setStatus(Order.OrderStatus.PENDING);

        // Sử dụng BigDecimal cho tổng tiền
        BigDecimal totalAmount = BigDecimal.ZERO;

        // Dùng Set để đồng bộ với Entity
        Set<OrderItem> orderItems = order.getItems();

        // 3. Xử lý các Order Item và kiểm tra tồn kho
        for (OrderItemDTO itemDTO : orderDTO.getItems()) {
            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found with ID: " + itemDTO.getProductId()));

            // Lấy số lượng tồn kho (Integer)
            Integer currentStock = product.getStock_quantity();
            Integer requestedQuantity = itemDTO.getQuantity();

            if (currentStock < requestedQuantity) {
                throw new RuntimeException("Insufficient stock for product ID: " + product.getId() + ". Available: " + currentStock);
            }

            // Lấy giá hiện tại (BigDecimal)
            BigDecimal unitPrice = product.getPrice();
            BigDecimal itemSubtotal = unitPrice.multiply(new BigDecimal(requestedQuantity));

            // Dùng setStock_quantity() để cập nhật tồn kho
            product.setStock_quantity(currentStock - requestedQuantity);
            productRepository.save(product);

            // Tạo OrderItem
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(requestedQuantity);

            // Chuyển BigDecimal (unitPrice) thành Double để khớp với Entity OrderItem
            item.setUnitPrice(unitPrice.doubleValue());

            orderItems.add(item);

            // Tính tổng tiền bằng BigDecimal.add()
            totalAmount = totalAmount.add(itemSubtotal);
        }

        // Gán lại Set đã cập nhật vào Order
        order.setItems(orderItems);

        // FIX LỖI TẠI ĐÂY (Dòng 157): Chuyển BigDecimal (totalAmount) thành Double để khớp với Entity Order
        order.setTotalAmount(totalAmount.doubleValue());

        // 4. Lưu Order (OrderItem sẽ được lưu tự động nhờ CascadeType.ALL)
        Order savedOrder = orderRepository.save(order);

        return toDTO(savedOrder);
    }

    // --- UPDATE OPERATION (Chỉ cập nhật trạng thái) ---

    @Override
    @Transactional
    public Optional<OrderDTO> updateOrderStatus(Long id, String status) {
        return orderRepository.findByIdForUpdateStatus(id).map(order -> {
            try {
                Order.OrderStatus newStatus = Order.OrderStatus.valueOf(status.toUpperCase());
                Order.OrderStatus currentStatus = order.getStatus();

                // 1. **Kiểm tra chuyển đổi trạng thái hợp lệ**
                if (!isValidStatusTransition(currentStatus, newStatus)) {
                    // Ném một lỗi để Controller trả về 400 Bad Request
                    throw new IllegalStateException(
                            "Cannot transition order ID " + id + " from " + currentStatus + " to " + newStatus
                    );
                }

                // 2. **Thực hiện logic nghiệp vụ khi chuyển trạng thái (nếu cần)**
                // Ví dụ: Nếu hủy đơn hàng, cần hoàn lại tồn kho
                if (newStatus == Order.OrderStatus.CANCELED && currentStatus != Order.OrderStatus.CANCELED) {
                    // Lấy các mặt hàng liên quan (Sử dụng orderRepository.findByIdWithItems() là tốt nhất)
                    // Tuy nhiên, vì ở đây chỉ findById() nên OrderItem có thể bị LAZY-LOAD.
                    // Do chúng ta đang trong @Transactional, việc này có thể hoạt động.
                    // Để an toàn, xem Sửa đổi #2 (Repository)

                    Set<OrderItem> itemsToRefund = order.getItems();

                    //

                    for (OrderItem item : itemsToRefund) {
                        Product product = item.getProduct(); // Lấy product (có thể gây N+1 nếu không tối ưu)
                        if (product != null) {
                            // Hoàn lại số lượng tồn kho
                            product.setStock_quantity(product.getStock_quantity() + item.getQuantity());
                            productRepository.save(product);
                        }
                    }
                }

                // 3. Cập nhật và lưu
                order.setStatus(newStatus);
                Order updatedOrder = orderRepository.save(order);
                return toDTO(updatedOrder);

            } catch (IllegalArgumentException e) {
                // Lỗi khi status không khớp với Enum (ví dụ: ?value=UNKNOWN)
                throw new RuntimeException("Invalid order status: " + status, e);
            }
        });
    }

    /**
     * Logic kiểm tra xem việc chuyển từ trạng thái Cũ sang trạng thái Mới có hợp lệ không.
     * Bạn có thể tùy chỉnh logic này.
     */
    private boolean isValidStatusTransition(Order.OrderStatus current, Order.OrderStatus next) {
        if (current == Order.OrderStatus.CANCELED) {
            // Không thể thay đổi trạng thái của đơn hàng đã hủy
            return false;
        }

        switch (next) {
            case PENDING:
                // Chỉ có thể chuyển sang PENDING nếu là trạng thái ban đầu (hoặc lỗi)
                return current == Order.OrderStatus.PENDING;
            case SHIPPED:
                // Chỉ có thể chuyển sang SHIPPED từ PENDING
                return current == Order.OrderStatus.PENDING;
            case CANCELED:
                // Có thể hủy bất cứ lúc nào (trừ khi đã hủy rồi)
                return true;
            default:
                return false;
        }
    }

    // --- DELETE OPERATION ---

    @Override
    @Transactional
    public boolean deleteOrder(Long id) {
        if (orderRepository.existsById(id)) {
            orderRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
