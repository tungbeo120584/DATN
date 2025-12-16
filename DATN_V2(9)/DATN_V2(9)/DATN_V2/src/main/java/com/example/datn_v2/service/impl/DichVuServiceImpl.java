package com.example.datn_v2.service.impl;

import com.example.datn_v2.dto.DichVuRequest;
import com.example.datn_v2.entity.DichVu;
import com.example.datn_v2.entity.LichSuGiaDichVu;
import com.example.datn_v2.entity.LoaiDichVu;
import com.example.datn_v2.entity.NhanSu;
import com.example.datn_v2.repository.DichVuRepository;
import com.example.datn_v2.repository.LichSuGiaDichVuRepository;
import com.example.datn_v2.repository.LoaiDichVuRepository;
import com.example.datn_v2.repository.NhanSuRepository;
import com.example.datn_v2.service.DichVuService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class DichVuServiceImpl implements DichVuService {

    private final DichVuRepository dichVuRepo;
    private final LoaiDichVuRepository loaiDichVuRepo;
    private final LichSuGiaDichVuRepository lichSuGiaRepo;
    private final NhanSuRepository nhanSuRepo;

    @Override
    @Transactional(readOnly = true)
    public Page<DichVu> search(String q, Integer loaiId, String trangThai, Pageable pageable) {
        return dichVuRepo.search(q, loaiId, trangThai, pageable);
    }

    @Override
    public DichVu create(DichVuRequest req, Integer nguoiSuaId) {
        LoaiDichVu loai = null;
        if (req.getLoaiId() != null) {
            loai = loaiDichVuRepo.findById(req.getLoaiId())
                    .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy loại dịch vụ"));
        }

        LocalDateTime now = LocalDateTime.now();
        String trangThai = (req.getTrangThai() == null || req.getTrangThai().isBlank())
                ? "Hoạt động"
                : req.getTrangThai();

        Boolean hienThiNhanh = (req.getHienThiNhanh() != null) ? req.getHienThiNhanh() : Boolean.FALSE;

        DichVu dv = new DichVu();
        dv.setTenDichVu(req.getTenDichVu().trim());
        dv.setDonGia(req.getDonGia() != null ? req.getDonGia() : BigDecimal.ZERO);
        dv.setLoai(loai);
        dv.setThoiLuongPhut(req.getThoiLuongPhut());
        dv.setTrangThai(trangThai);
        dv.setMoTaNgan(req.getMoTaNgan());
        dv.setMoTaChiTiet(req.getMoTaChiTiet());
        dv.setHienThiNhanh(hienThiNhanh);
        dv.setNgayTao(now);
        dv.setNgayCapNhat(now);

        dv = dichVuRepo.save(dv);

        // Ghi lịch sử giá lần đầu
        if (dv.getDonGia() != null) {
            LichSuGiaDichVu ls = new LichSuGiaDichVu();
            ls.setDichVu(dv);
            ls.setDonGiaCu(null);
            ls.setDonGiaMoi(dv.getDonGia());
            ls.setNgayHieuLuc(LocalDate.now());

            if (nguoiSuaId != null) {
                Optional<NhanSu> nsOpt = nhanSuRepo.findById(nguoiSuaId);
                nsOpt.ifPresent(ls::setNguoiSua);
            }

            ls.setGhiChu("Giá khởi tạo");
            ls.setNgayTao(now);
            lichSuGiaRepo.save(ls);
        }

        return dv;
    }

    @Override
    public DichVu update(Integer id, DichVuRequest req, Integer nguoiSuaId) {
        DichVu dv = dichVuRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy dịch vụ"));

        LoaiDichVu loai = null;
        if (req.getLoaiId() != null) {
            loai = loaiDichVuRepo.findById(req.getLoaiId())
                    .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy loại dịch vụ"));
        }

        LocalDateTime now = LocalDateTime.now();
        String trangThaiReq = (req.getTrangThai() == null || req.getTrangThai().isBlank())
                ? dv.getTrangThai()
                : req.getTrangThai();

        Boolean hienThiNhanhReq = (req.getHienThiNhanh() != null)
                ? req.getHienThiNhanh()
                : dv.getHienThiNhanh();

        BigDecimal oldPrice = dv.getDonGia();
        BigDecimal newPrice = (req.getDonGia() != null) ? req.getDonGia() : BigDecimal.ZERO;

        dv.setTenDichVu(req.getTenDichVu().trim());
        dv.setDonGia(newPrice);
        dv.setLoai(loai);
        dv.setThoiLuongPhut(req.getThoiLuongPhut());
        dv.setTrangThai(trangThaiReq != null ? trangThaiReq : "Hoạt động");
        dv.setMoTaNgan(req.getMoTaNgan());
        dv.setMoTaChiTiet(req.getMoTaChiTiet());
        dv.setHienThiNhanh(hienThiNhanhReq != null ? hienThiNhanhReq : Boolean.FALSE);
        dv.setNgayCapNhat(now);

        dv = dichVuRepo.save(dv);

        // Nếu giá thay đổi thì ghi lịch sử
        if (oldPrice == null || oldPrice.compareTo(newPrice) != 0) {
            LichSuGiaDichVu ls = new LichSuGiaDichVu();
            ls.setDichVu(dv);
            ls.setDonGiaCu(oldPrice);
            ls.setDonGiaMoi(newPrice);
            ls.setNgayHieuLuc(LocalDate.now());

            if (nguoiSuaId != null) {
                Optional<NhanSu> nsOpt = nhanSuRepo.findById(nguoiSuaId);
                nsOpt.ifPresent(ls::setNguoiSua);
            }

            ls.setGhiChu("Cập nhật đơn giá");
            ls.setNgayTao(now);
            lichSuGiaRepo.save(ls);
        }

        return dv;
    }

    @Override
    @Transactional(readOnly = true)
    public DichVu findById(Integer id) {
        return dichVuRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy dịch vụ"));
    }

    @Override
    public void toggleStatus(Integer id) {
        DichVu dv = dichVuRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy dịch vụ"));

        String current = dv.getTrangThai();
        if ("Hoạt động".equalsIgnoreCase(current)) {
            dv.setTrangThai("Ngưng sử dụng");
        } else {
            dv.setTrangThai("Hoạt động");
        }
        dv.setNgayCapNhat(LocalDateTime.now());
        dichVuRepo.save(dv);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LichSuGiaDichVu> getPriceHistory(Integer dichVuId) {
        return lichSuGiaRepo.findByDichVuIdOrderByNgayHieuLucDesc(dichVuId);
    }
}
