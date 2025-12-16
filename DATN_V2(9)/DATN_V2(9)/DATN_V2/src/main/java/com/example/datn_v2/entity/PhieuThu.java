// src/main/java/com/example/datn_v2/entity/PhieuThu.java
package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "PhieuThu")
@Getter @Setter
public class PhieuThu {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PhieuThu")
    private Integer id;

    @Column(name = "MaPhieu", nullable = false, unique = true)
    private String maPhieu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_KhachHang", nullable = false)
    private KhachHang khachHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_NguoiTao", nullable = false)
    private NhanSu nguoiTao;

    @Column(name = "SoTien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien;

    @Column(name = "HinhThucThanhToan", nullable = false)
    private String hinhThucThanhToan; // 'Tiền mặt'|'Chuyển khoản'|'Thẻ'

    @Column(name = "NoiDung", columnDefinition = "NVARCHAR(MAX)")
    private String noiDung;

    @Column(name = "NgayLap", nullable = false)
    private LocalDateTime ngayLap;

    @Column(name = "TrangThai", nullable = false)
    private String trangThai; // 'Hoàn thành'|'Đã hủy'
}
