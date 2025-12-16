// src/main/java/com/example/datn_v2/entity/HoaDon.java
package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "HoaDon",
        indexes = {
                @Index(name = "uk_mahoadon", columnList = "MaHoaDon", unique = true)
        }
)
@Getter
@Setter
public class HoaDon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HoaDon")
    private Integer id;

    @Column(name = "MaHoaDon", nullable = false, unique = true, length = 30)
    private String maHoaDon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_KhachHang", nullable = false)
    private KhachHang khachHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_NguoiTao", nullable = false)
    private NhanSu nguoiTao;

    @Column(name = "NgayLap", nullable = false)
    private LocalDateTime ngayLap;

    @Column(name = "HinhThucThanhToan", nullable = false, length = 50)
    private String hinhThucThanhToan;

    @Column(name = "GhiChu", columnDefinition = "NVARCHAR(MAX)")
    private String ghiChu;

    @Column(name = "TrangThai", nullable = false, length = 50)
    private String trangThai;

    @Column(name = "SoTien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien = BigDecimal.ZERO;

    /** =========================
     *  DANH SÁCH THỦ THUẬT
     * ========================= */
    @OneToMany(mappedBy = "hoaDon", fetch = FetchType.LAZY)
    private List<ChiTietDieuTri> items = new ArrayList<>();

    /** =========================
     *  DANH SÁCH ĐƠN THUỐC
     * ========================= */
    @OneToMany(mappedBy = "hoaDon", fetch = FetchType.LAZY)
    private List<DonThuoc> donThuocs = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (ngayLap == null) ngayLap = LocalDateTime.now();
        if (trangThai == null) trangThai = "Đang xử lý";
    }
}
