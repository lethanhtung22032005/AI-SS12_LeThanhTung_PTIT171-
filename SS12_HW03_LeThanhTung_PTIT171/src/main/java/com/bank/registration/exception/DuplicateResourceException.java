package com.bank.registration.exception;

/**
 * Ngoại lệ tùy chỉnh được ném ra khi phát hiện dữ liệu đăng ký bị trùng lặp
 * (ví dụ: trùng số điện thoại, trùng email, hoặc trùng số CCCD) trong hệ thống.
 * 
 * @author Antigravity
 */
public class DuplicateResourceException extends RuntimeException {

    /**
     * Khởi tạo ngoại lệ với thông điệp chi tiết.
     *
     * @param message Thông điệp mô tả chi tiết lỗi trùng lặp.
     */
    public DuplicateResourceException(String message) {
        super(message);
    }
}
