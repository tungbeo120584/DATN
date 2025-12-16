package com.example.datn_v2.controller;

import com.example.datn_v2.entity.ChiTietDieuTri;
import com.example.datn_v2.entity.KhachHang;
import com.example.datn_v2.entity.LanKham;
import com.example.datn_v2.repository.KhachHangRepository;
import com.example.datn_v2.service.DieuTriService;
import com.example.datn_v2.service.LanKhamService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/kham-dieu-tri")
@RequiredArgsConstructor
public class KhamDieuTriController {

    private final KhachHangRepository khRepo;
    private final LanKhamService lanKhamService;
    private final DieuTriService dieuTriService;

    @GetMapping
    public String view(
            @RequestParam(name = "khId", required = false) Integer khId,
            @RequestParam(name = "pageKham", defaultValue = "0") int pageKham,
            @RequestParam(name = "pageDieuTri", defaultValue = "0") int pageDieuTri,
            @RequestParam(name = "q", required = false) String q,
            Model model) {

        // Nếu chưa chọn khách -> quay về list khách hàng
        if (khId == null) {
            return "redirect:/khach-hang";
        }

        // Lấy thông tin khách hàng
        KhachHang kh = khRepo.findById(khId).orElse(null);
        if (kh == null) {
            // id sai -> quay lại list KH
            return "redirect:/khach-hang";
        }

        // Panel Lần khám
        Pageable pgKham = PageRequest.of(
                pageKham,
                10,
                Sort.by(Sort.Order.desc("ngayKham"), Sort.Order.desc("id"))
        );
        Page<LanKham> lkPage = lanKhamService.listByKhachHang(khId, pgKham);

        // Panel Điều trị
        Pageable pgDt = PageRequest.of(
                pageDieuTri,
                10,
                Sort.by(Sort.Order.desc("ngayDieuTri"), Sort.Order.desc("id"))
        );
        Page<ChiTietDieuTri> dtPage = dieuTriService.listByKhachHang(khId, pgDt);
        var tong = dieuTriService.summaryByKhachHang(khId);

        model.addAttribute("kh", kh);

        model.addAttribute("lkPage", lkPage);
        model.addAttribute("pageKham", pageKham);

        model.addAttribute("dtPage", dtPage);
        model.addAttribute("pageDieuTri", pageDieuTri);
        model.addAttribute("tong", tong);

        return "khamdieutri/view";
    }

    /** Route tiện: /kham-dieu-tri/{khId} */
    @GetMapping("/{khId}")
    public String viewByPath(@PathVariable Integer khId,
                             @RequestParam(defaultValue = "0") int pageKham,
                             @RequestParam(defaultValue = "0") int pageDieuTri,
                             Model model) {
        return view(khId, pageKham, pageDieuTri, null, model);
    }
}
