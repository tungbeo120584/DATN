// src/main/java/com/example/datn_v2/entity/DonThuoc.java
package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "DonThuoc")
public class DonThuoc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_DonThuoc")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_KhachHang", nullable = false)
    private KhachHang khachHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_BacSi", nullable = false)
    private NhanSu bacSi;

    // Gắn đơn thuốc với Hóa đơn (có thể null)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_HoaDon")
    private HoaDon hoaDon;

    @Column(name = "TenDonThuoc")
    private String tenDonThuoc;

    @Column(name = "NgayKeDon", nullable = false)
    private LocalDate ngayKeDon;

    @Column(name = "GhiChu")
    private String ghiChu;

    @Column(name = "NgayTao", nullable = false)
    private LocalDateTime ngayTao;

    @OneToMany(mappedBy = "donThuoc",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<ChiTietDonThuoc> chiTietList = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (ngayTao == null) {
            ngayTao = LocalDateTime.now();
        }
    }
}
