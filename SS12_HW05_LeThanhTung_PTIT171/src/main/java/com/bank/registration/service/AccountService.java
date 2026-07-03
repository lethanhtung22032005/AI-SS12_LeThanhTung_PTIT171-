package com.bank.registration.service;

import com.bank.registration.dto.AccountRegistrationRequest;
import com.bank.registration.dto.AccountRegistrationResponse;

/**
 * Service Interface cung cấp các nghiệp vụ liên quan đến quản lý và đăng ký tài khoản.
 * 
 * @author Antigravity
 */
public interface AccountService {

    /**
     * Thực hiện nghiệp vụ đăng ký mở tài khoản cơ bản cho khách hàng.
     * Kiểm tra các ràng buộc trùng lặp, sinh số tài khoản ngẫu nhiên, và lưu vào CSDL.
     *
     * @param request Thông tin đăng ký tài khoản gửi từ Client.
     * @return Thông tin tài khoản được đăng ký thành công bao gồm ID, số tài khoản, và trạng thái.
     * @throws com.bank.registration.exception.DuplicateResourceException nếu phát hiện dữ liệu email, phone, hoặc citizenId trùng lặp.
     */
    AccountRegistrationResponse registerAccount(AccountRegistrationRequest request);
}
