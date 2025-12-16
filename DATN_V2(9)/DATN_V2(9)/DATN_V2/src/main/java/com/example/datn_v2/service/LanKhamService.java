package com.example.datn_v2.service;

import com.example.datn_v2.dto.LanKhamRequest;
import com.example.datn_v2.entity.LanKham;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LanKhamService {
    Page<LanKham> list(Pageable pageable);
    Page<LanKham> listByKhachHang(Integer khId, Pageable pageable);
    LanKham get(Integer id);
    LanKham create(LanKhamRequest req);
    LanKham update(Integer id, LanKhamRequest req);
    void delete(Integer id);
}
