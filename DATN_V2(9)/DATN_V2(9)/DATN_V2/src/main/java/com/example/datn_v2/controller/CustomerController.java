// src/main/java/com/example/datn_v2/controller/CustomerController.java
package com.example.datn_v2.controller;

import com.example.datn_v2.dto.KhachHangRequest;
import com.example.datn_v2.entity.ChiTietDieuTri;
import com.example.datn_v2.entity.KhachHang;
import com.example.datn_v2.entity.LanKham;
import com.example.datn_v2.entity.HoaDon;
import com.example.datn_v2.repository.ChiTietDieuTriRepository;
import com.example.datn_v2.repository.HoaDonRepository;
import com.example.datn_v2.repository.LichHenRepository;
import com.example.datn_v2.repository.NhanSuRepository;
import com.example.datn_v2.service.DieuTriService;
import com.example.datn_v2.service.KhachHangService;
import com.example.datn_v2.service.LanKhamService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/khach-hang")
public class CustomerController {

    private final KhachHangService service;
    private final NhanSuRepository nsRepo;
    private final LichHenRepository lichHenRepo;
    private final ChiTietDieuTriRepository dieuTriRepo;
    private final DieuTriService dieuTriService;
    private final LanKhamService lanKhamService;
    private final HoaDonRepository hoaDonRepo;      // NEW: dùng hóa đơn thay cho phiếu thu

    public CustomerController(KhachHangService service,
                              NhanSuRepository nsRepo,
                              LichHenRepository lichHenRepo,
                              ChiTietDieuTriRepository dieuTriRepo,
                              DieuTriService dieuTriService,
                              LanKhamService lanKhamService,
                              HoaDonRepository hoaDonRepo) {
        this.service = service;
        this.nsRepo = nsRepo;
        this.lichHenRepo = lichHenRepo;
        this.dieuTriRepo = dieuTriRepo;
        this.dieuTriService = dieuTriService;
        this.lanKhamService = lanKhamService;
        this.hoaDonRepo = hoaDonRepo;
    }

