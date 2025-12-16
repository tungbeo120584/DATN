// src/main/java/com/example/datn_v2/repository/LichHenRepository.java
package com.example.datn_v2.repository;

import com.example.datn_v2.entity.LichHen;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface LichHenRepository extends JpaRepository<LichHen, Integer> {

    /* ===== Tìm kiếm danh sách lịch hẹn (admin) ===== */
    @Query("""
        select lh from LichHen lh
        left join lh.khachHang kh
        left join lh.bacSi bs
        where (:kw is null or :kw = '' 
               or lower(kh.hoTen) like lower(concat('%', :kw, '%'))
               or kh.soDienThoai like concat('%', :kw, '%'))
          and (:st is null or :st = '' or lh.trangThai = :st)
        """)
    Page<LichHen> search(@Param("kw") String keyword,
                         @Param("st") String trangThai,
                         Pageable pageable);

    /* ===== Kiểm tra trùng khung giờ theo bác sĩ ===== */
    @Query("""
        select count(lh) from LichHen lh
        where lh.bacSi.id = :bacSiId
          and lh.trangThai in ('Chờ xác nhận','Đã xác nhận','Đang khám')
          and (lh.thoiGianBatDau < :endTime and lh.thoiGianKetThuc > :startTime)
        """)
    long countConflict(@Param("bacSiId") Integer bacSiId,
                       @Param("startTime") LocalDateTime startTime,
                       @Param("endTime") LocalDateTime endTime);

    /* ===== Phân trang lịch hẹn theo khách hàng  ===== */
    @Query("""
        select lh from LichHen lh
        where lh.khachHang.id = :khId
        """)
    Page<LichHen> findByIdKhachHangOrderByThoiGianBatDauDesc(@Param("khId") Integer khachHangId,
                                                             Pageable pageable);

    /* ===== Đếm số lịch hẹn sắp tới của khách ===== */
    long countByKhachHang_IdAndThoiGianBatDauAfter(Integer khachHangId, LocalDateTime afterTime);

    /* ===== Lịch hẹn theo KH + lọc khoảng thời gian (dùng cho tab Lịch hẹn nâng cao nếu có) ===== */
    @Query("""
        select lh from LichHen lh
        where lh.khachHang.id = :khId
          and (:from is null or lh.thoiGianBatDau >= :from)
          and (:to   is null or lh.thoiGianBatDau < :to)
        order by lh.thoiGianBatDau desc
        """)
    Page<LichHen> findByKhachHangAndRange(@Param("khId") Integer khachHangId,
                                          @Param("from") LocalDateTime from,
                                          @Param("to") LocalDateTime to,
                                          Pageable pageable);

    /* ===== Lấy toàn bộ lịch hẹn của 1 ngày (để khóa slot) ===== */
    @Query("""
        select lh from LichHen lh
        where lh.thoiGianBatDau >= :start and lh.thoiGianBatDau < :end
          and lh.trangThai in ('Chờ xác nhận','Đã xác nhận','Đang khám')
        """)
    List<LichHen> findAllOnDay(@Param("start") LocalDateTime startOfDay,
                               @Param("end") LocalDateTime endOfDay);

    /* ===== Dùng cho lịch (view ngày/tuần/tháng) ===== */
    @Query("""
        select lh from LichHen lh
        left join fetch lh.khachHang kh
        left join fetch lh.bacSi bs
        where lh.thoiGianBatDau >= :from
          and lh.thoiGianBatDau < :to
          and (:bacSiId is null or bs.id = :bacSiId)
        order by lh.thoiGianBatDau asc
        """)
    List<LichHen> findForCalendar(@Param("from") LocalDateTime from,
                                  @Param("to") LocalDateTime to,
                                  @Param("bacSiId") Integer bacSiId);

    /* ===== Wrapper tương thích ngược (để controller vẫn dùng tên cũ) ===== */
    default long countByIdKhachHangAndThoiGianBatDauAfter(Integer khId, LocalDateTime afterTime) {
        return countByKhachHang_IdAndThoiGianBatDauAfter(khId, afterTime);
    }
}
