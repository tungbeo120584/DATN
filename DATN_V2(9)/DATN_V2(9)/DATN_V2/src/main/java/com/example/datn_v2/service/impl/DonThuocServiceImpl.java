// src/main/java/com/example/datn_v2/service/impl/DonThuocServiceImpl.java
package com.example.datn_v2.service.impl;

import com.example.datn_v2.entity.DonThuoc;
import com.example.datn_v2.repository.DonThuocRepository;
import com.example.datn_v2.service.DonThuocService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class DonThuocServiceImpl implements DonThuocService {

    private final DonThuocRepository donThuocRepo;

    @Override
    public List<DonThuoc> findByKhachHang(Integer khachHangId) {
        return donThuocRepo.findByKhachHang_IdOrderByNgayKeDonDesc(khachHangId);
    }

    @Override
    public Optional<DonThuoc> findById(Integer id) {
        return donThuocRepo.findById(id);
    }

    @Override
    public DonThuoc save(DonThuoc donThuoc) {
        return donThuocRepo.save(donThuoc);
    }

    @Override
    public void delete(Integer id) {
        donThuocRepo.deleteById(id);
    }
}
