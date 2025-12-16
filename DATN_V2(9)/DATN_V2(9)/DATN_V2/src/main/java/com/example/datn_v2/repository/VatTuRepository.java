package com.example.datn_v2.repository;

import com.example.datn_v2.entity.VatTu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VatTuRepository extends JpaRepository<VatTu, Integer> {
    Optional<VatTu> findByMaVatTu(String maVatTu);

    List<VatTu> findByTenVatTuContainingIgnoreCase(String keyword);
}
