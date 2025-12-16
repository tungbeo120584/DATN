// src/main/java/com/example/datn_v2/controller/HomeController.java
package com.example.datn_v2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class HomeController {

    @GetMapping("/home")
    public String home(Model model) {
        // Sau này bạn có thể truyền số liệu thật từ DB
        model.addAttribute("today", LocalDate.now());
        return "home/index"; // tương ứng templates/home/index.html
    }
}
