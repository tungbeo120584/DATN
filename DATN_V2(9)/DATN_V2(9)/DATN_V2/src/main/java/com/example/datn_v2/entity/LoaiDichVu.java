package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "LoaiDichVu")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoaiDichVu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_LoaiDichVu")
    private Integer id;

    @Column(name = "TenLoaiDichVu", nullable = false, unique = true)
    private String tenLoaiDichVu;

    @Column(name = "MoTa")
    private String moTa;

    @Column(name = "ThuTu")
    private Integer thuTu;

    @Column(name = "IsActive", nullable = false)
    private Boolean isActive = true;

    // Quan hệ 1-n với DichVu (không bắt buộc dùng ngay, nhưng để sẵn)
    @OneToMany(mappedBy = "loai", fetch = FetchType.LAZY)
    private List<DichVu> dichVus;
}
