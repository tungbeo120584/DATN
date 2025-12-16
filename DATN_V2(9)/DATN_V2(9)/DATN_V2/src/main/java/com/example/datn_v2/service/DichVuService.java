package com.example.datn_v2.service;

import com.example.datn_v2.dto.DichVuRequest;
import com.example.datn_v2.entity.DichVu;
import com.example.datn_v2.entity.LichSuGiaDichVu;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DichVuService {

    Page<DichVu> search(String q, Integer loaiId, String trangThai, Pageable pageable);

    DichVu create(DichVuRequest req, Integer nguoiSuaId);

    DichVu update(Integer id, DichVuRequest req, Integer nguoiSuaId);

    DichVu findById(Integer id);

    void toggleStatus(Integer id);

    List<LichSuGiaDichVu> getPriceHistory(Integer dichVuId);
}
