package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "Thuoc")
@Getter
@Setter
public class Thuoc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Thuoc")
    private Integer id;

    @Column(name = "MaThuoc", nullable = false, unique = true, length = 50)
    private String maThuoc;

    @Column(name = "TenThuoc", nullable = false, length = 255)
    private String tenThuoc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_LoaiThuoc", nullable = false)
    private LoaiThuoc loaiThuoc;

    @Column(name = "SoLuongTon", nullable = false)
    private Integer soLuongTon;

    @Column(name = "DonViTinh", nullable = false, length = 50)
    private String donViTinh;

    @Column(name = "GiaBan", precision = 18, scale = 2)
    private BigDecimal giaBan;

    @Column(name = "GhiChu")
    private String ghiChu;
}
