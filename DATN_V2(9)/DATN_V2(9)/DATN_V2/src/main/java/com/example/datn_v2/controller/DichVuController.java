package com.example.datn_v2.controller;

import com.example.datn_v2.dto.DichVuRequest;
import com.example.datn_v2.entity.DichVu;
import com.example.datn_v2.repository.LoaiDichVuRepository;
import com.example.datn_v2.service.DichVuService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/dich-vu")
@RequiredArgsConstructor
public class DichVuController {

    private final DichVuService dichVuService;
    private final LoaiDichVuRepository loaiDichVuRepo;

    /** Danh sách + filter */
    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q,
                       @RequestParam(value = "loaiId", required = false) Integer loaiId,
                       @RequestParam(value = "trangThai", required = false) String trangThai,
                       @RequestParam(value = "page", defaultValue = "0") int page,
                       @RequestParam(value = "size", defaultValue = "10") int size,
                       Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("tenDichVu").ascending());
        Page<DichVu> pageData = dichVuService.search(q, loaiId, trangThai, pageable);

        model.addAttribute("page", pageData);
        model.addAttribute("q", q);
        model.addAttribute("loaiId", loaiId);
        model.addAttribute("trangThai", trangThai);

        model.addAttribute("loaiList",
                loaiDichVuRepo.findByIsActiveTrueOrderByThuTuAscTenLoaiDichVuAsc());

        return "dichvu/index";   // trỏ tới file HTML bạn đã chốt
    }

    /** Modal thêm mới dịch vụ */
    @GetMapping("/create")
    public String createModal(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new DichVuRequest());
        }
        model.addAttribute("loaiList",
                loaiDichVuRepo.findByIsActiveTrueOrderByThuTuAscTenLoaiDichVuAsc());
        return "dichvu/create :: modal";
    }

    /** Lưu thêm mới */
    @PostMapping
    public String create(@Valid @ModelAttribute("form") DichVuRequest req,
                         BindingResult br,
                         RedirectAttributes ra) {

        if (br.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.form", br);
            ra.addFlashAttribute("form", req);
            ra.addFlashAttribute("error", "Dữ liệu không hợp lệ");
            return "redirect:/dich-vu";
        }

        // tạm thời chưa có user login nên truyền null
        dichVuService.create(req, null);
        ra.addFlashAttribute("success", "Thêm dịch vụ thành công");
        return "redirect:/dich-vu";
    }

    /** Modal sửa dịch vụ */
    @GetMapping("/{id}/edit")
    public String editModal(@PathVariable Integer id, Model model) {
        DichVu dv = dichVuService.findById(id);

        if (!model.containsAttribute("form")) {
            DichVuRequest req = new DichVuRequest();
            req.setTenDichVu(dv.getTenDichVu());
            req.setDonGia(dv.getDonGia());
            req.setThoiLuongPhut(dv.getThoiLuongPhut());
            req.setTrangThai(dv.getTrangThai());
            req.setMoTaNgan(dv.getMoTaNgan());
            req.setMoTaChiTiet(dv.getMoTaChiTiet());
            req.setHienThiNhanh(dv.getHienThiNhanh());
            if (dv.getLoai() != null) {
                req.setLoaiId(dv.getLoai().getId());
            }
            model.addAttribute("form", req);
        }

        model.addAttribute("dichVu", dv);
        model.addAttribute("loaiList",
                loaiDichVuRepo.findByIsActiveTrueOrderByThuTuAscTenLoaiDichVuAsc());

        return "dichvu/edit :: modal";
    }

    /** Lưu chỉnh sửa */
    @PostMapping("/{id}")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("form") DichVuRequest req,
                         BindingResult br,
                         RedirectAttributes ra) {

        if (br.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.form", br);
            ra.addFlashAttribute("form", req);
            ra.addFlashAttribute("error", "Dữ liệu không hợp lệ");
            return "redirect:/dich-vu";
        }

        dichVuService.update(id, req, null);
        ra.addFlashAttribute("success", "Cập nhật dịch vụ thành công");
        return "redirect:/dich-vu";
    }

    /** Modal lịch sử giá */
    @GetMapping("/{id}/price-history")
    public String priceHistoryModal(@PathVariable Integer id, Model model) {
        DichVu dv = dichVuService.findById(id);
        model.addAttribute("dichVu", dv);
        model.addAttribute("items", dichVuService.getPriceHistory(id));
        return "dichvu/price-history :: modal";
    }

    /** Đổi trạng thái Hoạt động <-> Ngưng sử dụng */
    @PostMapping("/{id}/toggle-status")
    public String toggleStatus(@PathVariable Integer id,
                               @RequestParam(value = "redirect", required = false) String redirect,
                               RedirectAttributes ra) {

        dichVuService.toggleStatus(id);
        ra.addFlashAttribute("success", "Đã cập nhật trạng thái dịch vụ");

        String target = (redirect == null || redirect.isBlank()) ? "/dich-vu" : redirect;
        return "redirect:" + target;
    }
}
