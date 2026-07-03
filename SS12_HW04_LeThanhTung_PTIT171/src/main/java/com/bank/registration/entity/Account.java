package com.bank.registration.entity;

import com.bank.registration.enums.AccountStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity đại diện cho bảng 'accounts' lưu trữ thông tin đăng ký tài khoản khách hàng.
 * 
 * @author Antigravity
 */
@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {

    /**
     * ID định danh duy nhất cho bản ghi tài khoản, được sinh tự động bằng UUID.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "account_id", length = 36, nullable = false, updatable = false)
    private String accountId;

    /**
     * Họ và tên đầy đủ của khách hàng.
     */
    @Column(name = "full_name", length = 100, nullable = false)
    private String fullName;

    /**
     * Số điện thoại liên hệ của khách hàng.
     * Cần duy nhất trong hệ thống.
     */
    @Column(name = "phone", length = 15, nullable = false, unique = true)
    private String phone;

    /**
     * Địa chỉ Email cá nhân của khách hàng.
     * Cần duy nhất trong hệ thống.
     */
    @Column(name = "email", length = 100, nullable = false, unique = true)
    private String email;

    /**
     * Số Căn cước công dân (CCCD) gồm 12 chữ số.
     * Cần duy nhất trong hệ thống.
     */
    @Column(name = "citizen_id", length = 12, nullable = false, unique = true)
    private String citizenId;

    /**
     * Số tài khoản ngân hàng được sinh ngẫu nhiên và duy nhất khi đăng ký thành công.
     */
    @Column(name = "account_number", length = 20, nullable = false, unique = true)
    private String accountNumber;

    /**
     * Trạng thái tài khoản (PENDING hoặc ACTIVE).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private AccountStatus status;

    /**
     * Thời gian tạo tài khoản.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Trước khi lưu bản ghi vào Database, tự động thiết lập thời gian tạo là thời điểm hiện tại.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
