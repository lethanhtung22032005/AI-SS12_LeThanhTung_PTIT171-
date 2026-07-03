package com.bank.registration.exception;

/**
 * Ngoại lệ được ném ra khi phát hiện tài nguyên đăng ký bị trùng lặp trong hệ thống.
 * Kế thừa từ BusinessException để phân loại lỗi nghiệp vụ.
 * 
 * @author Antigravity
 */
public class DuplicateResourceException extends BusinessException {

    /**
     * Khởi tạo ngoại lệ với thông điệp chi tiết.
     *
     * @param message Thông điệp mô tả chi tiết lỗi trùng lặp.
     */
    public DuplicateResourceException(String message) {
        super(message);
    }
}
