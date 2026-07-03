package com.bank.registration.service.impl;

import com.bank.registration.dto.AccountRegistrationRequest;
import com.bank.registration.dto.AccountRegistrationResponse;
import com.bank.registration.entity.Account;
import com.bank.registration.enums.AccountStatus;
import com.bank.registration.repository.AccountRepository;
import com.bank.registration.service.AccountService;
import com.bank.registration.validator.AccountValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Lớp triển khai các nghiệp vụ của AccountService.
 * Phân tách rõ ràng trách nhiệm validate bằng cách ủy quyền cho AccountValidator.
 * Sử dụng SLF4J để ghi log và ThreadLocalRandom để sinh số tài khoản hiệu năng cao.
 * 
 * @author Antigravity
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountValidator accountValidator;

    /**
     * Thực hiện nghiệp vụ đăng ký mở tài khoản cơ bản.
     *
     * @param request Thông tin đăng ký tài khoản từ Client.
     * @return DTO chứa kết quả đăng ký thành công.
     */
    @Override
    @Transactional
    public AccountRegistrationResponse registerAccount(AccountRegistrationRequest request) {
        log.info("[Service] Bắt đầu xử lý nghiệp vụ đăng ký tài khoản cho khách hàng: {}", request.getFullName());

        // 1. Ủy quyền việc validate trùng lặp cho AccountValidator (SOLID - SRP)
        accountValidator.validateRegistration(request);

        // 2. Sinh số tài khoản ngân hàng ngẫu nhiên, duy nhất
        String accountNumber = generateUniqueAccountNumber();
        log.info("[Service] Sinh thành công số tài khoản ngân hàng duy nhất: {}", accountNumber);

        // 3. Chuẩn hóa dữ liệu trước khi lưu trữ (email chuyển thành chữ thường để so khớp case-insensitive)
        String cleanedEmail = request.getEmail().trim().toLowerCase();

        Account account = Account.builder()
                .fullName(request.getFullName().trim())
                .phone(request.getPhone().trim())
                .email(cleanedEmail)
                .citizenId(request.getCitizenId().trim())
                .accountNumber(accountNumber)
                .status(AccountStatus.PENDING) // Thiết lập trạng thái mặc định ban đầu là PENDING
                .build();

        // Lưu bản ghi vào cơ sở dữ liệu
        Account savedAccount = accountRepository.save(account);
        log.info("[Service] Lưu thông tin tài khoản thành công vào Database với ID: {}", savedAccount.getAccountId());

        // 4. Trả về kết quả Response DTO cho Controller
        return AccountRegistrationResponse.builder()
                .accountId(savedAccount.getAccountId())
                .accountNumber(savedAccount.getAccountNumber())
                .status(savedAccount.getStatus())
                .build();
    }

    /**
     * Phương thức sinh ngẫu nhiên số tài khoản ngân hàng gồm 10 chữ số.
     * Sử dụng ThreadLocalRandom để nâng cao hiệu năng trong môi trường đa luồng.
     *
     * @return Số tài khoản duy nhất gồm 10 chữ số.
     */
    private String generateUniqueAccountNumber() {
        String accountNumber;
        ThreadLocalRandom random = ThreadLocalRandom.current();
        
        do {
            StringBuilder sb = new StringBuilder();
            // Chữ số đầu tiên ngẫu nhiên từ 1 đến 9 để không bị mất chữ số
            sb.append(random.nextInt(1, 10));
            // 9 chữ số tiếp theo ngẫu nhiên từ 0 đến 9
            for (int i = 0; i < 9; i++) {
                sb.append(random.nextInt(10));
            }
            accountNumber = sb.toString();
            // Tiếp tục sinh lại nếu trùng lặp số tài khoản trong cơ sở dữ liệu
        } while (accountRepository.existsByAccountNumber(accountNumber));

        return accountNumber;
    }
}
