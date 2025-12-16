package com.example.datn_v2.dto;

import java.math.BigDecimal;

public class BaoCaoDoanhThuRow {
    private String tenNhom;
    private Long soHoaDon;
    private BigDecimal tongTien;
    private BigDecimal trungBinh;

    public BaoCaoDoanhThuRow(String tenNhom, Long soHoaDon, BigDecimal tongTien, BigDecimal trungBinh) {
        this.tenNhom = tenNhom;
        this.soHoaDon = soHoaDon;
        this.tongTien = tongTien != null ? tongTien : BigDecimal.ZERO;
        this.trungBinh = trungBinh != null ? trungBinh : BigDecimal.ZERO;
    }

    // “đỡ” mọi literal 0, 0.0, v.v.
    public BaoCaoDoanhThuRow(String tenNhom, Long soHoaDon, Number tongTien, Number trungBinh) {
        this.tenNhom = tenNhom;
        this.soHoaDon = soHoaDon;
        this.tongTien = toBD(tongTien);
        this.trungBinh = toBD(trungBinh);
    }

    private BigDecimal toBD(Number n) {
        if (n == null) return BigDecimal.ZERO;
        if (n instanceof BigDecimal bd) return bd;
        return BigDecimal.valueOf(n.doubleValue());
    }

    public String getTenNhom() { return tenNhom; }
    public Long getSoHoaDon() { return soHoaDon; }
    public BigDecimal getTongTien() { return tongTien; }
    public BigDecimal getTrungBinh() { return trungBinh; }
}
