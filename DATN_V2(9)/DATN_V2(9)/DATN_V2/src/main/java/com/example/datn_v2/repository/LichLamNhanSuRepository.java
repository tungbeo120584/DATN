package com.example.datn_v2.repository;

import com.example.datn_v2.entity.LichLamNhanSu;
import com.example.datn_v2.entity.NhanSu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

public interface LichLamNhanSuRepository extends JpaRepository<LichLamNhanSu, Integer> {

    List<LichLamNhanSu> findByNhanSuIn(List<NhanSu> list);

    List<LichLamNhanSu> findByNhanSuAndNgay(NhanSu nhanSu, LocalDate ngay);

    // ⛔ Đây là delete query -> cần @Modifying + @Transactional
    @Modifying
    @Transactional
    void deleteByNhanSuAndNgay(NhanSu nhanSu, LocalDate ngay);

    // ⛔ Delete query thứ 2 dùng cho mở lịch
    @Modifying
    @Transactional
    void deleteByNhanSuAndNgayAndLoaiCa(NhanSu nhanSu, LocalDate ngay, String loaiCa);
}
