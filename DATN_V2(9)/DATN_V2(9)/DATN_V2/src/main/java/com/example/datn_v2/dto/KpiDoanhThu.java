package com.example.datn_v2.dto;

import java.math.BigDecimal;

/** KPI tổng hợp cho trang Doanh thu. */
public class KpiDoanhThu {
    private BigDecimal tongDoanhThu;
    private Long soHoaDon;
    private BigDecimal trungBinh;
    private BigDecimal daThuTienMat;
    private BigDecimal daThuChuyenKhoan;
    private BigDecimal daThuThe;

    public KpiDoanhThu(BigDecimal tongDoanhThu,
                       Long soHoaDon,
                       BigDecimal trungBinh,
                       BigDecimal daThuTienMat,
                       BigDecimal daThuChuyenKhoan,
                       BigDecimal daThuThe) {
        this.tongDoanhThu = tongDoanhThu;
        this.soHoaDon = soHoaDon;
        this.trungBinh = trungBinh;
        this.daThuTienMat = daThuTienMat;
        this.daThuChuyenKhoan = daThuChuyenKhoan;
        this.daThuThe = daThuThe;
    }

    public BigDecimal getTongDoanhThu() { return tongDoanhThu; }
    public Long getSoHoaDon() { return soHoaDon; }
    public BigDecimal getTrungBinh() { return trungBinh; }
    public BigDecimal getDaThuTienMat() { return daThuTienMat; }
    public BigDecimal getDaThuChuyenKhoan() { return daThuChuyenKhoan; }
    public BigDecimal getDaThuThe() { return daThuThe; }
}
