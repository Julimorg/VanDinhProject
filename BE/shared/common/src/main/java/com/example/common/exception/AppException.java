package com.example.common.exception;


import com.example.common.enums.ErrorCode;
import lombok.Getter;

@Getter
public class AppException extends RuntimeException {

    private final ErrorCode errorCode;

    public AppException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    /**
     * Dùng khi cần message chi tiết hơn message tĩnh của ErrorCode (vd: liệt kê cụ thể field nào sai),
     * nhưng vẫn giữ nguyên HTTP status của ErrorCode đó.
     */
    public AppException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}