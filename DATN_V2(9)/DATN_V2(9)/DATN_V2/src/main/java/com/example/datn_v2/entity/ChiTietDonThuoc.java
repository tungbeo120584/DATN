// src/main/java/com/example/datn_v2/entity/ChiTietDonThuoc.java
package com.example.datn_v2.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "ChiTietDonThuoc")
public class ChiTietDonThuoc {

    @EmbeddedId
    private ChiTietDonThuocId id = new ChiTietDonThuocId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("donThuocId")
    @JoinColumn(name = "ID_DonThuoc", nullable = false)
    private DonThuoc donThuoc;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("thuocId")
    @JoinColumn(name = "ID_Thuoc", nullable = false)
    private Thuoc thuoc;

    @Column(name = "SoLuong", nullable = false)
    private Integer soLuong;

    @Column(name = "LieuDung", nullable = false)
    private String lieuDung;
}
