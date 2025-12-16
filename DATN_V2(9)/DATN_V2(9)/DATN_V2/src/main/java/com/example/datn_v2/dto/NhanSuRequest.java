package com.example.datn_v2.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class NhanSuRequest {
    private Integer id;
    private String name;
    private String phone;
    private String email;
    private String role;
    private String status;

    private LocalDate startDate;
    private BigDecimal baseSalary;
    private BigDecimal commission;

    private String specialty;
    private Integer experienceYears;
    private List<String> certificates;
}
