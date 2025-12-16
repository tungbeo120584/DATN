// src/main/java/com/example/datn_v2/entity/ChiTietDieuTri.java
package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "ChiTietDieuTri")
@Getter @Setter
public class ChiTietDieuTri {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_DieuTri")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_KhachHang", nullable = false)
    private KhachHang khachHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_DichVu", nullable = false)
    private DichVu dichVu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_BacSi", nullable = false)
    private NhanSu bacSi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_TroThu")
    private NhanSu troThu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_HoaDon") // nullable
    private HoaDon hoaDon;

    // ⭐ LIÊN KẾT NGƯỢC VỚI LỊCH HẸN
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_LichHen")   // cột đã add trong SQL
    private LichHen lichHen;

    @Column(name = "NgayDieuTri", nullable = false)
    private LocalDate ngayDieuTri;

    @Column(name = "RangSo")
    private String rangSo;

    @Column(name = "NoiDung", columnDefinition = "NVARCHAR(MAX)")
    private String noiDung;

    @Column(name = "SoLuong", nullable = false)
    private Integer soLuong;

    @Column(name = "DonGia", nullable = false, precision = 18, scale = 2)
    private BigDecimal donGia;

    @Column(name = "GiamGia", nullable = false, precision = 18, scale = 2)
    private BigDecimal giamGia;

    // 'Hoàn thành' | 'Đang thực hiện' | 'Kế hoạch'
    @Column(name = "TrangThai", nullable = false, length = 50)
    private String trangThai;

    @Column(name = "ThanhTien", insertable = false, updatable = false, precision = 18, scale = 2)
    private BigDecimal thanhTien;
}
