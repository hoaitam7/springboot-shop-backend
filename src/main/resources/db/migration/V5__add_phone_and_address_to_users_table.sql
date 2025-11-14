-- V5__add_phone_and_address_to_users_table.sql

-- Bổ sung cột phone_number cho người dùng
ALTER TABLE users
    ADD COLUMN phone_number VARCHAR(15);

-- Bổ sung cột default_address cho người dùng (dùng kiểu TEXT cho địa chỉ dài)
-- Nếu bạn không muốn cột này là NOT NULL, không cần thêm NOT NULL
ALTER TABLE users
    ADD COLUMN default_address TEXT;

-- (TÙY CHỌN) Nếu bạn muốn thêm dữ liệu mặc định cho các dòng hiện có:
-- UPDATE users SET default_address = 'Địa chỉ chưa cập nhật', phone_number = '0000000000' WHERE default_address IS NULL;

-- Ghi chú: Kích thước VARCHAR(15) là đủ cho hầu hết các số điện thoại