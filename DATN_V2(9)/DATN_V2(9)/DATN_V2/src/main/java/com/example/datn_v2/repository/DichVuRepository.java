package com.example.datn_v2.repository;

import com.example.datn_v2.entity.DichVu;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DichVuRepository extends JpaRepository<DichVu, Integer> {

    @Query("""
        SELECT d FROM DichVu d
        WHERE (:q IS NULL OR :q = '' OR LOWER(d.tenDichVu) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:loaiId IS NULL OR d.loai.id = :loaiId)
          AND (:trangThai IS NULL OR :trangThai = '' OR d.trangThai = :trangThai)
        """)
    Page<DichVu> search(
            @Param("q") String q,
            @Param("loaiId") Integer loaiId,
            @Param("trangThai") String trangThai,
            Pageable pageable
    );
}
