package com.example.datn_v2.controller;

import com.example.datn_v2.entity.Thuoc;
import com.example.datn_v2.repository.ThuocRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/thuoc")
@RequiredArgsConstructor
public class ThuocApiController {

    private final ThuocRepository thuocRepository;

    @GetMapping
    public List<Thuoc> search(
            @RequestParam(required = false) Integer loaiId,
            @RequestParam(required = false) String q
    ) {
        String keyword = (q == null || q.isBlank()) ? null : q.trim();

        if (loaiId == null && keyword == null) {
            // không filter gì
            return thuocRepository.findAllByOrderByTenThuocAsc();
        } else if (loaiId != null && keyword == null) {
            // chỉ lọc loại
            return thuocRepository.findByLoaiThuoc_IdOrderByTenThuocAsc(loaiId);
        } else if (loaiId == null) {
            // chỉ lọc tên
            return thuocRepository.findByTenThuocContainingIgnoreCaseOrderByTenThuocAsc(keyword);
        } else {
            // lọc cả loại + tên
            return thuocRepository.findByLoaiThuoc_IdAndTenThuocContainingIgnoreCaseOrderByTenThuocAsc(loaiId, keyword);
        }
    }
}
