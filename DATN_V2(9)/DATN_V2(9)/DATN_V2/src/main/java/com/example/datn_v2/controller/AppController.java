package com.example.datn_v2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AppController {

    // Trang shell có menu cố định
    @GetMapping("/app")
    public String appShell() {
        return "app/shell";
    }
}
