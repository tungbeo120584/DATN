package com.example.datn_v2.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class DichVuRequest {

    @NotBlank(message = "Tên dịch vụ không được để trống")
    private String tenDichVu;

    @NotNull(message = "Đơn giá không được để trống")
    @DecimalMin(value = "0", message = "Đơn giá phải >= 0")
    private BigDecimal donGia;

    // ID_LoaiDichVu
    private Integer loaiId;

    // Thời lượng (phút)
    @Min(value = 0, message = "Thời lượng phải >= 0")
    private Integer thoiLuongPhut;

    // 'Hoạt động' / 'Ngưng sử dụng'
    private String trangThai;

    private String moTaNgan;
    private String moTaChiTiet;

    // hiển thị nhanh trong các màn hình chọn dịch vụ
    private Boolean hienThiNhanh;
}
