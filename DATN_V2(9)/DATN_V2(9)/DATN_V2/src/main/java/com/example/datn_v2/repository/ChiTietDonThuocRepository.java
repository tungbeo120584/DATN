// src/main/java/com/example/datn_v2/repository/ChiTietDonThuocRepository.java
package com.example.datn_v2.repository;

import com.example.datn_v2.entity.ChiTietDonThuoc;
import com.example.datn_v2.entity.ChiTietDonThuocId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ChiTietDonThuocRepository extends JpaRepository<ChiTietDonThuoc, ChiTietDonThuocId> {

    List<ChiTietDonThuoc> findByDonThuoc_Id(Integer donThuocId);

    @Query("""
        SELECT SUM(ct.soLuong * t.giaBan)
        FROM ChiTietDonThuoc ct
        JOIN ct.thuoc t
        WHERE ct.donThuoc.id = :donThuocId
    """)
    BigDecimal tinhTongTienDon(@Param("donThuocId") Integer donThuocId);
}
