package com.example.datn_v2.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OnlineBookingRequest {

    // Thông tin KH (tạo mới nếu chưa có theo SĐT)
    @NotBlank(message = "Vui lòng nhập họ tên")
    private String hoTen;

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "^[0-9]{8,15}$", message = "Số điện thoại không hợp lệ")
    private String soDienThoai;

    @Email(message = "Email không hợp lệ")
    private String email;

    // Nội dung/ghi chú
    private String noiDung;

    // Chọn dịch vụ & bác sĩ (bác sĩ có thể để trống)
    @NotNull(message = "Vui lòng chọn dịch vụ")
    private Integer idDichVu;

    private Integer idBacSi; // nullable

    // Ngày/giờ hẹn
    @NotNull(message = "Vui lòng chọn ngày")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate ngay;

    @NotNull(message = "Vui lòng chọn giờ bắt đầu")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime gioBatDau;

    // Thời lượng phút (default 30)
    @Min(10) @Max(240)
    private Integer thoiLuongPhut = 30;

    @AssertTrue(message = "Thời gian hẹn phải từ thời điểm hiện tại trở đi")
    public boolean isThoiGianHopLe() {
        if (ngay == null || gioBatDau == null) return true;
        LocalDateTime start = LocalDateTime.of(ngay, gioBatDau);
        return !start.isBefore(LocalDateTime.now());
    }
}
