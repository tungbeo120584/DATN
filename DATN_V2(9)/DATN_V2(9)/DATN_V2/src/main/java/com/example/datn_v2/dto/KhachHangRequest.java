package com.example.datn_v2.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public class KhachHangRequest {
    @NotBlank(message = "Họ tên là bắt buộc")
    private String hoTen;

    @NotBlank(message = "SĐT là bắt buộc")
    private String soDienThoai;

    private String gioiTinh;
    private LocalDate ngaySinh;
    private String diaChi;
    private String ngheNghiep;

    @Email(message = "Email không hợp lệ")
    private String email;

    private String cccd;
    private String tienSuBenh;
    private String ghiChu;
    private Integer idNhanSuTao;

    // getters/setters
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }

    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public String getNgheNghiep() { return ngheNghiep; }
    public void setNgheNghiep(String ngheNghiep) { this.ngheNghiep = ngheNghiep; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCccd() { return cccd; }
    public void setCccd(String cccd) { this.cccd = cccd; }

    public String getTienSuBenh() { return tienSuBenh; }
    public void setTienSuBenh(String tienSuBenh) { this.tienSuBenh = tienSuBenh; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public Integer getIdNhanSuTao() { return idNhanSuTao; }
    public void setIdNhanSuTao(Integer idNhanSuTao) { this.idNhanSuTao = idNhanSuTao; }
}
