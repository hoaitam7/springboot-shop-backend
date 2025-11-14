-- V6__add_img_to_products_table.sql

-- Thêm cột img cho bảng products
-- Dùng VARCHAR(255) nếu chỉ lưu URL hoặc tên file
ALTER TABLE products
    ADD COLUMN img VARCHAR(255);

-- (TÙY CHỌN) Nếu cần giá trị mặc định cho các sản phẩm cũ:
-- UPDATE products SET img = 'default.jpg' WHERE img IS NULL;
