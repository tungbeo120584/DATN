package com.example.datn_v2.service.impl;

import com.example.datn_v2.dto.ThuocRequest;
import com.example.datn_v2.entity.LoaiThuoc;
import com.example.datn_v2.entity.Thuoc;
import com.example.datn_v2.repository.LoaiThuocRepository;
import com.example.datn_v2.repository.ThuocRepository;
import com.example.datn_v2.service.ThuocService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class ThuocServiceImpl implements ThuocService {

    private final ThuocRepository thuocRepo;
    private final LoaiThuocRepository loaiThuocRepo;

    @Override
    @Transactional(readOnly = true)
    public Page<Thuoc> search(String q, Pageable pageable) {
        if (q == null || q.trim().isEmpty()) {
            return thuocRepo.findAll(pageable);
        }
        String keyword = q.trim();
        return thuocRepo.findByTenThuocContainingIgnoreCaseOrMaThuocContainingIgnoreCase(
                keyword, keyword, pageable
        );
    }

    @Override
    public Thuoc create(ThuocRequest req) {
        // Check mã thuốc trùng
        thuocRepo.findByMaThuoc(req.getMaThuoc().trim())
                .ifPresent(t -> {
                    throw new DataIntegrityViolationException("Mã thuốc đã tồn tại");
                });

        Thuoc entity = new Thuoc();
        applyRequestToEntity(req, entity);
        return thuocRepo.save(entity);
    }

    @Override
    public Thuoc update(Integer id, ThuocRequest req) {
        Thuoc entity = thuocRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy thuốc"));

        // Nếu đổi mã thuốc thì check trùng
        if (!entity.getMaThuoc().equals(req.getMaThuoc().trim())) {
            thuocRepo.findByMaThuoc(req.getMaThuoc().trim())
                    .ifPresent(t -> {
                        throw new DataIntegrityViolationException("Mã thuốc đã tồn tại");
                    });
        }

        applyRequestToEntity(req, entity);
        return thuocRepo.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Thuoc> findById(Integer id) {
        return thuocRepo.findById(id);
    }

    @Override
    public void delete(Integer id) {
        if (!thuocRepo.existsById(id)) {
            throw new EntityNotFoundException("Không tìm thấy thuốc để xóa");
        }
        thuocRepo.deleteById(id);
    }

    private void applyRequestToEntity(ThuocRequest req, Thuoc entity) {
        entity.setMaThuoc(req.getMaThuoc().trim());
        entity.setTenThuoc(req.getTenThuoc().trim());
        entity.setSoLuongTon(req.getSoLuongTon());
        entity.setDonViTinh(req.getDonViTinh().trim());
        entity.setGiaBan(req.getGiaBan());
        entity.setGhiChu(req.getGhiChu());

        LoaiThuoc loaiThuoc = loaiThuocRepo.findById(req.getIdLoaiThuoc())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy loại thuốc"));
        entity.setLoaiThuoc(loaiThuoc);
    }
}
