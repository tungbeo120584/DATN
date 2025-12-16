// src/main/java/com/example/datn_v2/service/impl/HoaDonServiceImpl.java
package com.example.datn_v2.service.impl;

import com.example.datn_v2.dto.*;
import com.example.datn_v2.entity.ChiTietDieuTri;
import com.example.datn_v2.entity.ChiTietDonThuoc;
import com.example.datn_v2.entity.DonThuoc;
import com.example.datn_v2.entity.HoaDon;
import com.example.datn_v2.entity.KhachHang;
import com.example.datn_v2.entity.NhanSu;
import com.example.datn_v2.repository.*;
import com.example.datn_v2.service.HoaDonService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class HoaDonServiceImpl implements HoaDonService {

    private final HoaDonRepository hoaDonRepo;
    private final ChiTietDieuTriRepository dtRepo;
    private final KhachHangRepository khRepo;
    private final NhanSuRepository nsRepo;

    // Thuốc
    private final DonThuocRepository donThuocRepo;
    private final ChiTietDonThuocRepository chiTietDonThuocRepo;

    private static final String[] HINH_THUC = {"Tiền mặt", "Chuyển khoản", "Thẻ"};
    private static final SecureRandom RAND = new SecureRandom();
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("ddMMyyyy");

    @Override
    public String[] hinhThucCoDinh() {
        return HINH_THUC;
    }

    /* ================= TẠO HĐ thủ công từ UI “Thanh toán” ================= */
    @Override
    public HoaDon create(InvoiceCreateRequest req) {
        KhachHang kh = khRepo.findById(req.getIdKhachHang())
                .orElseThrow(() -> new IllegalArgumentException("Khách hàng không tồn tại"));
        NhanSu ns = nsRepo.findById(req.getIdNguoiTao())
                .orElseThrow(() -> new IllegalArgumentException("Người tạo không tồn tại"));

        if (!isValidHinhThuc(req.getHinhThucThanhToan())) {
            throw new IllegalArgumentException("Hình thức thanh toán không hợp lệ");
        }

        long bad = dtRepo.countAlreadyBilledSafe(req.getChiTietDieuTriIds());
        if (bad > 0) {
            throw new IllegalStateException("Có mục điều trị đã gắn hóa đơn");
        }

        List<ChiTietDieuTri> items = dtRepo.findAllById(req.getChiTietDieuTriIds());
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Danh sách điều trị rỗng");
        }

        Integer firstKh = items.get(0).getKhachHang().getId();
        boolean allSame = items.stream()
                .allMatch(x -> Objects.equals(x.getKhachHang().getId(), firstKh));
        if (!allSame || !Objects.equals(firstKh, kh.getId())) {
            throw new IllegalArgumentException("Các mục điều trị phải thuộc cùng một khách hàng");
        }

        // 1) Tổng tiền dịch vụ
        BigDecimal tongDichVu = items.stream()
                .map(x -> x.getThanhTien() != null ? x.getThanhTien() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 2) GOM TẤT CẢ ĐƠN THUỐC CHƯA GẮN HÓA ĐƠN CỦA KHÁCH NÀY
        var donThuocChuaGom = donThuocRepo.findByKhachHang_IdAndHoaDonIsNull(kh.getId());

        BigDecimal tongThuoc = BigDecimal.ZERO;
        for (DonThuoc don : donThuocChuaGom) {
            var ctList = chiTietDonThuocRepo.findByDonThuoc_Id(don.getId());
            for (ChiTietDonThuoc ct : ctList) {
                var thuoc = ct.getThuoc();
                BigDecimal donGia = (thuoc != null && thuoc.getGiaBan() != null)
                        ? thuoc.getGiaBan()
                        : BigDecimal.ZERO;
                BigDecimal soLuong = ct.getSoLuong() != null
                        ? new BigDecimal(ct.getSoLuong())
                        : BigDecimal.ZERO;

                tongThuoc = tongThuoc.add(donGia.multiply(soLuong));
            }
        }

        BigDecimal tongCong = tongDichVu.add(tongThuoc);

        // 3) Tạo hóa đơn
        HoaDon hd = new HoaDon();
        hd.setKhachHang(kh);
        hd.setNguoiTao(ns);
        hd.setNgayLap(LocalDateTime.now());
        hd.setHinhThucThanhToan(req.getHinhThucThanhToan());
        hd.setGhiChu(req.getGhiChu());
        hd.setTrangThai(STATUS_MOI_TAO);
        hd.setSoTien(tongCong);           // GỒM CẢ DV + THUỐC
        hd.setMaHoaDon(genMaHoaDon());
        hoaDonRepo.saveAndFlush(hd);

        // 4) Gắn các dòng điều trị vào hóa đơn
        for (ChiTietDieuTri it : items) {
            it.setHoaDon(hd);
        }
        dtRepo.saveAll(items);

        // 5) GẮN CÁC ĐƠN THUỐC VÀO HÓA ĐƠN
        for (DonThuoc don : donThuocChuaGom) {
            don.setHoaDon(hd);
        }
        donThuocRepo.saveAll(donThuocChuaGom);

        return hd;
    }

    /* ================= Tự tạo/tái sử dụng HĐ nháp sau khi lưu điều trị ================= */
    @Override
    public void ensureDraftFor(ChiTietDieuTri dt) {
        if (dt == null || dt.getId() == null) return;
        if (dt.getHoaDon() != null) return; // đã gắn hóa đơn thì bỏ qua

        HoaDon draft = findDraftOf(dt.getKhachHang().getId())
                .orElseGet(() -> {
                    NhanSu nguoiTao = Optional.ofNullable(dt.getBacSi())
                            .orElseGet(() -> nsRepo.findAll().stream()
                                    .findFirst()
                                    .orElseThrow(() -> new IllegalStateException("Thiếu dữ liệu nhân sự")));
                    HoaDon hd = new HoaDon();
                    hd.setKhachHang(dt.getKhachHang());
                    hd.setNguoiTao(nguoiTao);
                    hd.setNgayLap(LocalDateTime.now());
                    hd.setHinhThucThanhToan("Tiền mặt");
                    hd.setTrangThai(STATUS_MOI_TAO);
                    hd.setSoTien(BigDecimal.ZERO);
                    hd.setMaHoaDon(genMaHoaDon());
                    return hoaDonRepo.saveAndFlush(hd);
                });

        dt.setHoaDon(draft);
        dtRepo.save(dt);
    }

    /* ================= Đánh dấu thanh toán ================= */
    @Override
    public HoaDon markPaid(Integer hoaDonId, String hinhThucThanhToan, String ghiChu) {
        HoaDon hd = hoaDonRepo.findById(hoaDonId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn"));
        if (STATUS_DA_HUY.equals(hd.getTrangThai()) || STATUS_DA_THANH_TOAN.equals(hd.getTrangThai())) {
            return hd;
        }
        if (!isValidHinhThuc(hinhThucThanhToan)) {
            throw new IllegalArgumentException("Hình thức thanh toán không hợp lệ");
        }
        hd.setHinhThucThanhToan(hinhThucThanhToan);
        hd.setGhiChu(ghiChu);
        hd.setTrangThai(STATUS_DA_THANH_TOAN);
        return hoaDonRepo.save(hd);
    }

    /* ================= Hủy hóa đơn (detach các dòng) ================= */
    @Override
    public void cancel(Integer hoaDonId) {
        HoaDon hd = hoaDonRepo.findById(hoaDonId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn"));

        // tách các dòng điều trị
        dtRepo.detachByHoaDonId(hoaDonId);

        // tách các đơn thuốc
        List<DonThuoc> donThuocList = donThuocRepo.findByHoaDon_Id(hoaDonId);
        for (DonThuoc don : donThuocList) {
            don.setHoaDon(null);
        }
        donThuocRepo.saveAll(donThuocList);

        hd.setTrangThai(STATUS_DA_HUY);
        hoaDonRepo.save(hd);
    }

    /* ================= Tra cứu ================= */
    @Override
    @Transactional(readOnly = true)
    public Optional<HoaDon> findOne(Integer id) {
        return hoaDonRepo.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<HoaDon> list(String q, Pageable pageable) {
        if (pageable == null || pageable.getSort() == null || pageable.getSort().isUnsorted()) {
            pageable = PageRequest.of(
                    pageable != null ? pageable.getPageNumber() : 0,
                    pageable != null ? pageable.getPageSize() : 10,
                    Sort.by(Sort.Direction.DESC, "ngayLap")
            );
        }
        return hoaDonRepo.search(q, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<HoaDon> listByTrangThai(String trangThai, Pageable pageable) {
        Specification<HoaDon> spec = (root, cq, cb) ->
                cb.equal(root.get("trangThai"), trangThai);

        if (pageable == null || pageable.getSort() == null || pageable.getSort().isUnsorted()) {
            pageable = PageRequest.of(
                    pageable != null ? pageable.getPageNumber() : 0,
                    pageable != null ? pageable.getPageSize() : 10,
                    Sort.by(Sort.Direction.DESC, "ngayLap")
            );
        }
        return hoaDonRepo.findAll(spec, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HoaDon> findDraftOf(Integer khachHangId) {
        Specification<HoaDon> spec = (root, cq, cb) -> cb.and(
                cb.equal(root.get("khachHang").get("id"), khachHangId),
                cb.equal(root.get("trangThai"), STATUS_MOI_TAO)
        );
        Pageable top1 = PageRequest.of(0, 1, Sort.by(Sort.Direction.DESC, "ngayLap"));
        Page<HoaDon> page = hoaDonRepo.findAll(spec, top1);
        return page.isEmpty() ? Optional.empty() : Optional.of(page.getContent().get(0));
    }

    /* ================= Cập nhật ================= */
    @Override
    public HoaDon update(Integer id, InvoiceUpdateRequest req) {
        HoaDon hd = hoaDonRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Hóa đơn không tồn tại"));

        if (!isValidHinhThuc(req.getHinhThucThanhToan())) {
            throw new IllegalArgumentException("Hình thức thanh toán không hợp lệ");
        }

        hd.setHinhThucThanhToan(req.getHinhThucThanhToan());
        hd.setGhiChu(req.getGhiChu());

        if (!List.of(STATUS_MOI_TAO, STATUS_DA_THANH_TOAN, STATUS_DA_HUY)
                .contains(req.getTrangThai())) {
            throw new IllegalArgumentException("Trạng thái không hợp lệ");
        }
        hd.setTrangThai(req.getTrangThai());

        return hoaDonRepo.save(hd);
    }

    /* ================= Xóa ================= */
    @Override
    public void delete(Integer id) {
        HoaDon hd = hoaDonRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Hóa đơn không tồn tại"));
        dtRepo.detachByHoaDonId(id);
        hoaDonRepo.delete(hd);
    }

    /* ================= Chi tiết hóa đơn (dịch vụ + thuốc) ================= */
    @Override
    @Transactional(readOnly = true)
    public HoaDonDetailDto buildDetail(Integer id) {
        HoaDon hd = hoaDonRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn"));

        // 1) Dịch vụ / thủ thuật
        List<ChiTietDieuTri> dvList = dtRepo.findByHoaDon_Id(hd.getId());

        BigDecimal tongDichVu = BigDecimal.ZERO;
        for (ChiTietDieuTri dt : dvList) {
            BigDecimal thanhTien;
            if (dt.getThanhTien() != null) {
                thanhTien = dt.getThanhTien();
            } else {
                BigDecimal soLuong = dt.getSoLuong() != null
                        ? new BigDecimal(dt.getSoLuong())
                        : BigDecimal.ZERO;
                BigDecimal donGia = dt.getDonGia() != null ? dt.getDonGia() : BigDecimal.ZERO;
                BigDecimal giamGia = dt.getGiamGia() != null ? dt.getGiamGia() : BigDecimal.ZERO;
                thanhTien = soLuong.multiply(donGia).subtract(giamGia);
            }
            tongDichVu = tongDichVu.add(thanhTien);
        }

        // 2) Thuốc trong các đơn thuốc gắn với HĐ
        List<DonThuoc> donThuocList = donThuocRepo.findByHoaDon_Id(hd.getId());

        List<HoaDonThuocItemDto> thuocItemDtos = new ArrayList<>();
        BigDecimal tongThuoc = BigDecimal.ZERO;

        for (DonThuoc don : donThuocList) {
            List<ChiTietDonThuoc> ctList = chiTietDonThuocRepo.findByDonThuoc_Id(don.getId());

            for (ChiTietDonThuoc ct : ctList) {
                var thuoc = ct.getThuoc();

                String tenThuoc = (thuoc != null && thuoc.getTenThuoc() != null)
                        ? thuoc.getTenThuoc()
                        : "(Thuốc đã xóa)";

                BigDecimal donGia = (thuoc != null && thuoc.getGiaBan() != null)
                        ? thuoc.getGiaBan()
                        : BigDecimal.ZERO;

                Integer soLuongInt = ct.getSoLuong() != null ? ct.getSoLuong() : 0;
                BigDecimal soLuong = new BigDecimal(soLuongInt);

                BigDecimal thanhTien = donGia.multiply(soLuong);
                tongThuoc = tongThuoc.add(thanhTien);

                HoaDonThuocItemDto dto = HoaDonThuocItemDto.builder()
                        .donThuocId(don.getId())
                        .tenDonThuoc(don.getTenDonThuoc() != null
                                ? don.getTenDonThuoc()
                                : "Đơn thuốc #" + don.getId())
                        .thuocId(thuoc != null ? thuoc.getId() : null)
                        .tenThuoc(tenThuoc)
                        .soLuong(soLuongInt)
                        .donGia(donGia)
                        .thanhTien(thanhTien)
                        .build();

                thuocItemDtos.add(dto);
            }
        }

        // Trả về DTO tổng hợp (nhớ đảm bảo HoaDonDetailDto có field tongTienThuoc)
        return HoaDonDetailDto.from(hd, dvList, thuocItemDtos, tongDichVu, tongThuoc);
    }

    /* ================= Helpers ================= */
    private boolean isValidHinhThuc(String s) {
        if (s == null) return false;
        return Arrays.stream(HINH_THUC).anyMatch(h -> h.equalsIgnoreCase(s));
    }

    private String genMaHoaDon() {
        String date = LocalDateTime.now().format(DTF);
        String code;
        do {
            code = "HD_" + date + "_" + String.format("%05d", RAND.nextInt(100000));
        } while (hoaDonRepo.findByMaHoaDon(code).isPresent());
        return code;
    }

    /* =========================================================================
     *                    BÁO CÁO DOANH THU
     * ========================================================================= */

    private List<BaoCaoDoanhThuRow> toDto(List<BaoCaoDoanhThuView> rows) {
        if (rows == null) return List.of();
        List<BaoCaoDoanhThuRow> result = new ArrayList<>();
        for (BaoCaoDoanhThuView v : rows) {
            result.add(new BaoCaoDoanhThuRow(
                    v.getTenNhom(),
                    v.getSoHoaDon(),
                    v.getTongTien(),
                    v.getTrungBinh()
            ));
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaoCaoDoanhThuRow> baoCaoTheoNgay(LocalDateTime from, LocalDateTime to,
                                                  String hinhThuc, String status) {
        return toDto(hoaDonRepo.thongKeTheoNgay(from, to, hinhThuc, status));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaoCaoDoanhThuRow> baoCaoTheoThang(LocalDateTime from, LocalDateTime to,
                                                   String hinhThuc, String status) {
        return toDto(hoaDonRepo.thongKeTheoThang(from, to, hinhThuc, status));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaoCaoDoanhThuRow> baoCaoTheoTuan(LocalDateTime from, LocalDateTime to,
                                                  String hinhThuc, String status) {
        return toDto(hoaDonRepo.thongKeTheoTuan(from, to, hinhThuc, status));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaoCaoDoanhThuRow> baoCaoTheoQuy(LocalDateTime from, LocalDateTime to,
                                                 String hinhThuc, String status) {
        return toDto(hoaDonRepo.thongKeTheoQuy(from, to, hinhThuc, status));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaoCaoDoanhThuRow> baoCaoTheoNam(LocalDateTime from, LocalDateTime to,
                                                 String hinhThuc, String status) {
        return toDto(hoaDonRepo.thongKeTheoNam(from, to, hinhThuc, status));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaoCaoDoanhThuRow> baoCaoTheoBacSi(LocalDateTime from, LocalDateTime to,
                                                   String hinhThuc, String status) {
        return toDto(hoaDonRepo.thongKeTheoBacSi(from, to, hinhThuc, status));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaoCaoDoanhThuRow> baoCaoTheoHinhThuc(LocalDateTime from, LocalDateTime to,
                                                      String status) {
        return toDto(hoaDonRepo.thongKeTheoHinhThuc(from, to, status));
    }

    @Override
    public void attachUnbilledDonThuoc(Integer hoaDonId) {
        // 1. Tìm hóa đơn
        HoaDon hd = hoaDonRepo.findById(hoaDonId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn"));

        Integer khId = hd.getKhachHang().getId();

        // 2. Lấy các đơn thuốc của KH này mà chưa gắn hóa đơn
        List<DonThuoc> donThuocChuaGom = donThuocRepo.findByKhachHang_IdAndHoaDonIsNull(khId);
        if (donThuocChuaGom.isEmpty()) {
            return; // không có gì để gắn
        }

        // 3. Tính thêm tiền thuốc sẽ cộng
        BigDecimal extraThuoc = BigDecimal.ZERO;

        for (DonThuoc don : donThuocChuaGom) {
            List<ChiTietDonThuoc> ctList = chiTietDonThuocRepo.findByDonThuoc_Id(don.getId());

            for (ChiTietDonThuoc ct : ctList) {
                var thuoc = ct.getThuoc();

                BigDecimal donGia = (thuoc != null && thuoc.getGiaBan() != null)
                        ? thuoc.getGiaBan()
                        : BigDecimal.ZERO;

                BigDecimal soLuong = ct.getSoLuong() != null
                        ? new BigDecimal(ct.getSoLuong())
                        : BigDecimal.ZERO;

                BigDecimal thanhTien = donGia.multiply(soLuong);
                extraThuoc = extraThuoc.add(thanhTien);
            }

            // Gắn hóa đơn cho đơn thuốc
            don.setHoaDon(hd);
        }

        // 4. Lưu lại các đơn thuốc đã gắn hóa đơn
        donThuocRepo.saveAll(donThuocChuaGom);

        // 5. Cộng thêm tiền thuốc vào SoTien của hóa đơn
        if (extraThuoc.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal current = hd.getSoTien() != null ? hd.getSoTien() : BigDecimal.ZERO;
            hd.setSoTien(current.add(extraThuoc));
            hoaDonRepo.save(hd);
        }
    }
}
