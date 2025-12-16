package com.example.datn_v2.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class NhanSuDto {
    private Integer id;
    private String name;
    private String phone;
    private String email;
    private String role;
    private String status;           // "Đang làm" / "Tạm nghỉ"

    private LocalDate startDate;     // Ngày vào làm
    private BigDecimal baseSalary;   // Lương cơ bản
    private BigDecimal commission;   // % hoa hồng

    // Chuyên môn
    private String specialty;
    private Integer experienceYears;
    private List<String> certificates;
}
