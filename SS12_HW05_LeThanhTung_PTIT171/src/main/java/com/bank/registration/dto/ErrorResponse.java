package com.bank.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) đại diện cho phản hồi lỗi chuẩn hóa của hệ thống.
 * Cấu trúc JSON thống nhất gửi về cho Client khi xảy ra bất kỳ lỗi nào.
 * 
 * @author Antigravity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

    /**
     * Thời điểm xảy ra lỗi, định dạng String ISO-8601.
     */
    private String timestamp;

    /**
     * Mã HTTP Status Code tương ứng của lỗi (ví dụ: 400, 404, 500).
     */
    private int status;

    /**
     * Tên mô tả ngắn gọn của lỗi (ví dụ: "Bad Request", "Internal Server Error").
     */
    private String error;

    /**
     * Thông điệp chi tiết mô tả lỗi. Có thể là một chuỗi văn bản (String) hoặc một đối tượng cấu trúc (ví dụ: Map các lỗi validation).
     */
    private Object message;

    /**
     * Đường dẫn URI mà Client đã gửi yêu cầu dẫn đến lỗi.
     */
    private String path;
}
