package com.example.common.exception;

import com.example.common.dto.ImportExcelFile.Response.ImportRowErrorRes;
import com.example.common.response.ApiResponse;
import com.example.common.enums.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler  {

    @ExceptionHandler(RuntimeException.class)
    ResponseEntity<ApiResponse<Void>> handleRunTimeException(RuntimeException exception) {
        // Khong tra ve exception.getMessage() ra ngoai client - co the leak thong tin noi bo
        // (SQL constraint, stack trace, duong dan file...). Log full exception de debug, chi tra message chung.
        log.error("Unhandled RuntimeException", exception);
        ErrorCode errorCode = ErrorCode.UNKNOWN_ERROR;
        return ResponseEntity
                .status(errorCode.getStatusCode())
                .body(ApiResponse.<Void>builder()
                        .status_code(((HttpStatus) errorCode.getStatusCode()).value())
                        .message(errorCode.getMessage())
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(UserBannedException.class)
    ResponseEntity<ApiResponse<Void>> handleUserBanned(UserBannedException exception) {
        ErrorCode errorCode = ErrorCode.BANNED;
        return ResponseEntity
                .status(errorCode.getStatusCode())
                .body(ApiResponse.<Void>builder()
                        .status_code(((HttpStatus) errorCode.getStatusCode()).value())
                        .message(errorCode.getMessage())
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(AccessDeniedException exception) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.<Void>builder()
                        .status_code(HttpStatus.FORBIDDEN.value())
                        .message(exception.getMessage())
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(ExcelImportException.class)
    ResponseEntity<ApiResponse<List<ImportRowErrorRes>>> handleExcelImportException(ExcelImportException exception) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<List<ImportRowErrorRes>>builder()
                        .status_code(HttpStatus.BAD_REQUEST.value())
                        .message(exception.getMessage())
                        .data(exception.getErrors())
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(AppException.class)
    ResponseEntity<ApiResponse<Void>> handleAppException(AppException exception) {
        ErrorCode errorCode = exception.getErrorCode();
        return ResponseEntity
                .status(errorCode.getStatusCode())
                .body(ApiResponse.<Void>builder()
                        .status_code(((HttpStatus) errorCode.getStatusCode()).value())
                        // exception.getMessage() co the la message tinh cua ErrorCode, hoac message dong
                        // (vd: liet ke cu the cot nao thieu) - AppException luon duoc nem co chu dich boi code cua minh
                        // nen an toan de tra ve thang cho client, khac voi RuntimeException chung chung o tren.
                        .message(exception.getMessage())
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ApiResponse<Void>> handleNoResourceFoundException(NoResourceFoundException exception) {
        ErrorCode errorCode = ErrorCode.WRONG_PATH;
        return ResponseEntity
                .status(errorCode.getStatusCode())
                .body(ApiResponse.<Void>builder()
                        .status_code(((HttpStatus) errorCode.getStatusCode()).value())
                        .message(errorCode.getMessage())
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException exception) {
        String enumKey = exception.getFieldError() != null
                ? exception.getFieldError().getDefaultMessage()
                : null;

        ErrorCode errorCode;
        try {
            errorCode = enumKey != null ? ErrorCode.valueOf(enumKey) : ErrorCode.UNKNOWN_ERROR;
        } catch (IllegalArgumentException e) {
            errorCode = ErrorCode.UNKNOWN_ERROR;
        }

        return ResponseEntity
                .status(errorCode.getStatusCode())
                .body(ApiResponse.<Void>builder()
                        .status_code(((HttpStatus) errorCode.getStatusCode()).value())
                        .message(errorCode.getMessage())
                        .timestamp(LocalDateTime.now())
                        .build());
    }
}