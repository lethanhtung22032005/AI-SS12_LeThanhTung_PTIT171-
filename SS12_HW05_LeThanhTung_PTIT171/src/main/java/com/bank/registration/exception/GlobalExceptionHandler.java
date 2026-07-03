package com.bank.registration.exception;

import com.bank.registration.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Lớp xử lý ngoại lệ tập trung (Global Exception Handler) cho ứng dụng.
 * Trả về cấu trúc JSON lỗi ErrorResponse đồng nhất và ghi nhận log phù hợp cho từng loại lỗi.
 * 
 * @author Antigravity
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Xử lý ngoại lệ Validation đầu vào (ví dụ: dữ liệu gửi lên không đúng định dạng SĐT, CCCD, Email).
     * Ghi log cảnh báo mức WARN.
     *
     * @param ex Ngoại lệ MethodArgumentNotValidException.
     * @param request Đối tượng servlet request để lấy đường dẫn HTTP xảy ra lỗi.
     * @return Phản hồi lỗi chuẩn hóa với HTTP Status 400 Bad Request.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        log.warn("[Exception] Validation thất bại tại API {}. Chi tiết lỗi: {}", request.getRequestURI(), errors);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(Instant.now().toString())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(errors)
                .path(request.getRequestURI())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý ngoại lệ nghiệp vụ (BusinessException và các lớp con như DuplicateResourceException).
     * Ghi log cảnh báo mức WARN.
     *
     * @param ex Ngoại lệ BusinessException.
     * @param request Đối tượng servlet request.
     * @return Phản hồi lỗi chuẩn hóa với HTTP Status 400 Bad Request.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException ex, HttpServletRequest request) {

        log.warn("[Exception] Lỗi nghiệp vụ tại API {}. Thông điệp: {}", request.getRequestURI(), ex.getMessage());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(Instant.now().toString())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý ngoại lệ IllegalArgumentException (đối số truyền vào không hợp lệ).
     * Ghi log cảnh báo mức WARN.
     *
     * @param ex Ngoại lệ IllegalArgumentException.
     * @param request Đối tượng servlet request.
     * @return Phản hồi lỗi chuẩn hóa với HTTP Status 400 Bad Request.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex, HttpServletRequest request) {

        log.warn("[Exception] Đối số truyền vào không hợp lệ tại API {}. Thông điệp: {}", request.getRequestURI(), ex.getMessage());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(Instant.now().toString())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý ngoại lệ RuntimeException (các lỗi phát sinh trong thời gian chạy).
     * Ghi log lỗi nghiêm trọng mức ERROR kèm stack trace.
     *
     * @param ex Ngoại lệ RuntimeException.
     * @param request Đối tượng servlet request.
     * @return Phản hồi lỗi chuẩn hóa với HTTP Status 500 Internal Server Error.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(
            RuntimeException ex, HttpServletRequest request) {

        log.error("[Exception] Lỗi Runtime nghiêm trọng tại API " + request.getRequestURI(), ex);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(Instant.now().toString())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .message("Đã xảy ra lỗi hệ thống nghiêm trọng trong thời gian chạy!")
                .path(request.getRequestURI())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Xử lý tất cả các ngoại lệ hệ thống khác.
     * Ghi log lỗi nghiêm trọng mức ERROR kèm stack trace.
     *
     * @param ex Ngoại lệ Exception.
     * @param request Đối tượng servlet request.
     * @return Phản hồi lỗi hệ thống chung với HTTP Status 500.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex, HttpServletRequest request) {

        log.error("[Exception] Lỗi hệ thống không xác định tại API " + request.getRequestURI(), ex);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(Instant.now().toString())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .message("Đã xảy ra lỗi hệ thống nghiêm trọng, vui lòng liên hệ quản trị viên!")
                .path(request.getRequestURI())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
