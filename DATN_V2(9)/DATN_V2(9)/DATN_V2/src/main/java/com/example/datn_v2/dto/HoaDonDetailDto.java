// src/main/java/com/example/datn_v2/dto/HoaDonDetailDto.java
package com.example.datn_v2.dto;

import com.example.datn_v2.entity.ChiTietDieuTri;
import com.example.datn_v2.entity.HoaDon;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class HoaDonDetailDto {

    private Integer id;
    private String maHoaDon;
    private LocalDateTime ngayLap;
    private String hinhThucThanhToan;
    private String trangThai;
    private BigDecimal soTien;
    private String nguoiTao;

    // THÊM:
    private Integer khachHangId;
    private String ghiChu;

    private List<ChiTietDieuTri> items;
    private List<HoaDonThuocItemDto> thuocItems;

    private BigDecimal tongDichVu;
    private BigDecimal tongThuoc;

    public static HoaDonDetailDto from(HoaDon hd,
                                       List<ChiTietDieuTri> dvList,
                                       List<HoaDonThuocItemDto> thuocItems,
                                       BigDecimal tongDichVu,
                                       BigDecimal tongThuoc) {

        if (tongDichVu == null) tongDichVu = BigDecimal.ZERO;
        if (tongThuoc == null) tongThuoc = BigDecimal.ZERO;

        return HoaDonDetailDto.builder()
                .id(hd.getId())
                .maHoaDon(hd.getMaHoaDon())
                .ngayLap(hd.getNgayLap())
                .hinhThucThanhToan(hd.getHinhThucThanhToan())
                .trangThai(hd.getTrangThai())
                .soTien(hd.getSoTien())
                .nguoiTao(hd.getNguoiTao() != null ? hd.getNguoiTao().getHoTen() : null)

                // THÊM:
                .khachHangId(hd.getKhachHang() != null ? hd.getKhachHang().getId() : null)
                .ghiChu(hd.getGhiChu())

                .items(dvList)
                .thuocItems(thuocItems)
                .tongDichVu(tongDichVu)
                .tongThuoc(tongThuoc)
                .build();
    }
}
