package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "NhanSu")
@Getter @Setter
public class NhanSu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_NhanSu")
    private Integer id;

    @Column(name = "HoTen", nullable = false, length = 255)
    private String hoTen;

    @Column(name = "SoDienThoai", length = 15)
    private String soDienThoai;

    @Column(name = "Email", unique = true, length = 255)
    private String email;

    @Column(name = "MatKhau", nullable = false, length = 255)
    private String matKhau;

    @Column(name = "VaiTro", nullable = false, length = 50)
    private String vaiTro;  // Bác sĩ / Trợ thủ / Lễ tân / Quản lý

    @Column(name = "IsActive")
    private Boolean isActive = true;

    // ================================
    // 🔥 THÔNG TIN HÀNH CHÍNH
    // ================================
    @Column(name = "NgayVaoLam")
    private LocalDate ngayVaoLam;

    @Column(name = "LuongCoBan", precision = 18, scale = 2)
    private BigDecimal luongCoBan;

    @Column(name = "TyLeHoaHong", precision = 5, scale = 2)
    private BigDecimal tyLeHoaHong;

    // ================================
    // 🔥 THÔNG TIN CHUYÊN MÔN
    // ================================
    @Column(name = "ChuyenKhoa", length = 255)
    private String chuyenKhoa;

    @Column(name = "NamKinhNghiem")
    private Integer namKinhNghiem;

    @Column(name = "ChungChi", columnDefinition = "NVARCHAR(MAX)")
    private String chungChi;
}
