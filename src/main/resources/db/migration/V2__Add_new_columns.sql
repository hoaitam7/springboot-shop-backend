-- Thêm cột 'role' vào bảng users để phân quyền
ALTER TABLE users
    ADD COLUMN role VARCHAR(50) NOT NULL DEFAULT 'CUSTOMER';


-- Cập nhật bảng products để thêm các trường cần thiết cho E-commerce

-- 2. Thêm cột số lượng tồn kho
ALTER TABLE products
    ADD COLUMN stock_quantity INT NOT NULL DEFAULT 0 AFTER price;