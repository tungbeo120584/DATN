    package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "LichLamNhanSu", schema = "dbo")
@Getter
@Setter
public class LichLamNhanSu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_LichLam")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_NhanSu", nullable = false)
    private NhanSu nhanSu;

    @Column(name = "Ngay", nullable = false)
    private LocalDate ngay;

    @Column(name = "GioBatDau", nullable = false)
    private LocalTime gioBatDau;

    @Column(name = "GioKetThuc", nullable = false)
    private LocalTime gioKetThuc;

    @Column(name = "LoaiCa", nullable = false, length = 20)
    private String loaiCa; // LamViec | Nghi | LamThem

    @Column(name = "GhiChu", columnDefinition = "NVARCHAR(MAX)")
    private String ghiChu;
}