    // ---------- DANH SÁCH KHÁCH HÀNG ----------
    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q,
                       @RequestParam(value = "page", defaultValue = "0") int page,
                       Model model) {
        Page<KhachHang> pageData = service.search(q, PageRequest.of(page, 25));
        model.addAttribute("q", q);
        model.addAttribute("pageData", pageData);
        model.addAttribute("nhanSuList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
        model.addAttribute("kh", null);
        return "customers/list";
    }

    // ---------- FORM (HTML) ----------
    @GetMapping("/new")
    public String addForm(@ModelAttribute("req") KhachHangRequest req, Model model) {
        model.addAttribute("req", new KhachHangRequest());
        model.addAttribute("nhanSuList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
        return "customers/add :: modalForm";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        KhachHang kh = service.findById(id).orElseThrow();
        KhachHangRequest req = new KhachHangRequest();
        req.setHoTen(kh.getHoTen());
        req.setSoDienThoai(kh.getSoDienThoai());
        req.setGioiTinh(kh.getGioiTinh());
        req.setNgaySinh(kh.getNgaySinh());
        req.setDiaChi(kh.getDiaChi());
        req.setNgheNghiep(kh.getNgheNghiep());
        req.setEmail(kh.getEmail());
        req.setCccd(kh.getCccd());
        req.setTienSuBenh(kh.getTienSuBenh());
        req.setGhiChu(kh.getGhiChu());
        if (kh.getNhanSuTao() != null) req.setIdNhanSuTao(kh.getNhanSuTao().getId());

        model.addAttribute("id", id);
        model.addAttribute("req", req);
        model.addAttribute("nhanSuList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
        return "customers/edit :: modalForm";
    }

    // ---------- API (AJAX) ----------
    @PostMapping
    public ResponseEntity<?> create(@Valid @ModelAttribute("req") KhachHangRequest req, BindingResult br) {
        if (br.hasErrors()) return ResponseEntity.badRequest().body(br.getAllErrors());
        try {
            var saved = service.create(req);
            return ResponseEntity.ok(saved.getId());
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(409).body("Số điện thoại đã tồn tại");
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id,
                                    @Valid @ModelAttribute("req") KhachHangRequest req, BindingResult br) {
        if (br.hasErrors()) return ResponseEntity.badRequest().body(br.getAllErrors());
        try {
            service.update(id, req);
            return ResponseEntity.ok().build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(409).body("Số điện thoại đã tồn tại");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAjax(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/delete")
    public String deletePost(@PathVariable Integer id,
                             @RequestParam(value = "q", required = false) String q,
                             @RequestParam(value = "page", defaultValue = "0") int page) {
        service.delete(id);
        return "redirect:/khach-hang?page=" + page + (q != null ? "&q=" + q : "");
    }

    // ---------- CHI TIẾT KHÁCH HÀNG + CÁC TAB ----------
    @GetMapping("/{id}")
    public String detail(@PathVariable Integer id,
                         @RequestParam(value = "tab", defaultValue = "overview") String tab,
                         @RequestParam(value = "apptPage", defaultValue = "0") int apptPage,
                         @RequestParam(value = "pageKham", defaultValue = "0") int pageKham,
                         @RequestParam(value = "pageDieuTri", defaultValue = "0") int pageDieuTri,
                         Model model) {

        KhachHang kh = service.findById(id).orElseThrow();
        model.addAttribute("kh", kh);
        model.addAttribute("tab", tab);

        // ----- THÔNG TIN CHUNG -----
        if ("general".equalsIgnoreCase(tab)) {
            return "customers/detail-general";
        }

        // ----- LỊCH HẸN -----
        if ("appointments".equalsIgnoreCase(tab)) {
            Pageable apptPg = PageRequest.of(apptPage, 10,
                    Sort.by(Sort.Order.desc("thoiGianBatDau")));
            Page<?> appointmentsPage =
                    lichHenRepo.findByIdKhachHangOrderByThoiGianBatDauDesc(id, apptPg);

            model.addAttribute("appointmentsPage", appointmentsPage);
            model.addAttribute("fromDate", null);
            model.addAttribute("toDate", null);
            model.addAttribute("apptPage", apptPage);

            return "customers/detail-appointments";
        }

        // ----- KHÁM & ĐIỀU TRỊ -----
        if ("dieu-tri".equalsIgnoreCase(tab)) {

            // Khám & chẩn đoán
            Pageable khamPg = PageRequest.of(
                    pageKham, 10,
                    Sort.by(Sort.Order.desc("ngayKham"), Sort.Order.desc("id"))
            );
            Page<LanKham> lkPage = lanKhamService.listByKhachHang(id, khamPg);

            // Điều trị
            Pageable dieuTriPg = PageRequest.of(
                    pageDieuTri, 10,
                    Sort.by(Sort.Order.desc("ngayDieuTri"), Sort.Order.desc("id"))
            );
            Page<ChiTietDieuTri> dtPage = dieuTriService.listByKhachHang(id, dieuTriPg);
            var tongDT = dieuTriService.summaryByKhachHang(id);

            model.addAttribute("lkPage", lkPage);
            model.addAttribute("pageKham", pageKham);
            model.addAttribute("dtPage", dtPage);
            model.addAttribute("pageDieuTri", pageDieuTri);
            model.addAttribute("tong", tongDT);

            return "customers/detail-dieu-tri";
        }

        // ----- MẶC ĐỊNH: TỔNG QUAN -----
        var tong = dieuTriRepo.tongHop(id);

        // Tổng chi phí điều trị (không quan tâm giảm giá / công nợ ở đây)
        BigDecimal tongChiPhi = tong != null ? nz(tong.getTongDieuTri()) : BigDecimal.ZERO;

        // Tổng tiền đã thanh toán qua HÓA ĐƠN (trạng thái "Đã thanh toán")
        BigDecimal daThanhToan = nz(
                hoaDonRepo.tongDaThanhToan(id, "Đã thanh toán")
        );

        // Chênh lệch: nếu hệ thống chuẩn thì = 0 (vì phòng khám tư không cho nợ)
        BigDecimal chenhLech = tongChiPhi.subtract(daThanhToan);

        // Điều trị gần nhất + tổng số lần điều trị
        var dieuTriGanNhat   = dieuTriRepo.findByIdKhachHangOrderByNgayDieuTriDesc(id, PageRequest.of(0, 5));
        long tongLanDieuTri  = dieuTriRepo.countByIdKhachHang(id);

        // Lịch hẹn
        long lichHenSapToi   = lichHenRepo.countByIdKhachHangAndThoiGianBatDauAfter(id, LocalDateTime.now());
        var lichHenGanNhat   = lichHenRepo.findByIdKhachHangOrderByThoiGianBatDauDesc(id, PageRequest.of(0, 5));

        // Hóa đơn đã thanh toán gần đây (5 cái mới nhất)
        Pageable hdPg = PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "ngayLap"));
        Page<HoaDon> hoaDonGanDay = hoaDonRepo.findByKhachHangAndTrangThai(kh, "Đã thanh toán", hdPg);

        // --- Gán model cho phần Tổng quan / Biểu mẫu ---
        model.addAttribute("tongChiPhi", tongChiPhi);
        model.addAttribute("daThanhToan", daThanhToan);
        model.addAttribute("chenhLechThanhToan", chenhLech); // dùng để show warning nếu != 0

        model.addAttribute("hoaDonGanDay", hoaDonGanDay.getContent());

        model.addAttribute("lichHenSapToi", lichHenSapToi);
        model.addAttribute("lichHenGanNhat", lichHenGanNhat);

        model.addAttribute("tongLanDieuTri", tongLanDieuTri);
        model.addAttribute("dieuTriGanNhat", dieuTriGanNhat);

        return "customers/detail-overview";
    }

    private static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
