package com.example.datn_v2.controller;

import com.example.datn_v2.entity.VatTu;
import com.example.datn_v2.service.VatTuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/vattu")
@RequiredArgsConstructor
public class VatTuController {

    private final VatTuService vatTuService;

    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q, Model model) {
        model.addAttribute("list", vatTuService.findAll(q));
        model.addAttribute("keyword", q == null ? "" : q);
        model.addAttribute("form", new VatTu());
        return "vattu/vattu-import";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute("form") VatTu form, BindingResult br, Model model) {
        if (br.hasErrors()) {
            model.addAttribute("list", vatTuService.findAll(null));
            return "vattu/vattu-import";
        }
        vatTuService.create(form);
        return "redirect:/vattu";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable Integer id, @ModelAttribute("form") VatTu form) {
        vatTuService.update(id, form);
        return "redirect:/vattu";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        vatTuService.delete(id);
        return "redirect:/vattu";
    }


    @GetMapping("/nhap")
    public String nhapView(Model model) {
        model.addAttribute("list", vatTuService.findAll(null));
        return "vattu/vattu-import";
    }

    @PostMapping("/nhap")
    public String nhapAction(@RequestParam("idVatTu") Integer idVatTu,
                             @RequestParam("soLuongNhap") Integer soLuongNhap,
                             @RequestParam(value="ghiChu", required = false) String ghiChu,
                             Model model) {
        try {
            vatTuService.nhapKho(idVatTu, soLuongNhap == null ? 0 : soLuongNhap, ghiChu);
            model.addAttribute("success", "Nhập kho thành công!");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        model.addAttribute("list", vatTuService.findAll(null));
        return "vattu/vattu-import";
    }


    @GetMapping("/xuat")
    public String xuatView(Model model) {
        model.addAttribute("list", vatTuService.findAll(null));
        return "vattu/vattu-export";
    }

    @PostMapping("/xuat")
    public String xuatAction(@RequestParam("idVatTu") Integer idVatTu,
                             @RequestParam("soLuongXuat") Integer soLuongXuat,
                             @RequestParam(value="lyDo", required = false) String lyDo,
                             Model model) {
        try {
            vatTuService.xuatKho(idVatTu, soLuongXuat == null ? 0 : soLuongXuat, lyDo);
            model.addAttribute("success", "Xuất kho thành công!");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        model.addAttribute("list", vatTuService.findAll(null));
        return "vattu/vattu-export";
    }

    @GetMapping("/them-danh-sach")
    public String bulkAddPage() {
        return "vattu/vattu-bulk-add";
    }

    // Nhận form tạo hàng loạt
    @PostMapping("/bulk-create")
    public String bulkCreate(
            @RequestParam("maVatTu[]") List<String> maVatTus,
            @RequestParam("tenVatTu[]") List<String> tenVatTus,
            @RequestParam("donViTinh[]") List<String> donViTinhs,
            @RequestParam(value = "nhaCungCap[]", required = false) List<String> nhaCungCaps,
            @RequestParam(value = "soLuongTon[]", required = false) List<Integer> soLuongTons,
            RedirectAttributes ra
    ) {
        int n = maVatTus != null ? maVatTus.size() : 0;
        int created = 0;
        for (int i = 0; i < n; i++) {
            String ma  = safeGet(maVatTus, i);
            String ten = safeGet(tenVatTus, i);
            String dvt = safeGet(donViTinhs, i);
            String ncc = safeGet(nhaCungCaps, i);
            Integer ton = safeGet(soLuongTons, i);

            if (isBlank(ma) || isBlank(ten) || isBlank(dvt)) continue;

            try {
                VatTu vt = VatTu.builder()
                        .maVatTu(ma.trim())
                        .tenVatTu(ten.trim())
                        .donViTinh(dvt.trim())
                        .nhaCungCap(isBlank(ncc) ? null : ncc.trim())
                        .soLuongTon(ton == null ? 0 : Math.max(0, ton))
                        .build();
                vatTuService.create(vt);
                created++;
            } catch (Exception ignore) {
                // có thể log lỗi trùng mã tại đây nếu cần
            }
        }
        ra.addFlashAttribute("success", "Đã tạo " + created + " vật tư mới.");
        return "redirect:/vattu/them-danh-sach"; // PRG
    }

    /* ===================== Helpers ===================== */
    private static <T> T safeGet(List<T> list, int idx) {
        if (list == null || idx < 0 || idx >= list.size()) return null;
        return list.get(idx);
    }
    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
