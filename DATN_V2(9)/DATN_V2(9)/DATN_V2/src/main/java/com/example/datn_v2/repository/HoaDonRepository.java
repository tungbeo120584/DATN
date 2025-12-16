package com.example.datn_v2.repository;

import com.example.datn_v2.dto.BaoCaoDoanhThuView;
import com.example.datn_v2.entity.HoaDon;
import com.example.datn_v2.entity.KhachHang;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface HoaDonRepository extends JpaRepository<HoaDon, Integer>, JpaSpecificationExecutor<HoaDon> {

    Optional<HoaDon> findByMaHoaDon(String maHoaDon);

    @EntityGraph(attributePaths = {"khachHang", "nguoiTao"})
    Page<HoaDon> findByKhachHang(KhachHang kh, Pageable pageable);

    @Query("""
        select hd from HoaDon hd
        where (:q is null or :q = '' or hd.maHoaDon like concat('%', :q, '%'))
    """)
    Page<HoaDon> search(@Param("q") String q, Pageable pageable);

    @EntityGraph(attributePaths = {"khachHang", "nguoiTao", "items", "items.dichVu", "items.bacSi", "items.troThu"})
    Optional<HoaDon> findOneWithAllById(Integer id);

    @EntityGraph(attributePaths = {"khachHang", "nguoiTao"})
    Page<HoaDon> findByKhachHangAndTrangThai(KhachHang kh, String trangThai, Pageable pageable);

    @EntityGraph(attributePaths = {"khachHang", "nguoiTao"})
    Page<HoaDon> findByTrangThai(String trangThai, Pageable pageable);


    /* ============================================================
     *  TỔNG TIỀN ĐÃ THANH TOÁN THEO KHÁCH HÀNG
     *  → dùng để tính card "Đã thanh toán" trong tab thanh toán
     * ============================================================ */
    @Query("""
        select coalesce(sum(hd.soTien), cast(0 as bigdecimal))
        from HoaDon hd
        where hd.khachHang.id = :khId
          and hd.trangThai = :status
    """)
    BigDecimal tongDaThanhToan(@Param("khId") Integer khachHangId,
                               @Param("status") String status);


    /* =============================== KPI (JPQL) =============================== */

    @Query("""
      select coalesce(sum(hd.soTien), cast(0 as bigdecimal)) from HoaDon hd
      where (:from is null or hd.ngayLap >= :from)
        and (:to   is null or hd.ngayLap <= :to)
        and (:hinhThuc is null or :hinhThuc = '' or hd.hinhThucThanhToan = :hinhThuc)
        and (:status   is null or :status = '' or hd.trangThai = :status)
    """)
    BigDecimal sumSoTien(@Param("from") LocalDateTime from,
                         @Param("to") LocalDateTime to,
                         @Param("hinhThuc") String hinhThuc,
                         @Param("status") String status);

    @Query("""
      select count(hd) from HoaDon hd
      where (:from is null or hd.ngayLap >= :from)
        and (:to   is null or hd.ngayLap <= :to)
        and (:hinhThuc is null or :hinhThuc = '' or hd.hinhThucThanhToan = :hinhThuc)
        and (:status   is null or :status = '' or hd.trangThai = :status)
    """)
    Long countHoaDon(@Param("from") LocalDateTime from,
                     @Param("to") LocalDateTime to,
                     @Param("hinhThuc") String hinhThuc,
                     @Param("status") String status);

    @Query("""
      select coalesce(avg(hd.soTien), cast(0 as bigdecimal)) from HoaDon hd
      where (:from is null or hd.ngayLap >= :from)
        and (:to   is null or hd.ngayLap <= :to)
        and (:hinhThuc is null or :hinhThuc = '' or hd.hinhThucThanhToan = :hinhThuc)
        and (:status   is null or :status = '' or hd.trangThai = :status)
    """)
    BigDecimal avgSoTien(@Param("from") LocalDateTime from,
                         @Param("to") LocalDateTime to,
                         @Param("hinhThuc") String hinhThuc,
                         @Param("status") String status);


    @Query("""
      select coalesce(sum(hd.soTien), cast(0 as bigdecimal)) from HoaDon hd
      where hd.hinhThucThanhToan = 'Tiền mặt'
        and (:from is null or hd.ngayLap >= :from)
        and (:to   is null or hd.ngayLap <= :to)
        and (:status is null or :status = '' or hd.trangThai = :status)
    """)
    BigDecimal sumTienMat(@Param("from") LocalDateTime from,
                          @Param("to") LocalDateTime to,
                          @Param("status") String status);

    @Query("""
      select coalesce(sum(hd.soTien), cast(0 as bigdecimal)) from HoaDon hd
      where hd.hinhThucThanhToan = 'Chuyển khoản'
        and (:from is null or hd.ngayLap >= :from)
        and (:to   is null or hd.ngayLap <= :to)
        and (:status is null or :status = '' or hd.trangThai = :status)
    """)
    BigDecimal sumChuyenKhoan(@Param("from") LocalDateTime from,
                              @Param("to") LocalDateTime to,
                              @Param("status") String status);

    @Query("""
      select coalesce(sum(hd.soTien), cast(0 as bigdecimal)) from HoaDon hd
      where hd.hinhThucThanhToan = 'Thẻ'
        and (:from is null or hd.ngayLap >= :from)
        and (:to   is null or hd.ngayLap <= :to)
        and (:status is null or :status = '' or hd.trangThai = :status)
    """)
    BigDecimal sumThe(@Param("from") LocalDateTime from,
                      @Param("to") LocalDateTime to,
                      @Param("status") String status);


    /* ======================= BÁO CÁO (native → BaoCaoDoanhThuView) ======================= */

    @Query(value = """
        select
          FORMAT(hd.NgayLap, 'yyyy-MM-dd')                           as tenNhom,
          count(*)                                                   as soHoaDon,
          COALESCE(SUM(hd.SoTien), 0)                                as tongTien,
          COALESCE(AVG(CAST(hd.SoTien as decimal(18,2))), 0)         as trungBinh
        from dbo.HoaDon hd
        where (:from is null or hd.NgayLap >= :from)
          and (:to   is null or hd.NgayLap <= :to)
          and (:hinhThuc is null or :hinhThuc = '' or hd.HinhThucThanhToan = :hinhThuc)
          and (:status   is null or :status = '' or hd.TrangThai = :status)
        group by FORMAT(hd.NgayLap, 'yyyy-MM-dd')
        order by MIN(hd.NgayLap)
    """, nativeQuery = true)
    List<BaoCaoDoanhThuView> thongKeTheoNgay(@Param("from") LocalDateTime from,
                                             @Param("to") LocalDateTime to,
                                             @Param("hinhThuc") String hinhThuc,
                                             @Param("status") String status);


    @Query(value = """
        select
          FORMAT(hd.NgayLap, 'yyyy-MM')                               as tenNhom,
          count(*)                                                    as soHoaDon,
          COALESCE(SUM(hd.SoTien), 0)                                 as tongTien,
          COALESCE(AVG(CAST(hd.SoTien as decimal(18,2))), 0)          as trungBinh
        from dbo.HoaDon hd
        where (:from is null or hd.NgayLap >= :from)
          and (:to   is null or hd.NgayLap <= :to)
          and (:hinhThuc is null or :hinhThuc = '' or hd.HinhThucThanhToan = :hinhThuc)
          and (:status   is null or :status = '' or hd.TrangThai = :status)
        group by FORMAT(hd.NgayLap, 'yyyy-MM')
        order by MIN(hd.NgayLap)
    """, nativeQuery = true)
    List<BaoCaoDoanhThuView> thongKeTheoThang(@Param("from") LocalDateTime from,
                                              @Param("to") LocalDateTime to,
                                              @Param("hinhThuc") String hinhThuc,
                                              @Param("status") String status);


    @Query(value = """
        select
          CONCAT(N'Tuần ', RIGHT('00' + CAST(DATEPART(ISO_WEEK, hd.NgayLap) as varchar(2)), 2)) as tenNhom,
          count(*)                                                    as soHoaDon,
          COALESCE(SUM(hd.SoTien), 0)                                 as tongTien,
          COALESCE(AVG(CAST(hd.SoTien as decimal(18,2))), 0)          as trungBinh
        from dbo.HoaDon hd
        where (:from is null or hd.NgayLap >= :from)
          and (:to   is null or hd.NgayLap <= :to)
          and (:hinhThuc is null or :hinhThuc = '' or hd.HinhThucThanhToan = :hinhThuc)
          and (:status   is null or :status = '' or hd.TrangThai = :status)
        group by DATEPART(ISO_WEEK, hd.NgayLap)
        order by MIN(hd.NgayLap)
    """, nativeQuery = true)
    List<BaoCaoDoanhThuView> thongKeTheoTuan(@Param("from") LocalDateTime from,
                                             @Param("to") LocalDateTime to,
                                             @Param("hinhThuc") String hinhThuc,
                                             @Param("status") String status);


    @Query(value = """
        select
          CONCAT('Q', CAST(DATEPART(QUARTER, hd.NgayLap) as varchar(2))) as tenNhom,
          count(*)                                                       as soHoaDon,
          COALESCE(SUM(hd.SoTien), 0)                                    as tongTien,
          COALESCE(AVG(CAST(hd.SoTien as decimal(18,2))), 0)            as trungBinh
        from dbo.HoaDon hd
        where (:from is null or hd.NgayLap >= :from)
          and (:to   is null or hd.NgayLap <= :to)
          and (:hinhThuc is null or :hinhThuc = '' or hd.HinhThucThanhToan = :hinhThuc)
          and (:status   is null or :status = '' or hd.TrangThai = :status)
        group by DATEPART(QUARTER, hd.NgayLap)
        order by MIN(hd.NgayLap)
    """, nativeQuery = true)
    List<BaoCaoDoanhThuView> thongKeTheoQuy(@Param("from") LocalDateTime from,
                                            @Param("to") LocalDateTime to,
                                            @Param("hinhThuc") String hinhThuc,
                                            @Param("status") String status);


    @Query(value = """
        select
          CAST(YEAR(hd.NgayLap) as varchar(4))                       as tenNhom,
          count(*)                                                   as soHoaDon,
          COALESCE(SUM(hd.SoTien), 0)                                as tongTien,
          COALESCE(AVG(CAST(hd.SoTien as decimal(18,2))), 0)         as trungBinh
        from dbo.HoaDon hd
        where (:from is null or hd.NgayLap >= :from)
          and (:to   is null or hd.NgayLap <= :to)
          and (:hinhThuc is null or :hinhThuc = '' or hd.HinhThucThanhToan = :hinhThuc)
          and (:status   is null or :status = '' or hd.TrangThai = :status)
        group by YEAR(hd.NgayLap)
        order by MIN(hd.NgayLap)
    """, nativeQuery = true)
    List<BaoCaoDoanhThuView> thongKeTheoNam(@Param("from") LocalDateTime from,
                                            @Param("to") LocalDateTime to,
                                            @Param("hinhThuc") String hinhThuc,
                                            @Param("status") String status);


    @Query(value = """
        select
          ns.HoTen                                                  as tenNhom,
          count(*)                                                  as soHoaDon,
          COALESCE(SUM(hd.SoTien), 0)                               as tongTien,
          COALESCE(AVG(CAST(hd.SoTien as decimal(18,2))), 0)        as trungBinh
        from dbo.HoaDon hd
        join dbo.NhanSu ns on ns.ID_NhanSu = hd.ID_NguoiTao
        where (:from is null or hd.NgayLap >= :from)
          and (:to   is null or hd.NgayLap <= :to)
          and (:hinhThuc is null or :hinhThuc = '' or hd.HinhThucThanhToan = :hinhThuc)
          and (:status   is null or :status = '' or hd.TrangThai = :status)
        group by ns.HoTen
        order by ns.HoTen
    """, nativeQuery = true)
    List<BaoCaoDoanhThuView> thongKeTheoBacSi(@Param("from") LocalDateTime from,
                                              @Param("to") LocalDateTime to,
                                              @Param("hinhThuc") String hinhThuc,
                                              @Param("status") String status);


    @Query(value = """
        select
          hd.HinhThucThanhToan                                      as tenNhom,
          count(*)                                                  as soHoaDon,
          COALESCE(SUM(hd.SoTien), 0)                               as tongTien,
          COALESCE(AVG(CAST(hd.SoTien as decimal(18,2))), 0)        as trungBinh
        from dbo.HoaDon hd
        where (:from is null or hd.NgayLap >= :from)
          and (:to   is null or hd.NgayLap <= :to)
          and (:status   is null or :status = '' or hd.TrangThai = :status)
        group by hd.HinhThucThanhToan
        order by hd.HinhThucThanhToan
    """, nativeQuery = true)
    List<BaoCaoDoanhThuView> thongKeTheoHinhThuc(@Param("from") LocalDateTime from,
                                                 @Param("to") LocalDateTime to,
                                                 @Param("status") String status);

}
