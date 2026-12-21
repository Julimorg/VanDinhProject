package com.example.security.Util;

import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import com.example.common.interfaces.user.UserInternalService;
import com.example.persistence.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UtilSecurityClass {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final String ROLE_STAFF = "ROLE_STAFF";

    private final UserInternalService userInternalService;

    public String getCurrentUsername() {
        User user = userInternalService.getUserById(getCurrentUserId());
        return user.getUserName();
    }

    /**
     * Lấy userId (JWT audience) của người đang đăng nhập.
     */
    public String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            return jwt.getAudience().getFirst();
        }

        throw new AppException(ErrorCode.UNAUTHENTICATED);
    }

    /**
     * Admin/Staff được xem như có quyền truy cập tài nguyên của bất kỳ user nào.
     */
    public boolean isAdminOrStaff() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .map(Object::toString)
                .anyMatch(authority -> authority.equals(ROLE_ADMIN) || authority.equals(ROLE_STAFF));
    }

    /**
     * Chặn truy cập nếu người đang đăng nhập không phải chính chủ resource (userId).
     * Dùng cho các endpoint chỉ cho phép chủ sở hữu, không cho admin/staff bypass.
     */
    public void requireOwner(String userId) {
        if (!getCurrentUserId().equals(userId)) {
            throw new AppException(ErrorCode.ACCESS_DENIED);
        }
    }

    /**
     * Chặn truy cập nếu người đang đăng nhập không phải chủ resource (userId) và cũng không phải admin/staff.
     * Dùng cho các endpoint IDOR-sensitive (ví dụ: xem/sửa thông tin cá nhân, notification...) mà admin/staff vẫn cần quản lý được.
     */
    public void requireOwnerOrAdmin(String userId) {
        if (isAdminOrStaff()) {
            return;
        }
        requireOwner(userId);
    }

}
