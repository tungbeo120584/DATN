package com.example.datn_v2.repository;

import com.example.datn_v2.entity.LoaiThuoc;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;
import java.util.List;

public interface LoaiThuocRepository extends JpaRepository<LoaiThuoc, Integer> {

    List<LoaiThuoc> findAllByOrderByTenLoaiThuocAsc();
    Page<LoaiThuoc> findByTenLoaiThuocContainingIgnoreCase(String tenLoaiThuoc, Pageable pageable);

}
