package com.example.datn_v2.controller;

import com.example.datn_v2.dto.ThuocRequest;
import com.example.datn_v2.entity.Thuoc;
import com.example.datn_v2.repository.LoaiThuocRepository;
import com.example.datn_v2.service.ThuocService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/thuoc")
@RequiredArgsConstructor
public class ThuocController {

    private final ThuocService thuocService;
    private final LoaiThuocRepository loaiThuocRepo;

    /** Trang danh sách thuốc */
    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q,
                       @RequestParam(value = "page", defaultValue = "0") int page,
                       @RequestParam(value = "size", defaultValue = "10") int size,
                       Model model) {

        Page<Thuoc> pageData = thuocService.search(
                q,
                PageRequest.of(page, size, Sort.by("tenThuoc").ascending())
        );

        model.addAttribute("q", q);
        model.addAttribute("pageData", pageData);
        model.addAttribute("size", size); // đưa size xuống view
        return "thuoc/list";
    }

    /** Form thêm mới */
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        ThuocRequest req = new ThuocRequest();
        req.setSoLuongTon(0);
        model.addAttribute("thuocReq", req);
        model.addAttribute("loaiThuocList", loaiThuocRepo.findAllByOrderByTenLoaiThuocAsc());
        model.addAttribute("formTitle", "Thêm thuốc mới");
        model.addAttribute("actionUrl", "/thuoc/create");
        return "thuoc/form";
    }

    /** Xử lý thêm mới */
    @PostMapping("/create")
    public String handleCreate(@Valid @ModelAttribute("thuocReq") ThuocRequest req,
                               BindingResult bindingResult,
                               Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("loaiThuocList", loaiThuocRepo.findAllByOrderByTenLoaiThuocAsc());
            model.addAttribute("formTitle", "Thêm thuốc mới");
            model.addAttribute("actionUrl", "/thuoc/create");
            return "thuoc/form";
        }

        try {
            thuocService.create(req);
        } catch (DataIntegrityViolationException ex) {
            bindingResult.rejectValue("maThuoc", "duplicate", ex.getMessage());
            model.addAttribute("loaiThuocList", loaiThuocRepo.findAllByOrderByTenLoaiThuocAsc());
            model.addAttribute("formTitle", "Thêm thuốc mới");
            model.addAttribute("actionUrl", "/thuoc/create");
            return "thuoc/form";
        }

        return "redirect:/thuoc";
    }

    /** Form sửa */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Integer id, Model model) {
        Thuoc thuoc = thuocService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy thuốc"));

        ThuocRequest req = new ThuocRequest();
        req.setId(thuoc.getId());
        req.setMaThuoc(thuoc.getMaThuoc());
        req.setTenThuoc(thuoc.getTenThuoc());
        req.setIdLoaiThuoc(thuoc.getLoaiThuoc().getId());
        req.setSoLuongTon(thuoc.getSoLuongTon());
        req.setDonViTinh(thuoc.getDonViTinh());
        req.setGiaBan(thuoc.getGiaBan());
        req.setGhiChu(thuoc.getGhiChu());

        model.addAttribute("thuocReq", req);
        model.addAttribute("loaiThuocList", loaiThuocRepo.findAllByOrderByTenLoaiThuocAsc());
        model.addAttribute("formTitle", "Cập nhật thuốc");
        model.addAttribute("actionUrl", "/thuoc/" + id + "/edit");

        return "thuoc/form";
    }

    /** Xử lý sửa */
    @PostMapping("/{id}/edit")
    public String handleEdit(@PathVariable("id") Integer id,
                             @Valid @ModelAttribute("thuocReq") ThuocRequest req,
                             BindingResult bindingResult,
                             Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("loaiThuocList", loaiThuocRepo.findAllByOrderByTenLoaiThuocAsc());
            model.addAttribute("formTitle", "Cập nhật thuốc");
            model.addAttribute("actionUrl", "/thuoc/" + id + "/edit");
            return "thuoc/form";
        }

        try {
            thuocService.update(id, req);
        } catch (DataIntegrityViolationException ex) {
            bindingResult.rejectValue("maThuoc", "duplicate", ex.getMessage());
            model.addAttribute("loaiThuocList", loaiThuocRepo.findAllByOrderByTenLoaiThuocAsc());
            model.addAttribute("formTitle", "Cập nhật thuốc");
            model.addAttribute("actionUrl", "/thuoc/" + id + "/edit");
            return "thuoc/form";
        }

        return "redirect:/thuoc";
    }

    /** Xóa */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Integer id) {
        thuocService.delete(id);
        return "redirect:/thuoc";
    }
}
