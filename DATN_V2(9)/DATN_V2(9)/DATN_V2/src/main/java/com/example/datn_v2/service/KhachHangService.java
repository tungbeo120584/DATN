package com.example.datn_v2.service;

import com.example.datn_v2.dto.KhachHangRequest;
import com.example.datn_v2.entity.KhachHang;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;


public interface KhachHangService {
    Page<KhachHang> search(String q, Pageable pageable);
    KhachHang create(KhachHangRequest req);
    Optional<KhachHang> findById(Integer id);
    KhachHang update(Integer id, KhachHangRequest req);
    void delete(Integer id);
}
