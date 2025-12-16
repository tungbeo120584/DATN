package com.example.datn_v2.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "LoaiThuoc")
@Getter
@Setter
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class LoaiThuoc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_LoaiThuoc")
    private Integer id;

    @Column(name = "TenLoaiThuoc", nullable = false, unique = true, length = 255)
    private String tenLoaiThuoc;

    // trong entity LoaiThuoc
    @OneToMany(mappedBy = "loaiThuoc")
    @JsonIgnore
    private List<Thuoc> thuocList;
}
