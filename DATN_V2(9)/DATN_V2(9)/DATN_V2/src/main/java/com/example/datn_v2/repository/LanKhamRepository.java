package com.example.datn_v2.repository;

import com.example.datn_v2.entity.LanKham;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LanKhamRepository extends JpaRepository<LanKham, Integer> {

    @EntityGraph(attributePaths = {"khachHang","nhanSu"})
    Page<LanKham> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"khachHang","nhanSu"})
    Page<LanKham> findByKhachHang_Id(Integer khId, Pageable pageable);

    /* ==== dùng cho auto-gen từ Lịch hẹn ==== */

    boolean existsByLichHen_Id(Integer lichHenId);

    @EntityGraph(attributePaths = {"khachHang","nhanSu"})
    Optional<LanKham> findFirstByLichHen_Id(Integer lichHenId);
}
