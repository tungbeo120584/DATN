package com.example.datn_v2.repository;

import com.example.datn_v2.entity.KhachHang;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface KhachHangRepository extends JpaRepository<KhachHang, Integer>, JpaSpecificationExecutor<KhachHang> {

    Optional<KhachHang> findBySoDienThoai(String soDienThoai);

    @Query("""
        select kh from KhachHang kh
        where (:keyword is null or :keyword = '' 
               or kh.hoTen like concat('%', :keyword, '%')
               or kh.soDienThoai like concat('%', :keyword, '%')
               or kh.email like concat('%', :keyword, '%'))
        """)
    Page<KhachHang> search(@Param("keyword") String keyword, Pageable pageable);

    Page<KhachHang> findByHoTenContainingIgnoreCaseOrSoDienThoaiContainingIgnoreCase(
            String hoTen, String sdt, Pageable pageable
    );

    // 1) Xóa bảng trung gian ThanhToan_DieuTri (FK tới PhieuThu + ChiTietDieuTri)
    @Modifying
    @Query(value = """
        DELETE FROM ThanhToan_DieuTri
        WHERE ID_PhieuThu IN (SELECT ID_PhieuThu FROM PhieuThu WHERE ID_KhachHang = :khId)
           OR ID_DieuTri   IN (SELECT ID_DieuTri   FROM ChiTietDieuTri WHERE ID_KhachHang = :khId)
        """, nativeQuery = true)
    void deleteThanhToanDieuTriByKhachHang(@Param("khId") Integer khId);

    // 2) Xóa chi tiết đơn thuốc của các đơn thuốc thuộc khách hàng
    @Modifying
    @Query(value = """
        DELETE FROM ChiTietDonThuoc
        WHERE ID_DonThuoc IN (
            SELECT ID_DonThuoc FROM DonThuoc WHERE ID_KhachHang = :khId
        )
        """, nativeQuery = true)
    void deleteChiTietDonThuocByKhachHang(@Param("khId") Integer khId);

    // 3) Xóa chi tiết điều trị của khách hàng
    @Modifying
    @Query(value = "DELETE FROM ChiTietDieuTri WHERE ID_KhachHang = :khId", nativeQuery = true)
    void deleteChiTietDieuTriByKhachHang(@Param("khId") Integer khId);

    // 4) Xóa đơn thuốc của khách hàng
    @Modifying
    @Query(value = "DELETE FROM DonThuoc WHERE ID_KhachHang = :khId", nativeQuery = true)
    void deleteDonThuocByKhachHang(@Param("khId") Integer khId);

    // 5) Xóa phiếu thu của khách hàng
    @Modifying
    @Query(value = "DELETE FROM PhieuThu WHERE ID_KhachHang = :khId", nativeQuery = true)
    void deletePhieuThuByKhachHang(@Param("khId") Integer khId);

    // 6) Xóa lịch hẹn của khách hàng
    @Modifying
    @Query(value = "DELETE FROM LichHen WHERE ID_KhachHang = :khId", nativeQuery = true)
    void deleteLichHenByKhachHang(@Param("khId") Integer khId);

    // 7) Xóa các lần khám (nếu bạn có dùng LanKham)
    @Modifying
    @Query(value = "DELETE FROM LanKham WHERE ID_KhachHang = :khId", nativeQuery = true)
    void deleteLanKhamByKhachHang(@Param("khId") Integer khId);

    // 8) Xóa các hóa đơn thuộc khách hàng
    @Modifying
    @Query(value = "DELETE FROM HoaDon WHERE ID_KhachHang = :khId", nativeQuery = true)
    void deleteHoaDonByKhachHang(@Param("khId") Integer khId);
}
