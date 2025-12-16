package com.example.datn_v2.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ThuocRequest {

    private Integer id; // dùng cho update

    @NotBlank(message = "Mã thuốc không được để trống")
    private String maThuoc;

    @NotBlank(message = "Tên thuốc không được để trống")
    private String tenThuoc;

    @NotNull(message = "Vui lòng chọn loại thuốc")
    private Integer idLoaiThuoc;

    @NotNull(message = "Số lượng tồn không được để trống")
    @Min(value = 0, message = "Số lượng tồn phải >= 0")
    private Integer soLuongTon;

    @NotBlank(message = "Đơn vị tính không được để trống")
    private String donViTinh;

    @DecimalMin(value = "0.0", inclusive = true, message = "Giá bán phải >= 0")
    @Digits(integer = 16, fraction = 2, message = "Giá bán không hợp lệ")
    private BigDecimal giaBan;

    private String ghiChu;
}
