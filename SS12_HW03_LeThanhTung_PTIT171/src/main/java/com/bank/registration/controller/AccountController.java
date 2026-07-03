package com.bank.registration.controller;

import com.bank.registration.dto.AccountRegistrationRequest;
import com.bank.registration.dto.AccountRegistrationResponse;
import com.bank.registration.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller cung cấp các API endpoint liên quan đến đăng ký và quản lý tài khoản.
 * 
 * @author Antigravity
 */
@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    /**
     * API Endpoint thực hiện đăng ký mở tài khoản cơ bản.
     * Sử dụng annotation @Valid để tự động kiểm tra tính hợp lệ của dữ liệu đầu vào.
     *
     * @param request Dữ liệu yêu cầu đăng ký mở tài khoản được gửi dưới dạng JSON trong Request Body.
     * @return Phản hồi chứa DTO kết quả đăng ký thành công với HTTP Status Code 201 (Created).
     */
    @PostMapping("/register")
    public ResponseEntity<AccountRegistrationResponse> registerAccount(
            @Valid @RequestBody AccountRegistrationRequest request) {
        
        // Gọi Service xử lý nghiệp vụ đăng ký tài khoản
        AccountRegistrationResponse response = accountService.registerAccount(request);
        
        // Trả về kết quả cho Client với HTTP Status 201 Created
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
