package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "DichVu")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DichVu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_DichVu")
    private Integer id;

    @Column(name = "TenDichVu", nullable = false, unique = true)
    private String tenDichVu;

    @Column(name = "DonGia", nullable = false)
    private BigDecimal donGia;

    // FK -> LoaiDichVu
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_LoaiDichVu")
    private LoaiDichVu loai;

    // Phút
    @Column(name = "ThoiLuongPhut")
    private Integer thoiLuongPhut;

    // 'Hoạt động' / 'Ngưng sử dụng'
    @Column(name = "TrangThai", nullable = false)
    private String trangThai;

    @Column(name = "MoTaNgan")
    private String moTaNgan;

    @Column(name = "MoTaChiTiet")
    private String moTaChiTiet;

    @Column(name = "HienThiNhanh", nullable = false)
    private Boolean hienThiNhanh = false;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;

    @Column(name = "NgayCapNhat")
    private LocalDateTime ngayCapNhat;

    // Lịch sử giá
    @OneToMany(mappedBy = "dichVu", fetch = FetchType.LAZY)
    private List<LichSuGiaDichVu> lichSuGiaList;
}
