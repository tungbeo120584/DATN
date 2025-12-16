// src/main/java/com/example/datn_v2/controller/AuthController.java
package com.example.datn_v2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login"; // tương ứng với templates/auth/login.html
    }

    @GetMapping("/403")
    public String accessDenied() {
        return "error/403"; // templates/error/403.html
    }
}
