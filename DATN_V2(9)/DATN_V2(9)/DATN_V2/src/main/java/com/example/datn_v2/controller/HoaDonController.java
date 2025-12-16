package com.example.datn_v2.controller;

import com.example.datn_v2.entity.HoaDon;
import com.example.datn_v2.repository.HoaDonRepository;
import com.example.datn_v2.service.HoaDonService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Controller
@RequestMapping("/hoa-don")
@RequiredArgsConstructor
public class HoaDonController {

    private final HoaDonRepository hoaDonRepo;
    private final HoaDonService hoaDonService;

    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q,
                       @RequestParam(value = "status", required = false) String status,
                       @RequestParam(value = "hinhThuc", required = false) String hinhThuc,
                       @RequestParam(value = "from", required = false)
                       @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate from,
                       @RequestParam(value = "to", required = false)
                       @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate to,
                       @RequestParam(value = "page", defaultValue = "0") int page,
                       @RequestParam(value = "size", defaultValue = "10") int size,
                       Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "ngayLap"));

        Specification<HoaDon> spec = (root, cq, cb) -> cb.conjunction();

        // Tìm theo mã HĐ / tên KH / SĐT
        if (q != null && !q.isBlank()) {
            String kw = "%" + q.trim() + "%";
            spec = spec.and((root, cq, cb) -> cb.or(
                    cb.like(root.get("maHoaDon"), kw),
                    cb.like(root.get("khachHang").get("hoTen"), kw),
                    cb.like(root.get("khachHang").get("soDienThoai"), kw)
            ));
        }

        // Lọc trạng thái
        if (status != null && !status.isBlank()) {
            spec = spec.and((root, cq, cb) -> cb.equal(root.get("trangThai"), status));
        }

        // Lọc hình thức thanh toán
        if (hinhThuc != null && !hinhThuc.isBlank()) {
            spec = spec.and((root, cq, cb) -> cb.equal(root.get("hinhThucThanhToan"), hinhThuc));
        }

        // Lọc theo khoảng ngày lập
        if (from != null) {
            LocalDateTime fromDt = from.atStartOfDay();
            spec = spec.and((root, cq, cb) -> cb.greaterThanOrEqualTo(root.get("ngayLap"), fromDt));
        }
        if (to != null) {
            LocalDateTime toDt = to.atTime(LocalTime.MAX);
            spec = spec.and((root, cq, cb) -> cb.lessThanOrEqualTo(root.get("ngayLap"), toDt));
        }

        Page<HoaDon> pageData = hoaDonRepo.findAll(spec, pageable);

        model.addAttribute("pageData", pageData);
        model.addAttribute("q", q);
        model.addAttribute("status", status);
        model.addAttribute("hinhThuc", hinhThuc);
        model.addAttribute("from", from);
        model.addAttribute("to", to);

        // Dùng lại danh sách hình thức cố định
        model.addAttribute("hinhThucOptions", hoaDonService.hinhThucCoDinh());

        return "hoadon/list";
    }
}
