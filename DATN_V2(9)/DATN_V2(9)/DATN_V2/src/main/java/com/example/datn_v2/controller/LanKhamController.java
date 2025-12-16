package com.example.datn_v2.controller;

import com.example.datn_v2.dto.LanKhamRequest;
import com.example.datn_v2.entity.KhachHang;
import com.example.datn_v2.entity.LanKham;
import com.example.datn_v2.repository.KhachHangRepository;
import com.example.datn_v2.repository.NhanSuRepository;
import com.example.datn_v2.service.LanKhamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/lan-kham")
@RequiredArgsConstructor
public class LanKhamController {

    private final LanKhamService service;
    private final KhachHangRepository khRepo;
    private final NhanSuRepository nsRepo;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, 10);
        var raw = service.list(pageable);
        var content = raw.getContent().stream().filter(Objects::nonNull).toList();
        long total = raw.getTotalElements() - (raw.getContent().size() - content.size());
        var pageData = new PageImpl<>(content, raw.getPageable(), Math.max(total, 0));
        model.addAttribute("pageData", pageData);
        return "lankham/list";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(name = "q", required = false) String q,
                          @RequestParam(name = "khId", required = false) Integer khId,
                          @RequestParam(name = "redirect", required = false) String redirect,
                          Model model) {
        LanKhamRequest form = new LanKhamRequest();
        if (khId != null) form.setIdKhachHang(khId);

        model.addAttribute("form", form);
        model.addAttribute("q", q);
        model.addAttribute("khId", khId);
        model.addAttribute("redirect", redirect);
        model.addAttribute("khachHangList", lookupKhachHang(q, khId));
        model.addAttribute("nhanSuList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
        return "lankham/_form :: form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") LanKhamRequest form,
                         BindingResult br, Model model,
                         @RequestParam(name = "q", required = false) String q,
                         @RequestParam(name = "khId", required = false) Integer khId,
                         @RequestParam(name = "redirect", required = false) String redirect) {

        if (br.hasErrors()) {
            model.addAttribute("q", q);
            model.addAttribute("khId", khId);
            model.addAttribute("redirect", redirect);
            model.addAttribute("khachHangList", lookupKhachHang(q, khId));
            model.addAttribute("nhanSuList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
            return "lankham/_form :: form";
        }
        service.create(form);
        if (redirect != null && !redirect.isBlank()) return "redirect:" + redirect;
        return "redirect:/lan-kham";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id,
                           @RequestParam(name = "q", required = false) String q,
                           @RequestParam(name = "khId", required = false) Integer khId,
                           @RequestParam(name = "redirect", required = false) String redirect,
                           Model model) {

        LanKham lk = service.get(id);
        var form = new LanKhamRequest(
                lk.getNgayKham(),
                lk.getKhachHang().getId(),
                lk.getNhanSu().getId(),
                lk.getNoiDungKham(),
                lk.getChanDoan(),
                lk.getKeHoachDieuTri()
        );

        model.addAttribute("id", id);
        model.addAttribute("form", form);
        model.addAttribute("q", q);
        model.addAttribute("khId", khId != null ? khId : form.getIdKhachHang());
        model.addAttribute("redirect", redirect);
        model.addAttribute("khachHangList",
                lookupKhachHang(q, khId != null ? khId : form.getIdKhachHang()));
        model.addAttribute("nhanSuList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
        return "lankham/_form :: form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("form") LanKhamRequest form,
                         BindingResult br, Model model,
                         @RequestParam(name = "q", required = false) String q,
                         @RequestParam(name = "khId", required = false) Integer khId,
                         @RequestParam(name = "redirect", required = false) String redirect) {

        if (br.hasErrors()) {
            model.addAttribute("id", id);
            model.addAttribute("q", q);
            model.addAttribute("khId", khId);
            model.addAttribute("redirect", redirect);
            model.addAttribute("khachHangList",
                    lookupKhachHang(q, khId != null ? khId : form.getIdKhachHang()));
            model.addAttribute("nhanSuList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
            return "lankham/_form :: form";
        }
        service.update(id, form);
        if (redirect != null && !redirect.isBlank()) return "redirect:" + redirect;
        return "redirect:/lan-kham";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id,
                         @RequestParam(name = "redirect", required = false) String redirect) {
        service.delete(id);
        if (redirect != null && !redirect.isBlank()) return "redirect:" + redirect;
        return "redirect:/lan-kham";
    }

    private List<KhachHang> lookupKhachHang(String q, Integer khId) {
        if (khId != null) {
            return khRepo.findById(khId).map(List::of).orElseGet(List::of);
        }
        if (q == null || q.isBlank()) {
            return khRepo.findAll(Sort.by(Sort.Direction.ASC, "hoTen"));
        }
        return khRepo
                .findByHoTenContainingIgnoreCaseOrSoDienThoaiContainingIgnoreCase(
                        q.trim(), q.trim(), PageRequest.of(0, 50, Sort.by(Sort.Direction.ASC, "hoTen"))
                )
                .getContent();
    }
}
