// src/main/java/com/example/datn_v2/service/DonThuocService.java
package com.example.datn_v2.service;

import com.example.datn_v2.entity.DonThuoc;

import java.util.List;
import java.util.Optional;

public interface DonThuocService {
    List<DonThuoc> findByKhachHang(Integer khachHangId);
    Optional<DonThuoc> findById(Integer id);
    DonThuoc save(DonThuoc donThuoc);
    void delete(Integer id);
}
