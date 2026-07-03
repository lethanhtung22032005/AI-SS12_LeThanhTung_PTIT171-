package com.bank.registration.enums;

/**
 * Enum đại diện cho trạng thái của tài khoản ngân hàng.
 * Bao gồm trạng thái chờ kích hoạt (PENDING) và đã kích hoạt (ACTIVE).
 * 
 * @author Antigravity
 */
public enum AccountStatus {
    /**
     * Trạng thái chờ kích hoạt, đây là trạng thái mặc định khi tài khoản vừa được đăng ký thành công.
     */
    PENDING,

    /**
     * Trạng thái đã kích hoạt, tài khoản có thể sử dụng các dịch vụ giao dịch bình thường.
     */
    ACTIVE
}
