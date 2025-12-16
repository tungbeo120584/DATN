package com.example.datn_v2.repository;

import com.example.datn_v2.entity.NhanSu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface NhanSuRepository extends JpaRepository<NhanSu, Integer> {

    /** Lấy tất cả nhân sự đang active, sắp xếp theo tên */
    List<NhanSu> findByIsActiveTrueOrderByHoTenAsc();

    /** Tìm theo vai trò + active */
    List<NhanSu> findByVaiTroAndIsActiveTrueOrderByHoTenAsc(String vaiTro);


    List<NhanSu> findByHoTenContainingIgnoreCaseOrSoDienThoaiContainingIgnoreCase(
            String hoTen, String soDienThoai
    );
    Optional<NhanSu> findByEmailIgnoreCase(String email);

}
