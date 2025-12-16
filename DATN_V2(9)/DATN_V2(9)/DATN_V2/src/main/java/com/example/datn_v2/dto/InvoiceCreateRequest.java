package com.example.datn_v2.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter @Setter
public class InvoiceCreateRequest {
    @NotNull private Integer idKhachHang;
    @NotNull private Integer idNguoiTao; // tạm truyền lên, chưa có auth
    @NotBlank private String hinhThucThanhToan; // Tiền mặt/Chuyển khoản/Thẻ
    private String ghiChu;

    @NotNull @Size(min = 1)
    private List<Integer> chiTietDieuTriIds; // mỗi dòng sẽ gắn trọn vẹn vào 1 hóa đơn
}
