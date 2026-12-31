package com.example.common.dto.user.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetUserRes {
    private String id;
    private String userName;
    private String firstName;
    private String lastName;
    private String phone;
    private String userAddress;
    private LocalDate userDob;
    private String email;
    private String userImg;
    private String status;
    private List<GetUserRoleRes> roles;

    // Tong so don hang da dat (moi trang thai) - de admin nhin thoang la biet user co hoat dong mua hang khong.
    private int orderCount;

    // Tong tien cac don da duoc duyet (Approved) - khong tinh don Pending/Canceled.
    private BigDecimal totalSpent;

    // So san pham trong wishlist.
    private int wishlistCount;

    private LocalDateTime createAt;
    private LocalDateTime updateAt;

}
