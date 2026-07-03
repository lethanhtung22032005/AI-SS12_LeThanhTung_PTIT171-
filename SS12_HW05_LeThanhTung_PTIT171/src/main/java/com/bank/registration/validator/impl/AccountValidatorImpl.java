package com.bank.registration.validator.impl;

import com.bank.registration.dto.AccountRegistrationRequest;
import com.bank.registration.exception.DuplicateResourceException;
import com.bank.registration.repository.AccountRepository;
import com.bank.registration.validator.AccountValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Lớp triển khai của AccountValidator.
 * Thực hiện các kiểm tra nghiệp vụ như trùng lặp thông tin email, phone và citizenId trong Database.
 * Sử dụng SLF4J để ghi log phục vụ giám sát.
 * 
 * @author Antigravity
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AccountValidatorImpl implements AccountValidator {

    private final AccountRepository accountRepository;

    /**
     * Kiểm tra tính hợp lệ của yêu cầu đăng ký mở tài khoản.
     * Thực hiện kiểm tra trùng lặp cho Email, SĐT và CCCD.
     *
     * @param request Yêu cầu đăng ký tài khoản.
     * @throws DuplicateResourceException nếu có bất kỳ dữ liệu nào bị trùng lặp.
     */
    @Override
    public void validateRegistration(AccountRegistrationRequest request) {
        log.info("[Validation] Bắt đầu kiểm tra nghiệp vụ cho yêu cầu đăng ký.");

        // Kiểm tra số điện thoại trùng lặp
        String phone = request.getPhone().trim();
        if (accountRepository.existsByPhone(phone)) {
            log.warn("[Validation] Số điện thoại {} đã tồn tại trên hệ thống.", phone);
            throw new DuplicateResourceException("Số điện thoại này đã được đăng ký trong hệ thống!");
        }

        // Kiểm tra Email trùng lặp (chuẩn hóa về chữ thường để so khớp case-insensitive)
        String email = request.getEmail().trim().toLowerCase();
        if (accountRepository.existsByEmail(email)) {
            log.warn("[Validation] Email {} đã tồn tại trên hệ thống.", email);
            throw new DuplicateResourceException("Địa chỉ Email này đã được đăng ký trong hệ thống!");
        }

        // Kiểm tra số CCCD trùng lặp
        String citizenId = request.getCitizenId().trim();
        if (accountRepository.existsByCitizenId(citizenId)) {
            log.warn("[Validation] Số CCCD {} đã tồn tại trên hệ thống.", citizenId);
            throw new DuplicateResourceException("Số CCCD này đã được đăng ký trong hệ thống!");
        }

        log.info("[Validation] Kiểm tra nghiệp vụ thành công. Không phát hiện trùng lặp dữ liệu.");
    }
}
