package com.example.datn_v2.repository;

import com.example.datn_v2.entity.KhachHang;
import com.example.datn_v2.entity.NhanSu;
import com.example.datn_v2.entity.PhieuThu;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PhieuThuRepository extends JpaRepository<PhieuThu, Integer>, JpaSpecificationExecutor<PhieuThu> {

    Optional<PhieuThu> findByMaPhieu(String maPhieu);

    Page<PhieuThu> findByKhachHangOrderByNgayLapDesc(KhachHang khachHang, Pageable pageable);

    /* ====== FILTER TỔNG QUÁT (tuỳ dùng) ====== */
    @Query("""
        select pt from PhieuThu pt
        where (:kh is null or pt.khachHang = :kh)
          and (:nguoiTao is null or pt.nguoiTao = :nguoiTao)
          and (:from is null or pt.ngayLap >= :from)
          and (:to is null or pt.ngayLap <= :to)
          and (:trangThai is null or :trangThai = '' or pt.trangThai = :trangThai)
          and (:hinhThuc is null or :hinhThuc = '' or pt.hinhThucThanhToan = :hinhThuc)
        order by pt.ngayLap desc
        """)
    Page<PhieuThu> filter(
            @Param("kh") KhachHang kh,
            @Param("nguoiTao") NhanSu nguoiTao,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("trangThai") String trangThai,
            @Param("hinhThuc") String hinhThucThanhToan,
            Pageable pageable);

    /* ====== HÀM ĐANG ĐƯỢC CONTROLLER GỌI ====== */

    // Tổng đã thu (chỉ trạng thái 'Hoàn thành')
    @Query("""
        select coalesce(sum(p.soTien), 0)
        from PhieuThu p
        where p.khachHang.id = :idKh
          and p.trangThai = 'Hoàn thành'
        """)
    BigDecimal sumDaThuHoanThanh(@Param("idKh") Integer idKh);

    // Tổng đã thu theo HÌNH THỨC (Tiền mặt / Chuyển khoản / Thẻ) và chỉ 'Hoàn thành'
    @Query("""
        select coalesce(sum(p.soTien), 0)
        from PhieuThu p
        where p.khachHang.id = :idKh
          and p.hinhThucThanhToan = :ht
          and p.trangThai = 'Hoàn thành'
        """)
    BigDecimal sumDaThuTheoHinhThuc(@Param("idKh") Integer idKh,
                                    @Param("ht") String hinhThucThanhToan);

    // Đếm số phiếu thu theo KH
    @Query("""
        select count(p)
        from PhieuThu p
        where p.khachHang.id = :idKh
        """)
    long countByIdKhachHang(@Param("idKh") Integer idKh);

    // Lấy 5 phiếu thu gần nhất theo KH
    @Query("""
        select p
        from PhieuThu p
        where p.khachHang.id = :idKh
        order by p.ngayLap desc
        """)
    List<PhieuThu> findTop5ByIdKhachHangOrderByNgayLapDesc(@Param("idKh") Integer idKh);
}
