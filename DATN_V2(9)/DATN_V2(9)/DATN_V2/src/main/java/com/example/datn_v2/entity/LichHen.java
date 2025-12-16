package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "LichHen")
@Getter
@Setter
public class LichHen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_LichHen")
    private Integer id;

    // ===========================
    // QUAN HỆ KHÁCH HÀNG
    // ===========================
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_KhachHang", nullable = false)
    private KhachHang khachHang;

    // ===========================
    // QUAN HỆ BÁC SĨ (có thể null)
    // ===========================
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_BacSi")
    private NhanSu bacSi;

    // ===========================
    // QUAN HỆ NHÂN VIÊN ĐẶT LỊCH (có thể null)
    // ===========================
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_NhanVienDatLich")
    private NhanSu nhanVienDatLich;

    // ===========================
    // DỊCH VỤ (FK, có thể null)
    // ===========================
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_DichVu")
    private DichVu dichVu;

    // ===========================
    // THỜI GIAN LỊCH HẸN
    // ===========================
    @Column(name = "ThoiGianBatDau", nullable = false)
    private LocalDateTime thoiGianBatDau;

    @Column(name = "ThoiGianKetThuc", nullable = false)
    private LocalDateTime thoiGianKetThuc;

    // Nội dung đặt lịch (ghi chú từ bệnh nhân)
    @Column(name = "NoiDung", columnDefinition = "NVARCHAR(MAX)")
    private String noiDung;

    // ===========================
    // TRẠNG THÁI
    // ===========================
    @Column(name = "TrangThai", nullable = false)
    private String trangThai;

    // ===========================
    // MỐC THỜI GIAN TỰ GHI NHẬN
    // ===========================
    /** Thời gian khách check-in (ĐÃ ĐẾN) */
    @Column(name = "ThoiGianDen")
    private LocalDateTime thoiGianDen;

    /** Thời gian bắt đầu điều trị (ĐANG KHÁM) */
    @Column(name = "ThoiGianBatDauDieuTri")
    private LocalDateTime thoiGianBatDauDieuTri;

    /** Thời gian hoàn thành điều trị (HOÀN THÀNH) */
    @Column(name = "ThoiGianHoanThanh")
    private LocalDateTime thoiGianHoanThanh;

    // ===========================
    // GHI CHÚ – HỦY LỊCH – LOG
    // ===========================
    @Column(name = "GhiChu", columnDefinition = "NVARCHAR(MAX)")
    private String ghiChu;

    @Column(name = "LyDoHuy", columnDefinition = "NVARCHAR(MAX)")
    private String lyDoHuy;

    @Column(name = "NgayTao", nullable = false)
    private LocalDateTime ngayTao;
}
