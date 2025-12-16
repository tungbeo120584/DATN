package com.example.datn_v2.controller;

import com.example.datn_v2.dto.DieuTriRequest;
import com.example.datn_v2.entity.ChiTietDieuTri;
import com.example.datn_v2.repository.DichVuRepository;
import com.example.datn_v2.repository.KhachHangRepository;
import com.example.datn_v2.repository.NhanSuRepository;
import com.example.datn_v2.service.DieuTriService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/dieu-tri")
@RequiredArgsConstructor
public class DieuTriController {

    private final DieuTriService service;
    private final KhachHangRepository khRepo;
    private final NhanSuRepository nsRepo;
    private final DichVuRepository dvRepo;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(required = false) Integer khId,
                       @RequestParam(required = false) String q,
                       Model model) {

        if (khId == null) {
            Pageable pg = PageRequest.of(page, 10, Sort.by("hoTen").ascending());
            Page<?> khachHangPage = (q == null || q.isBlank())
                    ? khRepo.findAll(pg)
                    : khRepo.findByHoTenContainingIgnoreCaseOrSoDienThoaiContainingIgnoreCase(q.trim(), q.trim(), pg);

            model.addAttribute("q", q);
            model.addAttribute("pageData", khachHangPage);
            return "dieutri/choose";
        }

        Pageable pageable = PageRequest.of(
                page, 10,
                Sort.by(Sort.Order.desc("ngayDieuTri"), Sort.Order.desc("id"))
        );

        Page<ChiTietDieuTri> pageData = service.listByKhachHang(khId, pageable);
        var tong = service.summaryByKhachHang(khId);

        model.addAttribute("pageData", pageData);
        model.addAttribute("khId", khId);
        model.addAttribute("tong", tong);
        model.addAttribute("khachHang", khRepo.findById(khId).orElse(null));
        return "dieutri/list";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Integer khId,
                          @RequestParam(required = false) String redirect,
                          Model model) {
        if (khId == null) return "redirect:/dieu-tri";

        DieuTriRequest form = new DieuTriRequest();
        form.setIdKhachHang(khId);

        model.addAttribute("khId", khId);
        model.addAttribute("redirect", redirect);
        model.addAttribute("form", form);
        model.addAttribute("bacSiList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
        model.addAttribute("troThuList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
        model.addAttribute("dichVuList", dvRepo.findAll(Sort.by("tenDichVu").ascending()));
        return "dieutri/_form :: form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") DieuTriRequest form,
                         BindingResult br,
                         @RequestParam(required = false) String redirect,
                         Model model) {
        Integer khId = form.getIdKhachHang();
        if (khId == null) return "redirect:/dieu-tri";

        if (br.hasErrors()) {
            model.addAttribute("khId", khId);
            model.addAttribute("redirect", redirect);
            model.addAttribute("bacSiList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
            model.addAttribute("troThuList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
            model.addAttribute("dichVuList", dvRepo.findAll(Sort.by("tenDichVu").ascending()));
            return "dieutri/_form :: form";
        }

        // Service sẽ tự ensure draft hóa đơn sau khi lưu điều trị
        service.create(form);

        if (redirect != null && !redirect.isBlank()) return "redirect:" + redirect;
        return "redirect:/dieu-tri?khId=" + khId;
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id,
                           @RequestParam(required = false) String redirect,
                           Model model) {
        ChiTietDieuTri dt = service.get(id);
        Integer khId = dt.getKhachHang().getId();

        DieuTriRequest form = DieuTriRequest.builder()
                .idKhachHang(khId)
                .idDichVu(dt.getDichVu().getId())
                .idBacSi(dt.getBacSi().getId())
                .idTroThu(dt.getTroThu() != null ? dt.getTroThu().getId() : null)
                .ngayDieuTri(dt.getNgayDieuTri())
                .rangSo(dt.getRangSo())
                .noiDung(dt.getNoiDung())
                .soLuong(dt.getSoLuong())
                .donGia(dt.getDonGia())
                .giamGia(dt.getGiamGia())
                .trangThai(dt.getTrangThai())
                .build();

        model.addAttribute("id", id);
        model.addAttribute("khId", khId);
        model.addAttribute("redirect", redirect);
        model.addAttribute("form", form);
        model.addAttribute("bacSiList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
        model.addAttribute("troThuList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
        model.addAttribute("dichVuList", dvRepo.findAll(Sort.by("tenDichVu").ascending()));
        return "dieutri/_form :: form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("form") DieuTriRequest form,
                         BindingResult br,
                         @RequestParam(required = false) String redirect,
                         Model model) {
        Integer khId = form.getIdKhachHang();
        if (khId == null) return "redirect:/dieu-tri";

        if (br.hasErrors()) {
            model.addAttribute("id", id);
            model.addAttribute("khId", khId);
            model.addAttribute("redirect", redirect);
            model.addAttribute("bacSiList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
            model.addAttribute("troThuList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
            model.addAttribute("dichVuList", dvRepo.findAll(Sort.by("tenDichVu").ascending()));
            return "dieutri/_form :: form";
        }
        service.update(id, form);
        if (redirect != null && !redirect.isBlank()) return "redirect:" + redirect;
        return "redirect:/dieu-tri?khId=" + khId;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id,
                         @RequestParam(required = false) String redirect,
                         @RequestParam(required = false) Integer khId) {
        service.delete(id);
        if (redirect != null && !redirect.isBlank()) return "redirect:" + redirect;
        return "redirect:/dieu-tri?khId=" + (khId != null ? khId : "");
    }
}
