package com.bank.registration.service.impl;

import com.bank.registration.dto.AccountRegistrationRequest;
import com.bank.registration.dto.AccountRegistrationResponse;
import com.bank.registration.entity.Account;
import com.bank.registration.enums.AccountStatus;
import com.bank.registration.exception.DuplicateResourceException;
import com.bank.registration.repository.AccountRepository;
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
 * Lớp kiểm thử đơn vị (Unit Test) cho Service Implementation: AccountServiceImpl.
 * Sử dụng JUnit 5 và Mockito để giả lập tầng Repository.
 * 
 * @author Antigravity
 */
@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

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
     * Ca kiểm thử thành công: Đăng ký mở tài khoản cơ bản với thông tin hợp lệ và không trùng lặp.
     * Mong đợi: Trả về kết quả chứa accountId tự sinh, accountNumber gồm 10 chữ số, status là PENDING.
     */
    @Test
    @DisplayName("Đăng ký tài khoản thành công - Thông tin hợp lệ")
    void registerAccount_Success() {
        // Giả lập Repository: Không có trường nào bị trùng lặp
        when(accountRepository.existsByPhone(anyString())).thenReturn(false);
        when(accountRepository.existsByEmail(anyString())).thenReturn(false);
        when(accountRepository.existsByCitizenId(anyString())).thenReturn(false);
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);

        // Giả lập hàm save trả về đối tượng Account đã lưu (có accountId tự sinh)
        Account savedAccount = Account.builder()
                .accountId("mock-uuid-123456")
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .email(request.getEmail())
                .citizenId(request.getCitizenId())
                .accountNumber("1234567890")
                .status(AccountStatus.PENDING)
                .build();
        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

        // Thực thi kiểm thử
        AccountRegistrationResponse response = accountService.registerAccount(request);

        // Kiểm tra kết quả trả về
        assertNotNull(response);
        assertEquals("mock-uuid-123456", response.getAccountId());
        assertEquals("1234567890", response.getAccountNumber());
        assertEquals(AccountStatus.PENDING, response.getStatus());

        // Xác minh Repository được gọi đúng số lần
        verify(accountRepository, times(1)).existsByPhone(request.getPhone());
        verify(accountRepository, times(1)).existsByEmail(request.getEmail());
        verify(accountRepository, times(1)).existsByCitizenId(request.getCitizenId());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    /**
     * Ca kiểm thử thất bại: Số điện thoại đã được đăng ký trước đó.
     * Mong đợi: Ném ra DuplicateResourceException.
     */
    @Test
    @DisplayName("Đăng ký thất bại - Trùng số điện thoại")
    void registerAccount_DuplicatePhone() {
        // Giả lập Repository: Số điện thoại đã tồn tại
        when(accountRepository.existsByPhone(request.getPhone())).thenReturn(true);

        // Thực thi kiểm thử và bắt ngoại lệ
        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, () -> {
            accountService.registerAccount(request);
        });

        // Kiểm tra thông điệp ngoại lệ
        assertEquals("Số điện thoại này đã được đăng ký trong hệ thống!", exception.getMessage());
        
        // Xác minh các bước sau không được thực hiện
        verify(accountRepository, never()).existsByEmail(anyString());
        verify(accountRepository, never()).save(any(Account.class));
    }

    /**
     * Ca kiểm thử thất bại: Email đã được đăng ký trước đó.
     * Mong đợi: Ném ra DuplicateResourceException.
     */
    @Test
    @DisplayName("Đăng ký thất bại - Trùng Email")
    void registerAccount_DuplicateEmail() {
        // Giả lập Repository: SĐT chưa trùng nhưng Email đã tồn tại
        when(accountRepository.existsByPhone(request.getPhone())).thenReturn(false);
        when(accountRepository.existsByEmail(request.getEmail())).thenReturn(true);

        // Thực thi kiểm thử và bắt ngoại lệ
        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, () -> {
            accountService.registerAccount(request);
        });

        // Kiểm tra thông điệp ngoại lệ
        assertEquals("Địa chỉ Email này đã được đăng ký trong hệ thống!", exception.getMessage());

        // Xác minh các bước sau không được thực hiện
        verify(accountRepository, never()).existsByCitizenId(anyString());
        verify(accountRepository, never()).save(any(Account.class));
    }

    /**
     * Ca kiểm thử thất bại: Số CCCD đã được đăng ký trước đó.
     * Mong đợi: Ném ra DuplicateResourceException.
     */
    @Test
    @DisplayName("Đăng ký thất bại - Trùng số CCCD")
    void registerAccount_DuplicateCitizenId() {
        // Giả lập Repository: SĐT, Email chưa trùng nhưng CCCD đã tồn tại
        when(accountRepository.existsByPhone(request.getPhone())).thenReturn(false);
        when(accountRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(accountRepository.existsByCitizenId(request.getCitizenId())).thenReturn(true);

        // Thực thi kiểm thử và bắt ngoại lệ
        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, () -> {
            accountService.registerAccount(request);
        });

        // Kiểm tra thông điệp ngoại lệ
        assertEquals("Số CCCD này đã được đăng ký trong hệ thống!", exception.getMessage());

        // Xác minh không gọi hàm save
        verify(accountRepository, never()).save(any(Account.class));
    }
}
