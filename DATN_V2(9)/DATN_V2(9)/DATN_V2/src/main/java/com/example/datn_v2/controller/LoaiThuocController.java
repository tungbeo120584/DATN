
package com.example.datn_v2.controller;

import com.example.datn_v2.entity.LoaiThuoc;
import com.example.datn_v2.repository.LoaiThuocRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/loai-thuoc")
@RequiredArgsConstructor
public class LoaiThuocController {

    private final LoaiThuocRepository loaiThuocRepo;

    /** Danh sách loại thuốc + tìm kiếm + phân trang */
    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q,
                       @RequestParam(value = "page", defaultValue = "0") int page,
                       @RequestParam(value = "size", defaultValue = "10") int size,
                       Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("tenLoaiThuoc").ascending());

        Page<LoaiThuoc> pageData;
        if (q == null || q.trim().isEmpty()) {
            pageData = loaiThuocRepo.findAll(pageable);
        } else {
            pageData = loaiThuocRepo.findByTenLoaiThuocContainingIgnoreCase(q.trim(), pageable);

        }

        model.addAttribute("q", q);
        model.addAttribute("size", size);
        model.addAttribute("pageData", pageData);

        return "loaithuoc/list";
    }

    /** Form thêm loại thuốc */
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        LoaiThuoc lt = new LoaiThuoc();
        model.addAttribute("lt", lt);
        model.addAttribute("formTitle", "Thêm loại thuốc");
        model.addAttribute("actionUrl", "/loai-thuoc/create");
        return "loaithuoc/form";
    }

    /** Xử lý thêm mới */
    @PostMapping("/create")
    public String handleCreate(@ModelAttribute("lt") LoaiThuoc lt,
                               Model model) {
        try {
            loaiThuocRepo.save(lt);
            return "redirect:/loai-thuoc";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("formTitle", "Thêm loại thuốc");
            model.addAttribute("actionUrl", "/loai-thuoc/create");
            model.addAttribute("error", "Tên loại thuốc đã tồn tại hoặc dữ liệu không hợp lệ");
            return "loaithuoc/form";
        }
    }

    /** Form sửa */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Integer id,
                               Model model) {

        LoaiThuoc lt = loaiThuocRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy loại thuốc"));

        model.addAttribute("lt", lt);
        model.addAttribute("formTitle", "Cập nhật loại thuốc");
        model.addAttribute("actionUrl", "/loai-thuoc/" + id + "/edit");

        return "loaithuoc/form";
    }

    /** Xử lý sửa */
    @PostMapping("/{id}/edit")
    public String handleEdit(@PathVariable("id") Integer id,
                             @ModelAttribute("lt") LoaiThuoc form,
                             Model model) {

        LoaiThuoc lt = loaiThuocRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy loại thuốc"));

        lt.setTenLoaiThuoc(form.getTenLoaiThuoc());

        try {
            loaiThuocRepo.save(lt);
            return "redirect:/loai-thuoc";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("formTitle", "Cập nhật loại thuốc");
            model.addAttribute("actionUrl", "/loai-thuoc/" + id + "/edit");
            model.addAttribute("error", "Tên loại thuốc đã tồn tại hoặc dữ liệu không hợp lệ");
            return "loaithuoc/form";
        }
    }

    /** Xóa */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Integer id) {
        loaiThuocRepo.deleteById(id);
        return "redirect:/loai-thuoc";
    }
}
