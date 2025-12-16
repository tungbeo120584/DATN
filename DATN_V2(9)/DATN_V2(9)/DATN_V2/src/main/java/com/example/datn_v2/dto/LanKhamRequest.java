package com.example.datn_v2.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class LanKhamRequest {
    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime ngayKham;

    @NotNull
    private Integer idKhachHang;

    @NotNull
    private Integer idNhanSu;

    private String noiDungKham;
    private String chanDoan;
    private String keHoachDieuTri;
}
