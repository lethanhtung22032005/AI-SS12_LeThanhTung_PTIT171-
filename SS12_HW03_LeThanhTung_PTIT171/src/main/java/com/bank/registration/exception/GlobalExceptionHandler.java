package com.bank.registration.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Lớp xử lý ngoại lệ tập trung (Global Exception Handler) cho toàn bộ ứng dụng.
 * Bắt các ngoại lệ phát sinh trong quá trình chạy và định dạng lại phản hồi lỗi gửi về Client.
 * 
 * @author Antigravity
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Xử lý ngoại lệ Validation đầu vào khi dữ liệu không thỏa mãn các ràng buộc định nghĩa trong DTO.
     * (Ví dụ: @NotBlank, @Email, @Size, @Pattern).
     *
     * @param ex Ngoại lệ MethodArgumentNotValidException được ném ra bởi Spring Boot.
     * @return Phản hồi chứa danh sách chi tiết các lỗi validation trên từng trường dữ liệu với HTTP Status 400.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        
        // Duyệt qua tất cả lỗi và thu thập thông điệp lỗi tương ứng với từng field
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        // Tạo đối tượng ErrorResponse chứa thông tin lỗi chuẩn hóa
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Validation Failed",
                errors
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý ngoại lệ khi phát hiện trùng lặp dữ liệu (số điện thoại, email, CCCD).
     *
     * @param ex Ngoại lệ DuplicateResourceException tùy chỉnh.
     * @return Phản hồi chứa thông báo lỗi trùng lặp với HTTP Status 400 (Bad Request) hoặc 409 (Conflict).
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResourceException(DuplicateResourceException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Duplicate Resource",
                ex.getMessage()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý tất cả các ngoại lệ hệ thống khác không được định nghĩa rõ ràng.
     *
     * @param ex Ngoại lệ Throwable/Exception chung.
     * @return Phản hồi lỗi hệ thống chung với HTTP Status 500 (Internal Server Error).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                "Đã xảy ra lỗi hệ thống nghiêm trọng, vui lòng liên hệ quản trị viên!"
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Class DTO nội bộ định nghĩa cấu trúc phản hồi lỗi chuẩn hóa cho phía Client.
     */
    @Data
    @AllArgsConstructor
    public static class ErrorResponse {
        /**
         * Thời điểm xảy ra lỗi.
         */
        private LocalDateTime timestamp;

        /**
         * Mã HTTP Status Code tương ứng.
         */
        private int status;

        /**
         * Tên lỗi/Loại lỗi.
         */
        private String error;

        /**
         * Thông điệp chi tiết về lỗi (có thể là chuỗi mô tả hoặc Map chứa danh sách các trường lỗi).
         */
        private Object message;
    }
}
