package com.example.common.dto.auth.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerifyOtpRes {
    // Phai gui lai dung gia tri nay khi goi change-password - chung minh nguoi goi la nguoi
    // vua verify OTP thanh cong, chu khong phai ai do chi biet email nan nhan (xem A5).
    private String resetToken;
}
