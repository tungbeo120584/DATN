package com.example.datn_v2.service.impl;

import com.example.datn_v2.dto.LanKhamRequest;
import com.example.datn_v2.entity.KhachHang;
import com.example.datn_v2.entity.LanKham;
import com.example.datn_v2.entity.NhanSu;
import com.example.datn_v2.repository.KhachHangRepository;
import com.example.datn_v2.repository.LanKhamRepository;
import com.example.datn_v2.repository.NhanSuRepository;
import com.example.datn_v2.service.LanKhamService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LanKhamServiceImpl implements LanKhamService {

    private final LanKhamRepository repo;
    private final KhachHangRepository khRepo;
    private final NhanSuRepository nsRepo;

    @Override
    public Page<LanKham> list(Pageable pageable) {
        return repo.findAll(pageable);
    }

    @Override
    public Page<LanKham> listByKhachHang(Integer khId, Pageable pageable) {
        return repo.findByKhachHang_Id(khId, pageable);
    }

    @Override
    public LanKham get(Integer id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy lần khám"));
    }

    @Override @Transactional
    public LanKham create(LanKhamRequest req) {
        KhachHang kh = khRepo.findById(req.getIdKhachHang())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng"));
        NhanSu ns = nsRepo.findById(req.getIdNhanSu())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhân sự"));

        LanKham lk = new LanKham();
        lk.setKhachHang(kh);
        lk.setNhanSu(ns);
        lk.setNgayKham(req.getNgayKham());
        lk.setNoiDungKham(req.getNoiDungKham());
        lk.setChanDoan(req.getChanDoan());
        lk.setKeHoachDieuTri(req.getKeHoachDieuTri());
        return repo.save(lk);
    }

    @Override @Transactional
    public LanKham update(Integer id, LanKhamRequest req) {
        LanKham lk = get(id);
        KhachHang kh = khRepo.findById(req.getIdKhachHang())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng"));
        NhanSu ns = nsRepo.findById(req.getIdNhanSu())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhân sự"));

        lk.setKhachHang(kh);
        lk.setNhanSu(ns);
        lk.setNgayKham(req.getNgayKham());
        lk.setNoiDungKham(req.getNoiDungKham());
        lk.setChanDoan(req.getChanDoan());
        lk.setKeHoachDieuTri(req.getKeHoachDieuTri());
        return repo.save(lk);
    }

    @Override @Transactional
    public void delete(Integer id) {
        if (!repo.existsById(id)) throw new IllegalArgumentException("Không tìm thấy lần khám");
        repo.deleteById(id);
    }
}
