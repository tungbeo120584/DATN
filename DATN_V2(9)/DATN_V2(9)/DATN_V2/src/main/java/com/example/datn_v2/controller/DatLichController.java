package com.example.datn_v2.controller;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@Validated
public class DatLichController {

        @GetMapping({"/dat-lich-1"})
    public String home(@RequestParam(value = "ok", required = false) String ok,
                       @RequestParam(value = "err", required = false) String err,
                       Model model) {
        if (ok != null) model.addAttribute("ok", ok);
        if (err != null) model.addAttribute("err", err);
        return "datlich/index";
    }

    @PostMapping("/dat-lich-nhanh")
    public String quickBook(
            @RequestParam("phone")
            @Pattern(regexp = "\\d{10}", message = "Số điện thoại phải đủ 10 chữ số")
            String phone
    ) {
        return "redirect:/dat-lich?phone=" + phone;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public String handleInvalidPhone(RedirectAttributes ra) {
        ra.addAttribute("err", "Bạn cần nhập đủ 10 số điện thoại trước khi đặt lịch.");
        return "redirect:/dat-lich-1#quick-book";
    }
}
