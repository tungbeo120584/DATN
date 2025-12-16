package com.example.datn_v2.service;

import com.example.datn_v2.dto.NhanSuDto;
import com.example.datn_v2.dto.NhanSuRequest;

import java.util.List;

public interface NhanSuService {

    List<NhanSuDto> danhSachNhanSu();

    List<NhanSuDto> timKiemNhanSu(String tuKhoa);

    NhanSuDto chiTiet(Integer id);

    NhanSuDto luuNhanSu(NhanSuRequest request); // thêm / sửa

    void xoaNhanSu(Integer id);
}
