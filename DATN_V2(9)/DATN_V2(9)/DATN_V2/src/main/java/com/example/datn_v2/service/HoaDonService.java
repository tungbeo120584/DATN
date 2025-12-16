// src/main/java/com/example/datn_v2/service/HoaDonService.java
package com.example.datn_v2.service;

import com.example.datn_v2.dto.BaoCaoDoanhThuRow;
import com.example.datn_v2.dto.HoaDonDetailDto;
import com.example.datn_v2.dto.InvoiceCreateRequest;
import com.example.datn_v2.dto.InvoiceUpdateRequest;
import com.example.datn_v2.entity.ChiTietDieuTri;
import com.example.datn_v2.entity.HoaDon;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface HoaDonService {

    String STATUS_MOI_TAO       = "Đang xử lý";
    String STATUS_DA_THANH_TOAN = "Đã thanh toán";
    String STATUS_DA_HUY        = "Hủy";

    /* ===== Flow chính ===== */
    void ensureDraftFor(ChiTietDieuTri justSaved);
    HoaDon create(InvoiceCreateRequest req);
    HoaDon markPaid(Integer hoaDonId, String hinhThucThanhToan, String ghiChu);
    void cancel(Integer hoaDonId);
    void delete(Integer id);

    /**
     * Gắn tất cả các đơn thuốc của khách hàng (ID_KhachHang)
     * đang chưa có hóa đơn (ID_HoaDon IS NULL) vào hóa đơn này,
     * đồng thời cộng thêm tiền thuốc vào SoTien của hóa đơn.
     */
    void attachUnbilledDonThuoc(Integer hoaDonId);

    /* ===== Tra cứu / danh sách ===== */
    Optional<HoaDon> findOne(Integer id);
    Page<HoaDon> list(String q, Pageable pageable);
    Page<HoaDon> listByTrangThai(String trangThai, Pageable pageable);
    Optional<HoaDon> findDraftOf(Integer khachHangId);
    HoaDon update(Integer id, InvoiceUpdateRequest req);

    /* ===== Chi tiết hóa đơn (thủ thuật + thuốc) ===== */
    HoaDonDetailDto buildDetail(Integer id);

    /* ===== Danh mục ===== */
    String[] hinhThucCoDinh();

    /* ===== BÁO CÁO DOANH THU ===== */
    List<BaoCaoDoanhThuRow> baoCaoTheoNgay (LocalDateTime from, LocalDateTime to, String hinhThuc, String status);
    List<BaoCaoDoanhThuRow> baoCaoTheoThang(LocalDateTime from, LocalDateTime to, String hinhThuc, String status);
    List<BaoCaoDoanhThuRow> baoCaoTheoTuan (LocalDateTime from, LocalDateTime to, String hinhThuc, String status);
    List<BaoCaoDoanhThuRow> baoCaoTheoQuy  (LocalDateTime from, LocalDateTime to, String hinhThuc, String status);
    List<BaoCaoDoanhThuRow> baoCaoTheoNam  (LocalDateTime from, LocalDateTime to, String hinhThuc, String status);
    List<BaoCaoDoanhThuRow> baoCaoTheoBacSi(LocalDateTime from, LocalDateTime to, String hinhThuc, String status);
    List<BaoCaoDoanhThuRow> baoCaoTheoHinhThuc(LocalDateTime from, LocalDateTime to, String status);
}
