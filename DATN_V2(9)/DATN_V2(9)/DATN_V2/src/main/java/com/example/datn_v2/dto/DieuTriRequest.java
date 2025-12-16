package com.example.datn_v2.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DieuTriRequest {
    @NotNull(message = "Thiếu khách hàng")
    private Integer idKhachHang;

    @NotNull(message = "Chọn dịch vụ")
    private Integer idDichVu;

    @NotNull(message = "Chọn bác sĩ")
    private Integer idBacSi;

    private Integer idTroThu;

    @NotNull @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate ngayDieuTri;

    private String rangSo;
    private String noiDung;

    @NotNull @Min(1)
    private Integer soLuong = 1;

    /** Nếu null ở backend sẽ tự lấy theo dịch vụ */
    private BigDecimal donGia;

    @NotNull
    private BigDecimal giamGia = BigDecimal.ZERO;

    @NotBlank(message = "Thiếu trạng thái")
    private String trangThai = "Kế hoạch";

}
