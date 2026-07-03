package com.bank.registration.service.impl;

import com.bank.registration.dto.AccountRegistrationRequest;
import com.bank.registration.dto.AccountRegistrationResponse;
import com.bank.registration.entity.Account;
import com.bank.registration.enums.AccountStatus;
import com.bank.registration.exception.DuplicateResourceException;
import com.bank.registration.repository.AccountRepository;
import com.bank.registration.validator.AccountValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Lớp kiểm thử đơn vị cho AccountServiceImpl sau khi đã được Refactor.
 * Mock các hành vi của AccountValidator và AccountRepository.
 * 
 * @author Antigravity
 */
@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountValidator accountValidator;

    @InjectMocks
    private AccountServiceImpl accountService;

    private AccountRegistrationRequest request;

    /**
     * Khởi tạo dữ liệu mẫu trước mỗi ca kiểm thử.
     */
    @BeforeEach
    void setUp() {
        request = AccountRegistrationRequest.builder()
                .fullName("Nguyễn Văn An")
                .phone("0987654321")
                .email("an.nguyenvan@gmail.com")
                .citizenId("123456789012")
                .build();
    }

    /**
     * Ca kiểm thử thành công: Nghiệp vụ đăng ký hoạt động bình thường khi validator không báo lỗi.
     * Mong đợi: Trả về response hợp lệ, sinh số tài khoản ngẫu nhiên và lưu thành công.
     */
    @Test
    @DisplayName("Đăng ký tài khoản thành công - Không có lỗi nghiệp vụ")
    void registerAccount_Success() {
        // Giả lập Validator: Cho phép đi qua (không ném Exception)
        doNothing().when(accountValidator).validateRegistration(any(AccountRegistrationRequest.class));

        // Giả lập Repository: Số tài khoản ngẫu nhiên sinh ra chưa tồn tại
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);

        // Giả lập Repository: Lưu thành công thực thể
        Account savedAccount = Account.builder()
                .accountId("uuid-saved-555")
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .email(request.getEmail().toLowerCase())
                .citizenId(request.getCitizenId())
                .accountNumber("9876543210")
                .status(AccountStatus.PENDING)
                .build();
        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

        // Thực thi kiểm thử
        AccountRegistrationResponse response = accountService.registerAccount(request);

        // Kiểm tra kết quả
        assertNotNull(response);
        assertEquals("uuid-saved-555", response.getAccountId());
        assertEquals("9876543210", response.getAccountNumber());
        assertEquals(AccountStatus.PENDING, response.getStatus());

        // Xác minh các tương tác
        verify(accountValidator, times(1)).validateRegistration(request);
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    /**
     * Ca kiểm thử thất bại: Validator phát hiện dữ liệu trùng lặp và ném lỗi.
     * Mong đợi: Lỗi được ném trực tiếp lên Controller mà không tiếp tục lưu vào DB.
     */
    @Test
    @DisplayName("Đăng ký thất bại - Lỗi phát sinh từ Validator")
    void registerAccount_ValidationError() {
        // Giả lập Validator: Ném DuplicateResourceException
        doThrow(new DuplicateResourceException("Số điện thoại này đã được đăng ký trong hệ thống!"))
                .when(accountValidator).validateRegistration(any(AccountRegistrationRequest.class));

        // Thực thi kiểm thử và bắt lỗi
        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, () -> {
            accountService.registerAccount(request);
        });

        // Kiểm tra lỗi
        assertEquals("Số điện thoại này đã được đăng ký trong hệ thống!", exception.getMessage());

        // Xác minh không lưu vào DB
        verify(accountRepository, never()).save(any(Account.class));
    }
}
