package com.bank.registration.service.impl;

import com.bank.registration.dto.AccountRegistrationRequest;
import com.bank.registration.dto.AccountRegistrationResponse;
import com.bank.registration.entity.Account;
import com.bank.registration.enums.AccountStatus;
import com.bank.registration.exception.DuplicateResourceException;
import com.bank.registration.repository.AccountRepository;
import com.bank.registration.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Random;

/**
 * Lớp triển khai các nghiệp vụ của AccountService.
 * Xử lý việc kiểm tra ràng buộc nghiệp vụ (trùng lặp) và lưu trữ thông tin tài khoản khách hàng.
 * 
 * @author Antigravity
 */
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final Random random = new Random();

    /**
     * Thực hiện đăng ký mở tài khoản cơ bản.
     * Áp dụng Transactional để đảm bảo tính toàn vẹn dữ liệu khi ghi vào Database.
     *
     * @param request Thông tin đăng ký tài khoản từ Client.
     * @return DTO chứa thông tin tài khoản được tạo thành công.
     */
    @Override
    @Transactional
    public AccountRegistrationResponse registerAccount(AccountRegistrationRequest request) {
        
        // 1. Kiểm tra trùng lặp dữ liệu trước khi đăng ký
        
        // Kiểm tra số điện thoại đã tồn tại chưa
        if (accountRepository.existsByPhone(request.getPhone())) {
            throw new DuplicateResourceException("Số điện thoại này đã được đăng ký trong hệ thống!");
        }

        // Kiểm tra địa chỉ Email đã tồn tại chưa
        if (accountRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Địa chỉ Email này đã được đăng ký trong hệ thống!");
        }

        // Kiểm tra số Căn cước công dân (CCCD) đã tồn tại chưa
        if (accountRepository.existsByCitizenId(request.getCitizenId())) {
            throw new DuplicateResourceException("Số CCCD này đã được đăng ký trong hệ thống!");
        }

        // 2. Sinh số tài khoản ngân hàng ngẫu nhiên và đảm bảo duy nhất
        String accountNumber = generateUniqueAccountNumber();

        // 3. Tạo đối tượng Entity Account và lưu vào cơ sở dữ liệu
        Account account = Account.builder()
                .fullName(request.getFullName().trim())
                .phone(request.getPhone().trim())
                .email(request.getEmail().trim())
                .citizenId(request.getCitizenId().trim())
                .accountNumber(accountNumber)
                .status(AccountStatus.PENDING) // Trạng thái mặc định ban đầu là PENDING
                .build();

        // Lưu vào Database, trường accountId sẽ tự động được sinh bằng UUID (xem cấu hình @GeneratedValue)
        Account savedAccount = accountRepository.save(account);

        // 4. Chuyển đổi Entity sang DTO Response để trả về cho Client
        return AccountRegistrationResponse.builder()
                .accountId(savedAccount.getAccountId())
                .accountNumber(savedAccount.getAccountNumber())
                .status(savedAccount.getStatus())
                .build();
    }

    /**
     * Phương thức sinh ngẫu nhiên số tài khoản ngân hàng gồm 10 chữ số.
     * Thực hiện kiểm tra trùng lặp trong cơ sở dữ liệu để đảm bảo tính duy nhất.
     *
     * @return Số tài khoản duy nhất gồm 10 chữ số.
     */
    private String generateUniqueAccountNumber() {
        String accountNumber;
        do {
            StringBuilder sb = new StringBuilder();
            // Đảm bảo chữ số đầu tiên khác 0 (từ 1 đến 9)
            sb.append(random.nextInt(9) + 1);
            // Sinh 9 chữ số tiếp theo từ 0 đến 9
            for (int i = 0; i < 9; i++) {
                sb.append(random.nextInt(10));
            }
            accountNumber = sb.toString();
            // Tiếp tục sinh lại nếu số tài khoản này ngẫu nhiên trùng với tài khoản khác trong DB
        } while (accountRepository.existsByAccountNumber(accountNumber));
        
        return accountNumber;
    }
}
