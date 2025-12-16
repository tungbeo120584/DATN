package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "VatTu")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class VatTu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_VatTu")
    private Integer id;

    @Column(name = "MaVatTu", nullable = false, unique = true)
    private String maVatTu;

    @Column(name = "TenVatTu", nullable = false)
    private String tenVatTu;

    @Column(name = "SoLuongTon", nullable = false)
    private Integer soLuongTon;

    @Column(name = "DonViTinh", nullable = false)
    private String donViTinh;

    @Column(name = "NhaCungCap")
    private String nhaCungCap;
}
