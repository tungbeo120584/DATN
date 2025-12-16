package com.example.datn_v2.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LichHenFilter {
    private String keyword; // tên KH / điện thoại
    private String trangThai; // Chờ xác nhận / Đã xác nhận / ...
}
