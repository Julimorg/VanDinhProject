package com.example.common.dto.auth.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChangePasswordReq{
    @Size(min = 5, max = 20, message = "USER_PASSWORD_INVALID")
    private String password;
    private String newPassword;
    // Tra ve tu response cua verify-otp; bat buoc de chung minh nguoi goi la nguoi vua verify
    // OTP thanh cong (xem A5 - khong con chi dung email la doi duoc mat khau).
    private String resetToken;
}
