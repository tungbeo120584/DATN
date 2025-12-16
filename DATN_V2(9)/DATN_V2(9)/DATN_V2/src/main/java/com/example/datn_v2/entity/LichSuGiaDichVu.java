package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "LichSuGiaDichVu")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LichSuGiaDichVu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_LichSuGia")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_DichVu", nullable = false)
    private DichVu dichVu;

    @Column(name = "DonGiaCu")
    private BigDecimal donGiaCu;

    @Column(name = "DonGiaMoi", nullable = false)
    private BigDecimal donGiaMoi;

    @Column(name = "NgayHieuLuc", nullable = false)
    private LocalDate ngayHieuLuc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_NguoiSua")
    private NhanSu nguoiSua;    // bạn đã có entity NhanSu rồi

    @Column(name = "GhiChu")
    private String ghiChu;

    @Column(name = "NgayTao", nullable = false)
    private LocalDateTime ngayTao;
}
