package com.example.datn_v2.service.impl;

import com.example.datn_v2.dto.NhanSuDto;
import com.example.datn_v2.dto.NhanSuRequest;
import com.example.datn_v2.entity.NhanSu;
import com.example.datn_v2.repository.NhanSuRepository;
import com.example.datn_v2.service.NhanSuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class NhanSuServiceImpl implements NhanSuService {

    private final NhanSuRepository nhanSuRepo;

    @Override
    public List<NhanSuDto> danhSachNhanSu() {
        return nhanSuRepo.findByIsActiveTrueOrderByHoTenAsc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<NhanSuDto> timKiemNhanSu(String tuKhoa) {
        if (!StringUtils.hasText(tuKhoa)) {
            return danhSachNhanSu();
        }
        String q = tuKhoa.trim();
        return nhanSuRepo
                .findByHoTenContainingIgnoreCaseOrSoDienThoaiContainingIgnoreCase(q, q)
                .stream()
                .filter(ns -> ns.getIsActive() == null || ns.getIsActive())
                .sorted((a, b) -> a.getHoTen().compareToIgnoreCase(b.getHoTen()))
                .map(this::toDto)
                .toList();
    }

    @Override
    public NhanSuDto chiTiet(Integer id) {
        return nhanSuRepo.findById(id)
                .map(this::toDto)
                .orElse(null);
    }

    @Override
    public NhanSuDto luuNhanSu(NhanSuRequest req) {
        NhanSu entity;
        if (req.getId() == null) {
            entity = new NhanSu();
            entity.setMatKhau("123"); // demo, sau này tích hợp login thì xử lý lại
            entity.setIsActive(true);
        } else {
            entity = nhanSuRepo.findById(req.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhân sự"));
        }

        entity.setHoTen(req.getName());
        entity.setSoDienThoai(req.getPhone());
        entity.setEmail(req.getEmail());
        entity.setVaiTro(req.getRole());
        entity.setNgayVaoLam(req.getStartDate());
        entity.setLuongCoBan(req.getBaseSalary());
        entity.setTyLeHoaHong(req.getCommission());
        entity.setChuyenKhoa(req.getSpecialty());
        entity.setNamKinhNghiem(req.getExperienceYears());

        if (req.getCertificates() != null && !req.getCertificates().isEmpty()) {
            entity.setChungChi(String.join("\n", req.getCertificates()));
        } else {
            entity.setChungChi(null);
        }

        // status -> isActive
        if ("Tạm nghỉ".equalsIgnoreCase(req.getStatus())) {
            entity.setIsActive(false);
        } else {
            entity.setIsActive(true);
        }

        NhanSu saved = nhanSuRepo.save(entity);
        return toDto(saved);
    }

    @Override
    public void xoaNhanSu(Integer id) {
        nhanSuRepo.deleteById(id);
    }

    // ================== Helper map Entity <-> DTO ==================

    private NhanSuDto toDto(NhanSu ns) {
        NhanSuDto dto = new NhanSuDto();
        dto.setId(ns.getId());
        dto.setName(ns.getHoTen());
        dto.setPhone(ns.getSoDienThoai());
        dto.setEmail(ns.getEmail());
        dto.setRole(ns.getVaiTro());

        boolean active = ns.getIsActive() == null || ns.getIsActive();
        dto.setStatus(active ? "Đang làm" : "Tạm nghỉ");

        dto.setStartDate(ns.getNgayVaoLam());
        dto.setBaseSalary(ns.getLuongCoBan());
        dto.setCommission(ns.getTyLeHoaHong());
        dto.setSpecialty(ns.getChuyenKhoa());
        dto.setExperienceYears(ns.getNamKinhNghiem());

        if (StringUtils.hasText(ns.getChungChi())) {
            List<String> list = Arrays.stream(ns.getChungChi().split("\n"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();
            dto.setCertificates(list);
        } else {
            dto.setCertificates(Collections.emptyList());
        }

        return dto;
    }
}
