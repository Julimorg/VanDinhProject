-- A5: change-password/{email} chi yeu cau biet email, khong chung minh duoc nguoi goi chinh la
-- nguoi vua verify OTP thanh cong (ai biet email nan nhan deu doi duoc mat khau trong 5 phut
-- con hieu luc cua OTP da verify). Them reset_token: sinh ngau nhien luc verify-otp thanh cong,
-- tra ve cho client, va bat buoc phai gui lai dung token do khi goi change-password.
--
-- A6: OTP (6 so, ~900000 gia tri) va dang nhap hien khong gioi han so lan thu, de bi brute-force.
-- Them attempt_count cho OTP va failed_login_attempts/locked_until cho dang nhap de khoa tam
-- thoi sau nhieu lan sai.
ALTER TABLE forgotpassword ADD COLUMN reset_token VARCHAR(64);
ALTER TABLE forgotpassword ADD COLUMN attempt_count INT NOT NULL DEFAULT 0;

ALTER TABLE users ADD COLUMN failed_login_attempts INT NOT NULL DEFAULT 0;
ALTER TABLE users ADD COLUMN locked_until TIMESTAMP;
