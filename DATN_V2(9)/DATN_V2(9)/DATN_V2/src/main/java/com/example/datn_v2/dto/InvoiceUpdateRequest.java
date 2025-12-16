package com.example.datn_v2.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class InvoiceUpdateRequest {
    @NotBlank
    private String hinhThucThanhToan; // "Tiền mặt" | "Chuyển khoản" | "Thẻ"

    private String ghiChu;

    @NotBlank
    private String trangThai; // "Đang xử lý" | "Đã thanh toán" | "Hủy"
}
