package com.bank.registration.repository;

import com.bank.registration.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Interface cung cấp các phương thức truy vấn cơ sở dữ liệu cho thực thể Account.
 * Kế thừa JpaRepository từ Spring Data JPA.
 * 
 * @author Antigravity
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, String> {

    /**
     * Kiểm tra sự tồn tại của Email trong hệ thống.
     *
     * @param email Địa chỉ Email cần kiểm tra.
     * @return true nếu Email đã tồn tại, ngược lại false.
     */
    boolean existsByEmail(String email);

    /**
     * Kiểm tra sự tồn tại của Số điện thoại trong hệ thống.
     *
     * @param phone Số điện thoại cần kiểm tra.
     * @return true nếu số điện thoại đã tồn tại, ngược lại false.
     */
    boolean existsByPhone(String phone);

    /**
     * Kiểm tra sự tồn tại của Số Căn cước công dân (CCCD) trong hệ thống.
     *
     * @param citizenId Số CCCD cần kiểm tra.
     * @return true nếu số CCCD đã tồn tại, ngược lại false.
     */
    boolean existsByCitizenId(String citizenId);

    /**
     * Kiểm tra sự tồn tại của Số tài khoản ngân hàng trong hệ thống.
     * Dùng để tránh việc trùng số tài khoản được sinh ngẫu nhiên.
     *
     * @param accountNumber Số tài khoản cần kiểm tra.
     * @return true nếu số tài khoản đã tồn tại, ngược lại false.
     */
    boolean existsByAccountNumber(String accountNumber);
}
