// src/main/java/com/example/datn_v2/dto/HoaDonThuocItemDto.java
package com.example.datn_v2.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class HoaDonThuocItemDto {

    /* ======== Thông tin THỦ THUẬT (nếu dùng chung list) ======== */
    private Integer dieuTriId;
    private LocalDate ngayDieuTri;
    private String tenDichVu;


    /* ======== Thông tin ĐƠN THUỐC ======== */
    private Integer donThuocId;      // ID đơn thuốc
    private String tenDonThuoc;      // Tên đơn thuốc


    /* ======== Thông tin THUỐC TRONG ĐƠN ======== */
    private Integer thuocId;         // ID thuốc
    private String tenThuoc;         // Tên thuốc
    private Integer soLuong;         // Số lượng thuốc
    private BigDecimal donGia;       // Giá bán từng thuốc
    private BigDecimal thanhTien;    // = soLuong * donGia
}
