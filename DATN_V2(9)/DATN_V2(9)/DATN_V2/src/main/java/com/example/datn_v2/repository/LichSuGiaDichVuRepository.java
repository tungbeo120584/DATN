package com.example.datn_v2.repository;

import com.example.datn_v2.entity.LichSuGiaDichVu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LichSuGiaDichVuRepository extends JpaRepository<LichSuGiaDichVu, Integer> {

    List<LichSuGiaDichVu> findByDichVuIdOrderByNgayHieuLucDesc(Integer dichVuId);
}
