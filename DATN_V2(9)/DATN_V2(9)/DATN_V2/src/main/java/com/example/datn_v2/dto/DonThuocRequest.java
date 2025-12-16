package com.example.datn_v2.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class DonThuocRequest {

    private Integer id;

    @NotNull(message = "Khách hàng không được để trống")
    private Integer idKhachHang;

    @NotNull(message = "Bác sĩ không được để trống")
    private Integer idBacSi;

    private String tenDonThuoc;

    @NotNull(message = "Ngày kê đơn không được để trống")
    private LocalDate ngayKeDon;

    private String ghiChu;
}
