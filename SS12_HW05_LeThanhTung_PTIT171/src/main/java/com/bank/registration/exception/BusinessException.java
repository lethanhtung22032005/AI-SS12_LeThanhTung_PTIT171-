package com.bank.registration.exception;

/**
 * Lớp ngoại lệ cơ sở (Base Exception) cho tất cả các lỗi liên quan đến nghiệp vụ (Business Logic).
 * Tất cả các ngoại lệ nghiệp vụ tùy chỉnh trong hệ thống nên kế thừa từ lớp này.
 * 
 * @author Antigravity
 */
public class BusinessException extends RuntimeException {

    /**
     * Khởi tạo ngoại lệ với thông điệp chi tiết.
     *
     * @param message Thông điệp mô tả chi tiết lỗi nghiệp vụ.
     */
    public BusinessException(String message) {
        super(message);
    }
}
