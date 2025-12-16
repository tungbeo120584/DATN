// src/main/java/com/example/datn_v2/repository/DonThuocRepository.java
package com.example.datn_v2.repository;

import com.example.datn_v2.entity.DonThuoc;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DonThuocRepository extends JpaRepository<DonThuoc, Integer> {

    // Danh sách đơn thuốc của 1 khách (tab Đơn thuốc)
    List<DonThuoc> findByKhachHang_IdOrderByNgayKeDonDesc(Integer khachHangId);

    // Đơn thuốc đã gắn với 1 hóa đơn (dùng cho popup hóa đơn)
    List<DonThuoc> findByHoaDon_Id(Integer hoaDonId);

    // Đơn thuốc của 1 khách mà CHƯA gắn hóa đơn (ID_HoaDon IS NULL)
    List<DonThuoc> findByKhachHang_IdAndHoaDonIsNull(Integer khachHangId);
}
