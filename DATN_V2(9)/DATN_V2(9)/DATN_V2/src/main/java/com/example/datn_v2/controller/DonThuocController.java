// src/main/java/com/example/datn_v2/controller/DonThuocController.java
package com.example.datn_v2.controller;

import com.example.datn_v2.entity.*;
import com.example.datn_v2.repository.*;
import com.example.datn_v2.service.DonThuocService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/don-thuoc")
@RequiredArgsConstructor
public class DonThuocController {

    private final KhachHangRepository khRepo;
    private final DonThuocService donThuocService;
    private final ChiTietDonThuocRepository ctRepo;
    private final NhanSuRepository nsRepo;
    private final ThuocRepository thuocRepo;
    private final LoaiThuocRepository loaiThuocRepo;

    /** DANH SÁCH ĐƠN THUỐC THEO KHÁCH HÀNG */
    @GetMapping("/{khId}")
    public String list(@PathVariable Integer khId, Model model) {

        KhachHang kh = khRepo.findById(khId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"));

        List<DonThuoc> donList = donThuocService.findByKhachHang(khId);

        // TÍNH TỔNG TIỀN CHO TỪNG ĐƠN
        Map<Integer, BigDecimal> tongTienMap = new HashMap<>();
        for (DonThuoc d : donList) {
            BigDecimal tong = ctRepo.tinhTongTienDon(d.getId());
            if (tong == null) tong = BigDecimal.ZERO;
            tongTienMap.put(d.getId(), tong);
        }

        model.addAttribute("kh", kh);
        model.addAttribute("tab", "don-thuoc");
        model.addAttribute("donThuocList", donList);
        model.addAttribute("tongTienMap", tongTienMap);

        return "customers/detail-don-thuoc";
    }

    /** MÀN TẠO ĐƠN THUỐC */
    @GetMapping("/{khId}/create")
    public String create(@PathVariable Integer khId, Model model) {

        KhachHang kh = khRepo.findById(khId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"));

        DonThuoc don = new DonThuoc();
        don.setKhachHang(kh);
        don.setNgayKeDon(LocalDate.now());

        model.addAttribute("kh", kh);
        model.addAttribute("tab", "don-thuoc");
        model.addAttribute("don", don);
        model.addAttribute("ctList", Collections.emptyList());
        model.addAttribute("bacSiList",
                nsRepo.findByVaiTroAndIsActiveTrueOrderByHoTenAsc("Bác sĩ"));
        model.addAttribute("loaiThuocList", loaiThuocRepo.findAll());

        return "donthuoc/form";
    }

    /** LƯU ĐƠN THUỐC (THÊM / SỬA) */
    @PostMapping("/{khId}/save")
    public String save(
            @PathVariable Integer khId,
            @ModelAttribute("don") DonThuoc don,
            @RequestParam("bacSiId") Integer bacSiId,
            @RequestParam(required = false, name = "thuocIds") List<Integer> thuocIds,
            @RequestParam(required = false, name = "soLuongs") List<Integer> soLuongs,
            @RequestParam(required = false, name = "lieuDungs") List<String> lieuDungs) {

        KhachHang kh = khRepo.findById(khId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"));

        NhanSu bs = nsRepo.findById(bacSiId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy bác sĩ"));

        don.setKhachHang(kh);
        don.setBacSi(bs);

        // ====== XỬ LÝ NGÀY KÊ + NGÀY TẠO ======
        if (don.getNgayKeDon() == null) {
            don.setNgayKeDon(LocalDate.now());
        }

        if (don.getId() == null) {
            // THÊM MỚI: set NgayTao = now
            don.setNgayTao(LocalDateTime.now());
        } else {
            // SỬA: giữ nguyên NgayTao cũ trong DB
            DonThuoc old = donThuocService.findById(don.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Không tìm thấy đơn thuốc để cập nhật"));
            don.setNgayTao(old.getNgayTao());
        }
        // =====================================

        // Lưu header đơn
        DonThuoc saved = donThuocService.save(don);

        // xoá chi tiết cũ
        List<ChiTietDonThuoc> oldCt = ctRepo.findByDonThuoc_Id(saved.getId());
        ctRepo.deleteAll(oldCt);

        // thêm lại chi tiết mới
        if (thuocIds != null) {
            for (int i = 0; i < thuocIds.size(); i++) {
                Integer tId = thuocIds.get(i);
                Thuoc t = thuocRepo.findById(tId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Không tìm thấy thuốc"));

                ChiTietDonThuoc ct = new ChiTietDonThuoc();
                ChiTietDonThuocId id = new ChiTietDonThuocId();

                id.setDonThuocId(saved.getId());
                id.setThuocId(tId);

                ct.setId(id);
                ct.setDonThuoc(saved);
                ct.setThuoc(t);
                ct.setSoLuong(soLuongs.get(i));
                ct.setLieuDung(lieuDungs.get(i));

                ctRepo.save(ct);
            }
        }

        return "redirect:/don-thuoc/" + khId;
    }

    /** MÀN SỬA ĐƠN THUỐC */
    @GetMapping("/{khId}/{donId}/edit")
    public String edit(@PathVariable Integer khId, @PathVariable Integer donId, Model model) {

        KhachHang kh = khRepo.findById(khId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"));

        DonThuoc don = donThuocService.findById(donId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn thuốc"));

        List<ChiTietDonThuoc> ctList = ctRepo.findByDonThuoc_Id(donId);

        model.addAttribute("kh", kh);
        model.addAttribute("tab", "don-thuoc");
        model.addAttribute("don", don);
        model.addAttribute("ctList", ctList);
        model.addAttribute("bacSiList",
                nsRepo.findByVaiTroAndIsActiveTrueOrderByHoTenAsc("Bác sĩ"));
        model.addAttribute("loaiThuocList", loaiThuocRepo.findAll());

        return "donthuoc/form";
    }

    /** XÓA ĐƠN THUỐC */
    @PostMapping("/{khId}/{donId}/delete")
    public String delete(@PathVariable Integer khId, @PathVariable Integer donId) {

        // Xoá chi tiết
        List<ChiTietDonThuoc> ct = ctRepo.findByDonThuoc_Id(donId);
        ctRepo.deleteAll(ct);

        // Xoá header đơn
        donThuocService.delete(donId);

        return "redirect:/don-thuoc/" + khId;
    }

    /** CHI TIẾT ĐƠN THUỐC */
    @GetMapping("/{khId}/{donId}")
    public String detail(@PathVariable Integer khId, @PathVariable Integer donId, Model model) {

        KhachHang kh = khRepo.findById(khId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"));

        DonThuoc don = donThuocService.findById(donId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn thuốc"));

        List<ChiTietDonThuoc> ctList = ctRepo.findByDonThuoc_Id(donId);

        BigDecimal tongTien = ctRepo.tinhTongTienDon(donId);
        if (tongTien == null) tongTien = BigDecimal.ZERO;

        model.addAttribute("kh", kh);
        model.addAttribute("tab", "don-thuoc");
        model.addAttribute("don", don);
        model.addAttribute("ctList", ctList);
        model.addAttribute("tongTien", tongTien);

        return "donthuoc/detail";
    }

    /** DÙNG CHO LINK TỪ HÓA ĐƠN: /don-thuoc/view/{id} */
    @GetMapping("/view/{id}")
    public String viewDonThuocFromHoaDon(@PathVariable("id") Integer donThuocId) {

        DonThuoc dt = donThuocService.findById(donThuocId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn thuốc"));

        Integer khId = dt.getKhachHang().getId();

        // Chuyển sang màn chi tiết đơn thuốc của đúng khách
        return "redirect:/don-thuoc/" + khId + "/" + donThuocId;
    }
}
