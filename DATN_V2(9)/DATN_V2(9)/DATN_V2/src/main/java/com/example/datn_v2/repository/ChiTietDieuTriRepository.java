package com.example.datn_v2.repository;

import com.example.datn_v2.entity.ChiTietDieuTri;
import com.example.datn_v2.entity.DichVu;
import com.example.datn_v2.entity.KhachHang;
import com.example.datn_v2.entity.NhanSu;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ChiTietDieuTriRepository extends
        JpaRepository<ChiTietDieuTri, Integer>,
        JpaSpecificationExecutor<ChiTietDieuTri> {

    /* ========= Paging theo khách hàng ========= */
    @EntityGraph(attributePaths = {"khachHang","dichVu","bacSi","troThu","hoaDon"})
    Page<ChiTietDieuTri> findByKhachHang_Id(Integer khId, Pageable pageable);

    @EntityGraph(attributePaths = {"khachHang","dichVu","bacSi","troThu","hoaDon"})
    Page<ChiTietDieuTri> findByKhachHangOrderByNgayDieuTriDesc(KhachHang khachHang, Pageable pageable);

    /* ========= Lọc theo bác sĩ + trạng thái ========= */
    @EntityGraph(attributePaths = {"khachHang","dichVu","bacSi","troThu","hoaDon"})
    Page<ChiTietDieuTri> findByBacSiAndTrangThaiInOrderByNgayDieuTriDesc(
            NhanSu bacSi, List<String> trangThai, Pageable pageable);

    /* ========= Bộ lọc tổng hợp (nullable params -> bỏ qua điều kiện) ========= */
    @Query("""
        select dt from ChiTietDieuTri dt
        where (:kh is null or dt.khachHang = :kh)
          and (:bacSi is null or dt.bacSi = :bacSi)
          and (:dv is null or dt.dichVu = :dv)
          and (:from is null or dt.ngayDieuTri >= :from)
          and (:to is null or dt.ngayDieuTri <= :to)
          and (:trangThais is null or dt.trangThai in :trangThais)
        order by dt.ngayDieuTri desc
        """)
    @EntityGraph(attributePaths = {"khachHang","dichVu","bacSi","troThu","hoaDon"})
    Page<ChiTietDieuTri> filter(
            @Param("kh") KhachHang kh,
            @Param("bacSi") NhanSu bacSi,
            @Param("dv") DichVu dichVu,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            @Param("trangThais") List<String> trangThais,
            Pageable pageable);

    /* ========= Top N theo ngày điều trị & đếm theo KH ========= */
    @Query("""
        select dt from ChiTietDieuTri dt
        where dt.khachHang.id = :idKh
        order by dt.ngayDieuTri desc
        """)
    @EntityGraph(attributePaths = {"khachHang","dichVu","bacSi","troThu","hoaDon"})
    Page<ChiTietDieuTri> findByIdKhachHangOrderByNgayDieuTriDesc(
            @Param("idKh") Integer idKh, Pageable pageable);

    @Query("""
        select count(dt) from ChiTietDieuTri dt
        where dt.khachHang.id = :idKh
        """)
    long countByIdKhachHang(@Param("idKh") Integer idKh);

    /* ========= Tổng hợp cho cards (theo KH) ========= */
    interface TongHop {
        BigDecimal getTongDieuTri();   // sum(thanhTien + giamGia)
        BigDecimal getTongGiamGia();   // sum(giamGia)
        BigDecimal getPhaiThanhToan(); // sum(thanhTien)
        BigDecimal getDaThanhToan();   // sum(thanhTien where trangThai='Hoàn thành')
    }

    @Query("""
      select
        coalesce(sum(dt.thanhTien + dt.giamGia), 0) as tongDieuTri,
        coalesce(sum(dt.giamGia), 0)                as tongGiamGia,
        coalesce(sum(dt.thanhTien), 0)              as phaiThanhToan,
        coalesce(sum(case when dt.trangThai = 'Hoàn thành' then dt.thanhTien else 0 end), 0) as daThanhToan
      from ChiTietDieuTri dt
      where dt.khachHang.id = :idKh
    """)
    ChiTietDieuTriRepository.TongHop tongHop(@Param("idKh") Integer idKh);

    /* ========= Phục vụ Tab Thanh toán ========= */

    // Danh sách điều trị "chưa gắn hóa đơn" của 1 khách (UI label: "Hóa đơn chưa thanh toán")
    @Query("""
        select dt from ChiTietDieuTri dt
        where dt.khachHang.id = :khId
          and dt.hoaDon is null
        order by dt.ngayDieuTri desc
    """)
    @EntityGraph(attributePaths = {"khachHang","dichVu","bacSi","troThu"})
    Page<ChiTietDieuTri> findUnbilledByKhachHang(@Param("khId") Integer khId, Pageable pageable);

    // Đếm xem trong tập ID có dòng nào đã gắn hóa đơn chưa (để chặn chọn trùng)
    @Query("""
        select count(dt) from ChiTietDieuTri dt
        where dt.id in :ids and dt.hoaDon is not null
    """)
    long countAlreadyBilled(@Param("ids") List<Integer> ids);

    // Helper tránh lỗi khi ids rỗng
    default long countAlreadyBilledSafe(List<Integer> ids) {
        return (ids == null || ids.isEmpty()) ? 0L : countAlreadyBilled(ids);
    }

    // Lấy tất cả dòng điều trị thuộc một hóa đơn (tiện hiển thị/chi tiết hoặc detach)
    @EntityGraph(attributePaths = {"khachHang","dichVu","bacSi","troThu","hoaDon"})
    List<ChiTietDieuTri> findByHoaDon_Id(Integer hoaDonId);

    // Detach hàng loạt: đưa các dòng điều trị về trạng thái "chưa gắn hóa đơn"
    @Modifying
    @Query("update ChiTietDieuTri dt set dt.hoaDon = null where dt.hoaDon.id = :hoaDonId")
    int detachByHoaDonId(@Param("hoaDonId") Integer hoaDonId);

    /* ========= PHẦN THÊM MỚI: lấy trạng thái điều trị theo KH + ngày ========= */

    @Query("""
        select dt.trangThai from ChiTietDieuTri dt
        where dt.khachHang.id = :khId
          and dt.ngayDieuTri = :ngay
        """)
    List<String> findTrangThaiByKhachHangAndNgay(@Param("khId") Integer khachHangId,
                                                 @Param("ngay") LocalDate ngay);

    /* ========= PHẦN THÊM MỚI: theo lịch hẹn ========= */

    // Lấy tất cả điều trị được sinh ra từ 1 lịch hẹn (để debug/thống kê)
    @EntityGraph(attributePaths = {"khachHang","dichVu","bacSi","troThu","hoaDon"})
    List<ChiTietDieuTri> findByLichHen_Id(Integer lichHenId);

    /**
     * Dùng cho rule Bước 3:
     * kiểm tra xem trong 1 lịch hẹn có điều trị ở trạng thái Đang thực hiện / Hoàn thành hay không.
     */
    boolean existsByLichHen_IdAndTrangThaiIn(Integer lichHenId, List<String> trangThais);
}
