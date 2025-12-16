package com.example.datn_v2.repository;

import com.example.datn_v2.entity.Thuoc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ThuocRepository extends JpaRepository<Thuoc, Integer> {

    Page<Thuoc> findByTenThuocContainingIgnoreCaseOrMaThuocContainingIgnoreCase(
            String ten, String ma, Pageable pageable
    );

    List<Thuoc> findAllByOrderByTenThuocAsc();

    List<Thuoc> findByLoaiThuoc_IdOrderByTenThuocAsc(Integer loaiId);

    List<Thuoc> findByTenThuocContainingIgnoreCaseOrderByTenThuocAsc(String q);

    List<Thuoc> findByLoaiThuoc_IdAndTenThuocContainingIgnoreCaseOrderByTenThuocAsc(
            Integer loaiId, String q
    );

    Optional<Thuoc> findByMaThuoc(String maThuoc);
}
