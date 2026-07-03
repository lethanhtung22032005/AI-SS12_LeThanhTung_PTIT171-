package com.bank.registration.validator;

import com.bank.registration.dto.AccountRegistrationRequest;

/**
 * Interface định nghĩa các phương thức kiểm tra và kiểm định tính hợp lệ của dữ liệu tài khoản
 * liên quan đến các quy tắc nghiệp vụ (Business Validation).
 * 
 * @author Antigravity
 */
public interface AccountValidator {

    /**
     * Thực hiện kiểm tra tính hợp lệ của yêu cầu đăng ký tài khoản.
     * Xác minh xem thông tin email, số điện thoại hoặc số CCCD đã tồn tại trong hệ thống hay chưa.
     *
     * @param request Thông tin đăng ký tài khoản từ Client.
     * @throws com.bank.registration.exception.DuplicateResourceException nếu phát hiện dữ liệu trùng lặp.
     */
    void validateRegistration(AccountRegistrationRequest request);
}
