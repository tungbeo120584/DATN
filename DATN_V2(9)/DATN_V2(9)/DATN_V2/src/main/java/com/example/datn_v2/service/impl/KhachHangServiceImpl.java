package com.example.datn_v2.service.impl;

import com.example.datn_v2.dto.KhachHangRequest;
import com.example.datn_v2.entity.KhachHang;
import com.example.datn_v2.entity.NhanSu;
import com.example.datn_v2.repository.KhachHangRepository;
import com.example.datn_v2.repository.NhanSuRepository;
import com.example.datn_v2.service.KhachHangService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class KhachHangServiceImpl implements KhachHangService {

    private final KhachHangRepository khRepo;
    private final NhanSuRepository nsRepo;

    public KhachHangServiceImpl(KhachHangRepository khRepo, NhanSuRepository nsRepo) {
        this.khRepo = khRepo;
        this.nsRepo = nsRepo;
    }

    @Override
    public Page<KhachHang> search(String q, Pageable pageable) {
        return khRepo.search(q, pageable);
    }

    @Override
    public KhachHang create(KhachHangRequest req) {
        KhachHang kh = new KhachHang();
        apply(kh, req);
        try {
            return khRepo.save(kh);
        } catch (DataIntegrityViolationException ex) {
            // ví dụ trùng SoDienThoai UNIQUE
            throw ex;
        }
    }

    @Override
    public java.util.Optional<KhachHang> findById(Integer id) {
        return khRepo.findById(id);
    }

    @Override
    public KhachHang update(Integer id, KhachHangRequest req) {
        KhachHang kh = khRepo.findById(id).orElseThrow();
        apply(kh, req);
        return khRepo.save(kh);
    }

    @Override
    public void delete(Integer id) {
        // Kiểm tra tồn tại
        khRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng id = " + id));

        // Thứ tự xóa rất quan trọng để không vướng khóa ngoại:
        // 1) Xóa bảng trung gian ThanhToan_DieuTri (FK tới PhieuThu + ChiTietDieuTri)
        khRepo.deleteThanhToanDieuTriByKhachHang(id);

        // 2) Xóa chi tiết đơn thuốc thuộc các đơn thuốc của khách
        khRepo.deleteChiTietDonThuocByKhachHang(id);

        // 3) Xóa chi tiết điều trị của khách
        khRepo.deleteChiTietDieuTriByKhachHang(id);

        // 4) Xóa đơn thuốc
        khRepo.deleteDonThuocByKhachHang(id);

        // 5) Xóa phiếu thu
        khRepo.deletePhieuThuByKhachHang(id);

        // 6) Xóa lịch hẹn
        khRepo.deleteLichHenByKhachHang(id);

        // 7) Xóa các lần khám (nếu có dùng LanKham)
        khRepo.deleteLanKhamByKhachHang(id);

        // 8) Xóa hóa đơn (HoaDon) thuộc khách
        //    (ChiTietDieuTri đã xóa ở bước 3 nên không còn FK tới HoaDon)
        khRepo.deleteHoaDonByKhachHang(id);

        // 9) Cuối cùng xóa khách hàng
        khRepo.deleteById(id);
    }

    private void apply(KhachHang kh, KhachHangRequest req) {
        kh.setHoTen(req.getHoTen());
        kh.setSoDienThoai(req.getSoDienThoai());
        kh.setGioiTinh(req.getGioiTinh());
        kh.setNgaySinh(req.getNgaySinh());
        kh.setDiaChi(req.getDiaChi());
        kh.setNgheNghiep(req.getNgheNghiep());
        kh.setEmail(req.getEmail());
        kh.setCccd(req.getCccd());
        kh.setTienSuBenh(req.getTienSuBenh());
        kh.setGhiChu(req.getGhiChu());

        if (req.getIdNhanSuTao() != null) {
            NhanSu ns = nsRepo.findById(req.getIdNhanSuTao()).orElseThrow();
            kh.setNhanSuTao(ns);
        } else {
            kh.setNhanSuTao(null);
        }
    }
}
