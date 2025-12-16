package com.example.datn_v2.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;


@ControllerAdvice
public class AdviceController {
    @ModelAttribute("pageSize")
    public int pageSize() { return 25; }
}