// src/main/java/com/example/datn_v2/service/impl/DieuTriServiceImpl.java
package com.example.datn_v2.service.impl;

import com.example.datn_v2.dto.DieuTriRequest;
import com.example.datn_v2.entity.ChiTietDieuTri;
import com.example.datn_v2.entity.DichVu;
import com.example.datn_v2.entity.KhachHang;
import com.example.datn_v2.entity.NhanSu;
import com.example.datn_v2.entity.LichHen;
import com.example.datn_v2.repository.*;
import com.example.datn_v2.service.DieuTriService;
import com.example.datn_v2.service.HoaDonService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DieuTriServiceImpl implements DieuTriService {

    private final ChiTietDieuTriRepository repo;
    private final KhachHangRepository khRepo;
    private final DichVuRepository dvRepo;
    private final NhanSuRepository nsRepo;
    private final HoaDonService hoaDonService;   // tự tạo hóa đơn nháp
    private final LichHenRepository lichHenRepo; // dùng để sync trạng thái lịch hẹn

    @Override
    public Page<ChiTietDieuTri> listByKhachHang(Integer khId, Pageable pageable) {
        return repo.findByKhachHang_Id(khId, pageable);
    }

    @Override
    public ChiTietDieuTri get(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy điều trị"));
    }

    /* ================== CREATE ================== */
    @Override
    @Transactional
    public ChiTietDieuTri create(DieuTriRequest r) {
        validate(r);
        ChiTietDieuTri e = toEntity(new ChiTietDieuTri(), r);
        e = repo.save(e);

        // Sau khi tạo điều trị, tự gắn hóa đơn nháp
        hoaDonService.ensureDraftFor(e);

        // Đồng bộ ngược trạng thái lịch hẹn (nếu có liên kết)
        syncLichHenFromDieuTri(e);

        return e;
    }

    /* ================== UPDATE ================== */
    @Override
    @Transactional
    public ChiTietDieuTri update(Integer id, DieuTriRequest r) {
        validate(r);
        ChiTietDieuTri e = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy điều trị"));

        toEntity(e, r);
        e = repo.save(e);

        // Mỗi lần sửa (đặc biệt là trạng thái) -> sync lại lịch hẹn
        syncLichHenFromDieuTri(e);

        return e;
    }

    /* ================== DELETE ================== */
    @Override
    @Transactional
    public void delete(Integer id) {
        repo.deleteById(id);
    }

    @Override
    public ChiTietDieuTriRepository.TongHop summaryByKhachHang(Integer khId) {
        return repo.tongHop(khId);
    }

    /* ================== Helpers ================== */

    private void validate(DieuTriRequest r) {
        if (r.getIdKhachHang() == null) throw new IllegalArgumentException("Thiếu khách hàng");
        if (r.getIdDichVu() == null)    throw new IllegalArgumentException("Thiếu dịch vụ");
        if (r.getIdBacSi() == null)     throw new IllegalArgumentException("Thiếu bác sĩ");
        if (r.getNgayDieuTri() == null) throw new IllegalArgumentException("Thiếu ngày điều trị");
        if (r.getSoLuong() != null && r.getSoLuong() <= 0)
            throw new IllegalArgumentException("Số lượng phải > 0");
    }

    private ChiTietDieuTri toEntity(ChiTietDieuTri e, DieuTriRequest r){
        KhachHang kh = khRepo.findById(r.getIdKhachHang())
                .orElseThrow(() -> new IllegalArgumentException("Khách hàng không tồn tại"));
        DichVu dv = dvRepo.findById(r.getIdDichVu())
                .orElseThrow(() -> new IllegalArgumentException("Dịch vụ không tồn tại"));
        NhanSu bs = nsRepo.findById(r.getIdBacSi())
                .orElseThrow(() -> new IllegalArgumentException("Bác sĩ không tồn tại"));
        NhanSu tt = (r.getIdTroThu() != null)
                ? nsRepo.findById(r.getIdTroThu())
                .orElseThrow(() -> new IllegalArgumentException("Trợ thủ không tồn tại"))
                : null;

        e.setKhachHang(kh);
        e.setDichVu(dv);
        e.setBacSi(bs);
        e.setTroThu(tt);
        e.setNgayDieuTri(r.getNgayDieuTri());
        e.setRangSo(r.getRangSo());
        e.setNoiDung(r.getNoiDung());
        e.setSoLuong(r.getSoLuong() != null ? r.getSoLuong() : 1);
        e.setDonGia(r.getDonGia() != null ? r.getDonGia() : dv.getDonGia());
        e.setGiamGia(r.getGiamGia() != null ? r.getGiamGia() : BigDecimal.ZERO);
        e.setTrangThai(r.getTrangThai() != null ? r.getTrangThai() : "Kế hoạch");
        return e;
    }

    /**
     * Đồng bộ trạng thái thủ thuật -> lịch hẹn (chiều ngược lại):
     * - Thủ thuật = "Đang thực hiện"  => Lịch hẹn = "Đang khám"
     * - Thủ thuật = "Hoàn thành"      => Lịch hẹn = "Hoàn thành"
     * - Các trạng thái khác không đổi lịch hẹn.
     */
    private void syncLichHenFromDieuTri(ChiTietDieuTri e) {
        LichHen lh = e.getLichHen();
        if (lh == null) return; // không gắn lịch hẹn -> bỏ qua

        String st = e.getTrangThai();
        LocalDateTime now = LocalDateTime.now();

        if ("Đang thực hiện".equals(st)) {
            lh.setTrangThai("Đang khám");
            if (lh.getThoiGianBatDauDieuTri() == null) {
                lh.setThoiGianBatDauDieuTri(now);
            }
        } else if ("Hoàn thành".equals(st)) {
            lh.setTrangThai("Hoàn thành");
            if (lh.getThoiGianHoanThanh() == null) {
                lh.setThoiGianHoanThanh(now);
            }
        }

        lichHenRepo.save(lh);
    }
}
