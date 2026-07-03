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
 * Lớp kiểm thử đơn vị (Unit Test) cho REST Controller: AccountController.
 * Sử dụng MockMvc để kiểm tra các HTTP Requests và HTTP Responses của API Endpoint.
 * Giả lập tầng Service bằng MockBean.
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
     * Ca kiểm thử thành công: Client gửi dữ liệu đăng ký hợp lệ.
     * Mong đợi: Trả về HTTP 201 Created và nội dung JSON chứa thông tin tài khoản được tạo.
     */
    @Test
    @DisplayName("POST /register - Thành công")
    void registerAccount_Success() throws Exception {
        AccountRegistrationResponse expectedResponse = AccountRegistrationResponse.builder()
                .accountId("uuid-123456789")
                .accountNumber("9876543210")
                .status(AccountStatus.PENDING)
                .build();

        // Giả lập Service trả về response thành công
        when(accountService.registerAccount(any(AccountRegistrationRequest.class)))
                .thenReturn(expectedResponse);

        // Thực hiện cuộc gọi API POST và kiểm tra kết quả
        mockMvc.perform(post("/api/v1/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountId").value("uuid-123456789"))
                .andExpect(jsonPath("$.accountNumber").value("9876543210"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    /**
     * Ca kiểm thử thất bại do Validation đầu vào: CCCD không đủ 12 số, email sai định dạng, họ tên trống.
     * Mong đợi: Trả về HTTP 400 Bad Request kèm thông điệp Validation Failed và chi tiết lỗi.
     */
    @Test
    @DisplayName("POST /register - Thất bại do lỗi Validation đầu vào")
    void registerAccount_ValidationFailed() throws Exception {
        AccountRegistrationRequest invalidRequest = AccountRegistrationRequest.builder()
                .fullName("") // Họ tên trống (lỗi @NotBlank)
                .phone("12345") // SĐT không đúng định dạng Việt Nam
                .email("sai-email") // Email sai định dạng (lỗi @Email)
                .citizenId("1234") // CCCD không đủ 12 số (lỗi @Pattern)
                .build();

        // Thực hiện cuộc gọi API POST và kiểm tra lỗi validation
        mockMvc.perform(post("/api/v1/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.message.fullName").exists())
                .andExpect(jsonPath("$.message.phone").exists())
                .andExpect(jsonPath("$.message.email").exists())
                .andExpect(jsonPath("$.message.citizenId").exists());
    }

    /**
     * Ca kiểm thử thất bại do trùng lặp tài nguyên (Số điện thoại, Email hoặc CCCD đã được đăng ký).
     * Mong đợi: Trả về HTTP 400 Bad Request kèm thông điệp trùng lặp.
     */
    @Test
    @DisplayName("POST /register - Thất bại do trùng lặp tài nguyên (SĐT/Email/CCCD)")
    void registerAccount_DuplicateResource() throws Exception {
        // Giả lập Service ném ra DuplicateResourceException khi đăng ký trùng dữ liệu
        when(accountService.registerAccount(any(AccountRegistrationRequest.class)))
                .thenThrow(new DuplicateResourceException("Số điện thoại này đã được đăng ký trong hệ thống!"));

        // Thực hiện cuộc gọi API POST và kiểm tra lỗi trùng lặp
        mockMvc.perform(post("/api/v1/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Duplicate Resource"))
                .andExpect(jsonPath("$.message").value("Số điện thoại này đã được đăng ký trong hệ thống!"));
    }

    /**
     * Ca kiểm thử thất bại do lỗi hệ thống không mong muốn.
     * Mong đợi: Trả về HTTP 500 Internal Server Error và thông điệp lỗi hệ thống chung.
     */
    @Test
    @DisplayName("POST /register - Thất bại do lỗi hệ thống bên trong")
    void registerAccount_InternalServerError() throws Exception {
        // Giả lập Service ném ra một Exception bất kỳ
        when(accountService.registerAccount(any(AccountRegistrationRequest.class)))
                .thenThrow(new RuntimeException("Lỗi kết nối cơ sở dữ liệu"));

        // Thực hiện cuộc gọi API POST và kiểm tra lỗi 500
        mockMvc.perform(post("/api/v1/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Đã xảy ra lỗi hệ thống nghiêm trọng, vui lòng liên hệ quản trị viên!"));
    }
}
