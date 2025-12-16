package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "LoaiVatTu")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LoaiVatTu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_LoaiVatTu")
    private Integer id;

    @Column(name = "TenLoaiVatTu", nullable = false, unique = true)
    private String tenLoaiVatTu;
}
