// src/main/java/com/example/datn_v2/service/DieuTriService.java
package com.example.datn_v2.service;

import com.example.datn_v2.dto.DieuTriRequest;
import com.example.datn_v2.entity.ChiTietDieuTri;
import com.example.datn_v2.repository.ChiTietDieuTriRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DieuTriService {
    Page<ChiTietDieuTri> listByKhachHang(Integer khId, Pageable pageable);
    ChiTietDieuTri get(Integer id);

    /** Sau khi tạo sẽ tự gắn hóa đơn nháp */
    ChiTietDieuTri create(DieuTriRequest req);

    ChiTietDieuTri update(Integer id, DieuTriRequest req);
    void delete(Integer id);

    ChiTietDieuTriRepository.TongHop summaryByKhachHang(Integer khId);
}
