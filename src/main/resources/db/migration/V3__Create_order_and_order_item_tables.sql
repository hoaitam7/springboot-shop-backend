-- Tạo bảng orders (đơn hàng)
-- Cột khóa ngoại đã được đổi từ customer_id thành user_id để khớp với Order.java
CREATE TABLE orders (
                        id BIGINT NOT NULL AUTO_INCREMENT,
                        user_id BIGINT NOT NULL, -- Đã sửa: Khớp với @JoinColumn(name = "user_id") trong Order.java
                        order_date DATETIME NOT NULL,
                        status VARCHAR(20) NOT NULL,
                        total_amount DECIMAL(10, 2) NOT NULL,
                        PRIMARY KEY (id),

    -- Giả định id trong bảng users (hoặc customers) là BIGINT
                        CONSTRAINT fk_order_user
                            FOREIGN KEY (user_id)
                                REFERENCES users (id) -- Cần đảm bảo bảng 'users' đã tồn tại ở V1/V2
);

-- Tạo bảng order_items (chi tiết đơn hàng)
-- Đã sửa tên bảng để khớp với @Table(name = "order_items") trong OrderItem.java
CREATE TABLE order_items (
                             id BIGINT NOT NULL AUTO_INCREMENT, -- Đã thêm: Khớp với @Id @GeneratedValue trong OrderItem.java
                             order_id BIGINT NOT NULL,
                             product_id BIGINT NOT NULL,
                             quantity INT NOT NULL,
                             unit_price DECIMAL(10, 2) NOT NULL,

                             PRIMARY KEY (id), -- Đã sửa: Sử dụng khóa chính surrogate key (id) thay vì khóa kép

    -- Khóa ngoại tham chiếu tới bảng orders
                             CONSTRAINT fk_item_order
                                 FOREIGN KEY (order_id)
                                     REFERENCES orders (id)
                                     ON DELETE CASCADE,

    -- Khóa ngoại tham chiếu tới bảng products (tạo ở V1/V2)
                             CONSTRAINT fk_item_product
                                 FOREIGN KEY (product_id)
                                     REFERENCES products (id)
);
