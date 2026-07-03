package com.bank.registration.controller;

import com.bank.registration.dto.AccountRegistrationRequest;
import com.bank.registration.dto.AccountRegistrationResponse;
import com.bank.registration.enums.AccountStatus;
import com.bank.registration.exception.DuplicateResourceException;
import com.bank.registration.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Lớp kiểm thử đơn vị cho AccountController sau khi refactor.
 * Xác minh tính đúng đắn của HTTP Status và cấu trúc ErrorResponse trả về khi gặp lỗi.
 * 
 * @author Antigravity
 */
@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountRegistrationRequest validRequest;

    /**
     * Khởi tạo dữ liệu mẫu hợp lệ trước mỗi ca kiểm thử.
     */
    @BeforeEach
    void setUp() {
        validRequest = AccountRegistrationRequest.builder()
                .fullName("Nguyễn Văn An")
                .phone("0987654321")
                .email("an.nguyenvan@gmail.com")
                .citizenId("123456789012")
                .build();
    }

    /**
     * Ca kiểm thử thành công: Đăng ký hợp lệ.
     * Mong đợi: Trả về HTTP 201 Created và thông tin tài khoản được sinh ra.
     */
    @Test
    @DisplayName("POST /register - Thành công")
    void registerAccount_Success() throws Exception {
        AccountRegistrationResponse expectedResponse = AccountRegistrationResponse.builder()
                .accountId("uuid-123456789")
                .accountNumber("9876543210")
                .status(AccountStatus.PENDING)
                .build();

        when(accountService.registerAccount(any(AccountRegistrationRequest.class)))
                .thenReturn(expectedResponse);

        mockMvc.perform(post("/api/v1/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountId").value("uuid-123456789"))
                .andExpect(jsonPath("$.accountNumber").value("9876543210"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    /**
     * Ca kiểm thử thất bại do lỗi Validation:
     * Mong đợi: Trả về HTTP 400 Bad Request và cấu trúc ErrorResponse mới có chứa 'path' và 'timestamp'.
     */
    @Test
    @DisplayName("POST /register - Thất bại do lỗi Validation đầu vào")
    void registerAccount_ValidationFailed() throws Exception {
        AccountRegistrationRequest invalidRequest = AccountRegistrationRequest.builder()
                .fullName("") // Lỗi @NotBlank
                .phone("123") // Sai định dạng
                .email("invalid-email") // Sai định dạng
                .citizenId("123") // Thiếu chữ số
                .build();

        mockMvc.perform(post("/api/v1/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/api/v1/accounts/register"))
                .andExpect(jsonPath("$.message.fullName").exists())
                .andExpect(jsonPath("$.message.phone").exists())
                .andExpect(jsonPath("$.message.email").exists())
                .andExpect(jsonPath("$.message.citizenId").exists());
    }

    /**
     * Ca kiểm thử thất bại do lỗi trùng lặp tài nguyên (SĐT/Email/CCCD).
     * Mong đợi: Trả về HTTP 400 Bad Request và cấu trúc ErrorResponse chứa thông điệp lỗi nghiệp vụ.
     */
    @Test
    @DisplayName("POST /register - Thất bại do trùng lặp tài nguyên")
    void registerAccount_DuplicateResource() throws Exception {
        when(accountService.registerAccount(any(AccountRegistrationRequest.class)))
                .thenThrow(new DuplicateResourceException("Số điện thoại này đã được đăng ký trong hệ thống!"));

        mockMvc.perform(post("/api/v1/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/api/v1/accounts/register"))
                .andExpect(jsonPath("$.message").value("Số điện thoại này đã được đăng ký trong hệ thống!"));
    }

    /**
     * Ca kiểm thử thất bại do lỗi hệ thống không xác định.
     * Mong đợi: Trả về HTTP 500 Internal Server Error và thông điệp lỗi hệ thống chung.
     */
    @Test
    @DisplayName("POST /register - Thất bại do lỗi hệ thống không xác định")
    void registerAccount_InternalServerError() throws Exception {
        when(accountService.registerAccount(any(AccountRegistrationRequest.class)))
                .thenThrow(new RuntimeException("Lỗi kết nối CSDL"));

        mockMvc.perform(post("/api/v1/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.path").value("/api/v1/accounts/register"))
                .andExpect(jsonPath("$.message").value("Đã xảy ra lỗi hệ thống nghiêm trọng trong thời gian chạy!"));
    }
}
