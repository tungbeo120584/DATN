package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "LanKham")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class LanKham {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_LanKham")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_KhachHang", nullable = false)
    private KhachHang khachHang;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_BacSi", nullable = false)
    private NhanSu nhanSu; // người khám

    @Column(name = "NgayKham", nullable = false)
    private LocalDateTime ngayKham;

    @Column(name = "NoiDungKham", columnDefinition = "NVARCHAR(MAX)")
    private String noiDungKham;

    @Column(name = "ChanDoan", columnDefinition = "NVARCHAR(MAX)")
    private String chanDoan;

    @Column(name = "KeHoachDieuTri", columnDefinition = "NVARCHAR(MAX)")
    private String keHoachDieuTri;

    /** 🔗 Lần khám này xuất phát từ lịch hẹn nào (nếu có) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_LichHen")
    private LichHen lichHen;
}
