package com.bank.registration.controller;

import com.bank.registration.dto.AccountRegistrationRequest;
import com.bank.registration.dto.AccountRegistrationResponse;
import com.bank.registration.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller cung cấp các API endpoint liên quan đến đăng ký và quản lý tài khoản.
 * Được bổ sung ghi log chi tiết cho các request và response.
 * 
 * @author Antigravity
 */
@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Slf4j
public class AccountController {

    private final AccountService accountService;

    /**
     * API Endpoint thực hiện đăng ký mở tài khoản cơ bản.
     * Sử dụng annotation @Valid để kiểm tra tính hợp lệ dữ liệu.
     *
     * @param request Dữ liệu yêu cầu đăng ký mở tài khoản từ Client.
     * @return Phản hồi chứa kết quả đăng ký thành công với HTTP Status Code 201 (Created).
     */
    @PostMapping("/register")
    public ResponseEntity<AccountRegistrationResponse> registerAccount(
            @Valid @RequestBody AccountRegistrationRequest request) {
        
        long startTime = System.currentTimeMillis();
        
        // Log bắt đầu nhận request và thông tin dữ liệu từ Client
        log.info("[Controller] Nhận yêu cầu đăng ký mở tài khoản mới.");
        log.info("[Controller] Dữ liệu Request: fullName='{}', email='{}', phone='{}', citizenId='{}'", 
                request.getFullName(), request.getEmail(), request.getPhone(), request.getCitizenId());

        // Gọi tầng Service xử lý nghiệp vụ
        AccountRegistrationResponse response = accountService.registerAccount(request);

        long duration = System.currentTimeMillis() - startTime;
        
        // Log kết quả đăng ký thành công và thời gian thực thi
        log.info("[Controller] Đăng ký mở tài khoản thành công cho khách hàng. Số tài khoản sinh ra: {}", 
                response.getAccountNumber());
        log.info("[Controller] Hoàn tất xử lý request thành công trong {} ms.", duration);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
