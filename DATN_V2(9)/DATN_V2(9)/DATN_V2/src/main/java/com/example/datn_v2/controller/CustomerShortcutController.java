// src/main/java/com/example/datn_v2/controller/CustomerShortcutController.java
package com.example.datn_v2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class CustomerShortcutController {

    /** Điều hướng tab "Thanh toán" của trang khách về trang thanh toán theo khách */
    @GetMapping("/khach-hang/{id}/thanh-toan")
    public String shortcutThanhToan(@PathVariable Integer id) {
        return "redirect:/thanh-toan?khId=" + id;
    }

    /** Điều hướng nhanh tới tab "Lịch hẹn" của khách hàng */
    @GetMapping("/khach-hang/{id}/lich-hen")
    public String shortcutLichHen(@PathVariable Integer id) {
        return "redirect:/khach-hang/" + id + "?tab=appointments";
    }
}
