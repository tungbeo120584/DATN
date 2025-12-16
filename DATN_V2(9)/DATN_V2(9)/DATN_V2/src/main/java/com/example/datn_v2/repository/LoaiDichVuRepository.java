package com.example.datn_v2.repository;

import com.example.datn_v2.entity.LoaiDichVu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoaiDichVuRepository extends JpaRepository<LoaiDichVu, Integer> {

    List<LoaiDichVu> findByIsActiveTrueOrderByThuTuAscTenLoaiDichVuAsc();
}
