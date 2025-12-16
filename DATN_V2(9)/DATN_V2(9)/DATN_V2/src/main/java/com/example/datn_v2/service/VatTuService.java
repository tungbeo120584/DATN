package com.example.datn_v2.service;

import com.example.datn_v2.entity.VatTu;

import java.util.List;

public interface VatTuService {
    List<VatTu> findAll(String keyword);
    VatTu create(VatTu vt);
    VatTu update(Integer id, VatTu vt);
    void delete(Integer id);

    // Nhập/Xuất
    VatTu nhapKho(Integer idVatTu, int soLuongNhap, String ghiChuOptional);
    VatTu xuatKho(Integer idVatTu, int soLuongXuat, String lyDoOptional);
}
