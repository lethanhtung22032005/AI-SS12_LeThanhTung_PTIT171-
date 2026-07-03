package com.bank.registration.validator.impl;

import com.bank.registration.dto.AccountRegistrationRequest;
import com.bank.registration.exception.DuplicateResourceException;
import com.bank.registration.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/**
 * Lớp kiểm thử đơn vị cho AccountValidatorImpl.
 * Xác minh tính đúng đắn của logic kiểm tra trùng lặp dữ liệu trước khi đăng ký.
 * 
 * @author Antigravity
 */
@ExtendWith(MockitoExtension.class)
class AccountValidatorImplTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountValidatorImpl accountValidator;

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
     * Ca kiểm thử thành công: Dữ liệu hoàn toàn không bị trùng lặp.
     * Mong đợi: Không ném ra bất kỳ ngoại lệ nào.
     */
    @Test
    @DisplayName("Validate thành công - Không trùng dữ liệu")
    void validateRegistration_Success() {
        when(accountRepository.existsByPhone(anyString())).thenReturn(false);
        when(accountRepository.existsByEmail(anyString())).thenReturn(false);
        when(accountRepository.existsByCitizenId(anyString())).thenReturn(false);

        // Chạy hàm validate, không mong đợi lỗi
        accountValidator.validateRegistration(request);

        verify(accountRepository, times(1)).existsByPhone(request.getPhone());
        verify(accountRepository, times(1)).existsByEmail(request.getEmail().toLowerCase());
        verify(accountRepository, times(1)).existsByCitizenId(request.getCitizenId());
    }

    /**
     * Ca kiểm thử thất bại: SĐT trùng lặp.
     * Mong đợi: Ném ra DuplicateResourceException.
     */
    @Test
    @DisplayName("Validate thất bại - Trùng số điện thoại")
    void validateRegistration_DuplicatePhone() {
        when(accountRepository.existsByPhone(request.getPhone())).thenReturn(true);

        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, () -> {
            accountValidator.validateRegistration(request);
        });

        assertEquals("Số điện thoại này đã được đăng ký trong hệ thống!", exception.getMessage());
        verify(accountRepository, never()).existsByEmail(anyString());
    }

    /**
     * Ca kiểm thử thất bại: Email trùng lặp.
     * Mong đợi: Ném ra DuplicateResourceException.
     */
    @Test
    @DisplayName("Validate thất bại - Trùng Email")
    void validateRegistration_DuplicateEmail() {
        when(accountRepository.existsByPhone(request.getPhone())).thenReturn(false);
        when(accountRepository.existsByEmail(request.getEmail().toLowerCase())).thenReturn(true);

        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, () -> {
            accountValidator.validateRegistration(request);
        });

        assertEquals("Địa chỉ Email này đã được đăng ký trong hệ thống!", exception.getMessage());
        verify(accountRepository, never()).existsByCitizenId(anyString());
    }

    /**
     * Ca kiểm thử thất bại: CCCD trùng lặp.
     * Mong đợi: Ném ra DuplicateResourceException.
     */
    @Test
    @DisplayName("Validate thất bại - Trùng số CCCD")
    void validateRegistration_DuplicateCitizenId() {
        when(accountRepository.existsByPhone(request.getPhone())).thenReturn(false);
        when(accountRepository.existsByEmail(request.getEmail().toLowerCase())).thenReturn(false);
        when(accountRepository.existsByCitizenId(request.getCitizenId())).thenReturn(true);

        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, () -> {
            accountValidator.validateRegistration(request);
        });

        assertEquals("Số CCCD này đã được đăng ký trong hệ thống!", exception.getMessage());
    }
}
