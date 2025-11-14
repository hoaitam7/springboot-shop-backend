-- V4__Create_cart_tables.sql

-- Bảng lưu trữ thông tin Giỏ hàng (Shopping Cart)
CREATE TABLE carts (
                       id BIGINT NOT NULL AUTO_INCREMENT,

    -- Liên kết 1-1 với người dùng.
                       user_id BIGINT NOT NULL UNIQUE,

                       created_at DATETIME(6) NOT NULL,

                       PRIMARY KEY (id)

    -- TẠM THỜI XÓA: FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Bảng lưu trữ Chi tiết Giỏ hàng (Cart Item)
CREATE TABLE cart_items (
                            id BIGINT NOT NULL AUTO_INCREMENT,

    -- Liên kết N-1 với Giỏ hàng (Bắt buộc)
                            cart_id BIGINT NOT NULL,

    -- Liên kết N-1 với Sản phẩm (Bắt buộc)
                            product_id BIGINT NOT NULL,

    -- Số lượng sản phẩm trong giỏ
                            quantity INT NOT NULL,

                            PRIMARY KEY (id),

    -- TẠM THỜI XÓA: FOREIGN KEY (cart_id) REFERENCES carts(id),
    -- TẠM THỜI XÓA: FOREIGN KEY (product_id) REFERENCES products(id),

    -- Ràng buộc độc nhất: Đảm bảo một sản phẩm chỉ xuất hiện một lần trong một giỏ hàng
                            UNIQUE KEY uk_cart_product (cart_id, product_id)
);
