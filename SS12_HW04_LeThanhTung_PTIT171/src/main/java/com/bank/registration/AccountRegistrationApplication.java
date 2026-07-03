package com.bank.registration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lớp cấu hình chính và điểm khởi chạy (Entry Point) của ứng dụng đăng ký tài khoản ngân hàng.
 * Sử dụng annotation @SpringBootApplication để tự động cấu hình và quét các component.
 * 
 * @author Antigravity
 */
@SpringBootApplication
public class AccountRegistrationApplication {

    /**
     * Phương thức khởi chạy chính của ứng dụng Java.
     *
     * @param args Các tham số dòng lệnh truyền vào khi khởi chạy (nếu có).
     */
    public static void main(String[] args) {
        SpringApplication.run(AccountRegistrationApplication.class, args);
    }
}
