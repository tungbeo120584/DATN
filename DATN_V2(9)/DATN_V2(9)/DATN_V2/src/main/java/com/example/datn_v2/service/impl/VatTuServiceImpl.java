package com.example.datn_v2.service.impl;

import com.example.datn_v2.entity.VatTu;
import com.example.datn_v2.repository.VatTuRepository;
import com.example.datn_v2.service.VatTuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VatTuServiceImpl implements VatTuService {
    private final VatTuRepository repo;

    @Transactional(readOnly = true)
    public List<VatTu> findAll(String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return repo.findByTenVatTuContainingIgnoreCase(keyword.trim());
        }
        return repo.findAll();
    }

    public VatTu create(VatTu vt) {
        vt.setId(null);
        if (vt.getSoLuongTon() == null) vt.setSoLuongTon(0);
        return repo.save(vt);
    }

    public VatTu update(Integer id, VatTu vt) {
        VatTu old = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vật tư ID=" + id));
        old.setMaVatTu(vt.getMaVatTu());
        old.setTenVatTu(vt.getTenVatTu());
        old.setDonViTinh(vt.getDonViTinh());
        old.setNhaCungCap(vt.getNhaCungCap());
        // Không chỉnh SoLuongTon trực tiếp ở trang sửa — nhập/xuất dùng form riêng
        return repo.save(old);
    }

    public void delete(Integer id) {
        repo.deleteById(id);
    }

    public VatTu nhapKho(Integer idVatTu, int soLuongNhap, String ghiChuOptional) {
        if (soLuongNhap <= 0) throw new IllegalArgumentException("Số lượng nhập phải > 0");
        VatTu vt = repo.findById(idVatTu).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vật tư"));
        vt.setSoLuongTon(vt.getSoLuongTon() + soLuongNhap);
        return repo.save(vt);
    }

    public VatTu xuatKho(Integer idVatTu, int soLuongXuat, String lyDoOptional) {
        if (soLuongXuat <= 0) throw new IllegalArgumentException("Số lượng xuất phải > 0");
        VatTu vt = repo.findById(idVatTu).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vật tư"));
        if (vt.getSoLuongTon() < soLuongXuat) {
            throw new IllegalStateException("Tồn kho không đủ để xuất. Tồn hiện tại: " + vt.getSoLuongTon());
        }
        vt.setSoLuongTon(vt.getSoLuongTon() - soLuongXuat);
        return repo.save(vt);
    }
}
