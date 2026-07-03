package com.bank.registration.dto;

import com.bank.registration.enums.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) đại diện cho phản hồi trả về cho Client sau khi đăng ký tài khoản thành công.
 * 
 * @author Antigravity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountRegistrationResponse {

    /**
     * ID định danh duy nhất của tài khoản vừa được tạo trong hệ thống.
     */
    private String accountId;

    /**
     * Số tài khoản ngân hàng sinh ngẫu nhiên cho khách hàng.
     */
    private String accountNumber;

    /**
     * Trạng thái hiện tại của tài khoản (Mặc định là PENDING).
     */
    private AccountStatus status;
}
