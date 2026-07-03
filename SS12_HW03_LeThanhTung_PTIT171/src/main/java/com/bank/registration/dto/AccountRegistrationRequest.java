package com.bank.registration.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) nhận yêu cầu đăng ký mở tài khoản từ Client.
 * Chứa các ràng buộc dữ liệu (Validation) theo quy định nghiệp vụ.
 * 
 * @author Antigravity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountRegistrationRequest {

    /**
     * Họ và tên đầy đủ của khách hàng đăng ký mở tài khoản.
     * Ràng buộc: Không được để trống, từ 2 đến 100 ký tự.
     */
    @NotBlank(message = "Họ và tên không được để trống")
    @Size(min = 2, max = 100, message = "Họ và tên phải từ 2 đến 100 ký tự")
    private String fullName;

    /**
     * Số điện thoại của khách hàng.
     * Ràng buộc: Không được để trống, đúng định dạng số điện thoại Việt Nam (10 chữ số, bắt đầu bằng 03, 05, 07, 08, 09 hoặc tiền tố +84).
     */
    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(0|\\+84)(3|5|7|8|9)\\d{8}$", message = "Số điện thoại không đúng định dạng Việt Nam")
    private String phone;

    /**
     * Địa chỉ Email liên hệ của khách hàng.
     * Ràng buộc: Không được để trống, đúng định dạng email tiêu chuẩn.
     */
    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;

    /**
     * Số Căn cước công dân (CCCD) của khách hàng.
     * Ràng buộc: Không được để trống, phải chứa đúng 12 chữ số.
     */
    @NotBlank(message = "Số CCCD không được để trống")
    @Pattern(regexp = "^\\d{12}$", message = "Số CCCD phải gồm đúng 12 chữ số")
    private String citizenId;
}
