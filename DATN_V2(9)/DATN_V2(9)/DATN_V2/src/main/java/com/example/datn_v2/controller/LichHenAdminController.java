package com.example.datn_v2.controller;

import com.example.datn_v2.dto.LichHenFilter;
import com.example.datn_v2.entity.DichVu;
import com.example.datn_v2.entity.LichHen;
import com.example.datn_v2.entity.NhanSu;
import com.example.datn_v2.repository.DichVuRepository;
import com.example.datn_v2.repository.LichHenRepository;
import com.example.datn_v2.repository.NhanSuRepository;
import com.example.datn_v2.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/lich-hen")
public class LichHenAdminController {

    private final BookingService bookingService;
    private final LichHenRepository lichHenRepo;
    private final DichVuRepository dichVuRepo;
    private final NhanSuRepository nsRepo;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false, name = "q") String q,
                       @RequestParam(required = false) String trangThai,
                       @RequestParam(required = false, defaultValue = "list") String mode,
                       @RequestParam(required = false, name = "calendarMode", defaultValue = "day") String calendarMode,
                       @RequestParam(required = false, name = "date") String dateStr,
                       Model model) {

        // gộp keyword + q
        String kw = (keyword != null && !keyword.isBlank()) ? keyword.trim()
                : (q != null && !q.isBlank()) ? q.trim()
                : "";
        String stt = (trangThai == null) ? "" : trangThai.trim();

        // ===== tính selectedDate + khoảng from → to theo day / week / month =====
        LocalDate selectedDate;
        try {
            selectedDate = (dateStr == null || dateStr.isBlank())
                    ? LocalDate.now()
                    : LocalDate.parse(dateStr);
        } catch (Exception ex) {
            selectedDate = LocalDate.now();
        }

        LocalDateTime from;
        LocalDateTime to;
        switch (calendarMode) {
            case "week" -> {
                int dayOfWeek = selectedDate.getDayOfWeek().getValue(); // 1=Mon..7=Sun
                LocalDate monday = selectedDate.minusDays(dayOfWeek - 1L);
                from = monday.atStartOfDay();
                to   = monday.plusDays(7).atStartOfDay();
            }
            case "month" -> {
                LocalDate first = selectedDate.withDayOfMonth(1);
                from = first.atStartOfDay();
                to   = first.plusMonths(1).atStartOfDay();
            }
            default -> { // day
                from = selectedDate.atStartOfDay();
                to   = selectedDate.plusDays(1).atStartOfDay();
            }
        }

        // ====================== DẠNG DANH SÁCH ======================
        if (!"calendar".equalsIgnoreCase(mode)) {

            // lấy tất cả lịch trong khoảng from → to
            List<LichHen> all = bookingService.listAppointmentsForRange(
                    kw.isEmpty() ? null : kw,
                    stt.isEmpty() ? null : stt,
                    from, to
            );

            // sort DESC theo thời gian bắt đầu
            all.sort(Comparator.comparing(
                    LichHen::getThoiGianBatDau,
                    Comparator.nullsLast(Comparator.naturalOrder())
            ).reversed());

            // phân trang thủ công
            int pageSize = 10;
            int currentPage = Math.max(page, 0);
            int startIndex = currentPage * pageSize;
            int endIndex = Math.min(startIndex + pageSize, all.size());

            List<LichHen> content = (startIndex >= all.size())
                    ? Collections.emptyList()
                    : all.subList(startIndex, endIndex);

            Page<LichHen> data = new PageImpl<>(
                    content,
                    PageRequest.of(currentPage, pageSize),
                    all.size()
            );

            long cntTotal     = all.size();
            long cntChuaDen   = all.stream().filter(it -> "Chưa đến".equals(it.getTrangThai())).count();
            long cntDaDen     = all.stream().filter(it -> "Đã đến".equals(it.getTrangThai())).count();
            long cntDangKham  = all.stream().filter(it -> "Đang khám".equals(it.getTrangThai())).count();
            long cntDaHuy     = all.stream().filter(it -> "Đã hủy".equals(it.getTrangThai())).count();
            long cntHenLai    = all.stream().filter(it -> "Hẹn lại".equals(it.getTrangThai())).count();
            long cntHoanThanh = all.stream().filter(it -> "Hoàn thành".equals(it.getTrangThai())).count();
            long cntVangMat   = all.stream().filter(it -> "Vắng mặt".equals(it.getTrangThai())).count();

            Map<Integer, String> serviceNames = buildServiceNameMap(content);

            model.addAttribute("pageData", data);
            model.addAttribute("serviceNames", serviceNames);
            model.addAttribute("filter",
                    LichHenFilter.builder()
                            .keyword(kw)
                            .trangThai(stt)
                            .build());

            model.addAttribute("totalCount", cntTotal);
            model.addAttribute("chuaDenCount", cntChuaDen);
            model.addAttribute("daDenCount", cntDaDen);
            model.addAttribute("dieuTriCount", cntDangKham);
            model.addAttribute("hoanThanhCount", cntHoanThanh);
            model.addAttribute("huyCount", cntDaHuy);
            model.addAttribute("henLaiCount", cntHenLai);
            model.addAttribute("khongDenCount", cntVangMat);

            model.addAttribute("viewMode", "list");
            model.addAttribute("calendarMode", calendarMode);
            model.addAttribute("selectedDate", selectedDate.toString());
            model.addAttribute("visibleCount", 5);

            return "lichhen/list";
        }

        // ====================== DẠNG LỊCH ======================
        List<LichHen> calendarItems = bookingService.listAppointmentsForRange(
                kw.isEmpty() ? null : kw,
                stt.isEmpty() ? null : stt,
                from, to
        );

        long cntTotal     = calendarItems.size();
        long cntChuaDen   = calendarItems.stream().filter(it -> "Chưa đến".equals(it.getTrangThai())).count();
        long cntDaDen     = calendarItems.stream().filter(it -> "Đã đến".equals(it.getTrangThai())).count();
        long cntDangKham  = calendarItems.stream().filter(it -> "Đang khám".equals(it.getTrangThai())).count();
        long cntDaHuy     = calendarItems.stream().filter(it -> "Đã hủy".equals(it.getTrangThai())).count();
        long cntHenLai    = calendarItems.stream().filter(it -> "Hẹn lại".equals(it.getTrangThai())).count();
        long cntHoanThanh = calendarItems.stream().filter(it -> "Hoàn thành".equals(it.getTrangThai())).count();
        long cntVangMat   = calendarItems.stream().filter(it -> "Vắng mặt".equals(it.getTrangThai())).count();

        model.addAttribute("calendarItems", calendarItems);
        model.addAttribute("filter",
                LichHenFilter.builder()
                        .keyword(kw)
                        .trangThai(stt)
                        .build());

        model.addAttribute("totalCount", cntTotal);
        model.addAttribute("chuaDenCount", cntChuaDen);
        model.addAttribute("daDenCount", cntDaDen);
        model.addAttribute("dieuTriCount", cntDangKham);
        model.addAttribute("hoanThanhCount", cntHoanThanh);
        model.addAttribute("huyCount", cntDaHuy);
        model.addAttribute("henLaiCount", cntHenLai);
        model.addAttribute("khongDenCount", cntVangMat);

        model.addAttribute("viewMode", "calendar");
        model.addAttribute("calendarMode", calendarMode);
        model.addAttribute("selectedDate", selectedDate.toString());
        model.addAttribute("visibleCount", 5);

        return "lichhen/calendar";
    }

    /** Map <idLichHen, tenDichVu> dùng cho cột "Nhóm dịch vụ" ở dạng danh sách */
    private Map<Integer, String> buildServiceNameMap(List<LichHen> list) {
        Map<Integer, String> res = new HashMap<>();
        for (LichHen lh : list) {
            String name = null;
            if (lh.getDichVu() != null && lh.getDichVu().getTenDichVu() != null) {
                name = lh.getDichVu().getTenDichVu();
            } else if (lh.getNoiDung() != null && !lh.getNoiDung().isBlank()) {
                name = lh.getNoiDung();
            }
            res.put(lh.getId(), (name == null || name.isBlank()) ? "—" : name);
        }
        return res;
    }

    // =================== XEM CHI TIẾT / SỬA / XOÁ ===================

    /** Form xem chi tiết + sửa */
    @GetMapping("/{id}")
    public String detail(@PathVariable Integer id,
                         @RequestParam(required = false, defaultValue = "list") String mode,
                         @RequestParam(required = false, name = "calendarMode", defaultValue = "day") String calendarMode,
                         @RequestParam(required = false, name = "date") String dateStr,
                         Model model) {

        LichHen lh = lichHenRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy lịch hẹn"));

        model.addAttribute("lichHen", lh);
        model.addAttribute("dichVuList", dichVuRepo.findAll());
        model.addAttribute("bacSiList",
                nsRepo.findByVaiTroAndIsActiveTrueOrderByHoTenAsc("Bác sĩ"));

        model.addAttribute("viewMode", mode);
        model.addAttribute("calendarMode", calendarMode);
        // nếu không truyền date thì mặc định theo ngày của lịch hẹn
        String selectedDate = (dateStr != null && !dateStr.isBlank())
                ? dateStr
                : (lh.getThoiGianBatDau() != null
                ? lh.getThoiGianBatDau().toLocalDate().toString()
                : LocalDate.now().toString());
        model.addAttribute("selectedDate", selectedDate);

        return "lichhen/detail";
    }

    /** Lưu chỉnh sửa ở màn chi tiết */
    @PostMapping("/{id}")
    public String update(@PathVariable Integer id,
                         @RequestParam(required = false) Integer dichVuId,
                         @RequestParam(required = false) Integer bacSiId,
                         @RequestParam("thoiGianBatDau")
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                         LocalDateTime thoiGianBatDau,
                         @RequestParam("thoiGianKetThuc")
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                         LocalDateTime thoiGianKetThuc,
                         @RequestParam("trangThai") String trangThai,
                         @RequestParam(value = "noiDung", required = false) String noiDung) {

        LichHen lh = lichHenRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy lịch hẹn"));

        // dịch vụ
        if (dichVuId != null) {
            DichVu dv = dichVuRepo.findById(dichVuId).orElse(null);
            lh.setDichVu(dv);
        } else {
            lh.setDichVu(null);
        }

        // bác sĩ
        if (bacSiId != null) {
            NhanSu bs = nsRepo.findById(bacSiId).orElse(null);
            lh.setBacSi(bs);
        } else {
            lh.setBacSi(null);
        }

        lh.setThoiGianBatDau(thoiGianBatDau);
        lh.setThoiGianKetThuc(thoiGianKetThuc);
        lh.setTrangThai(trangThai);
        lh.setNoiDung(noiDung);

        lichHenRepo.save(lh);

        return "redirect:/lich-hen/" + id;
    }

    /** Xoá lịch hẹn từ màn chi tiết hoặc list */
    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Integer id,
                         @RequestParam(required = false, defaultValue = "list") String mode,
                         @RequestParam(required = false, name = "calendarMode", defaultValue = "day") String calendarMode,
                         @RequestParam(required = false, name = "date") String dateStr) {

        bookingService.delete(id);

        StringBuilder redirect = new StringBuilder("redirect:/lich-hen?mode=")
                .append(mode)
                .append("&calendarMode=").append(calendarMode);
        if (dateStr != null && !dateStr.isBlank()) {
            redirect.append("&date=").append(dateStr);
        }
        return redirect.toString();
    }

    // =================== API CẬP NHẬT TRẠNG THÁI ===================

    @PostMapping("/{id}/status-ajax")
    @ResponseBody
    public Map<String, Object> updateStatusAjax(@PathVariable Integer id,
                                                @RequestParam("status") String status,
                                                @RequestParam(value = "lyDo", required = false) String lyDo) {
        try {
            if ("Đã hủy".equals(status)) {
                bookingService.cancel(id, lyDo);
            } else if ("Hẹn lại".equals(status)) {
                bookingService.reschedule(id, lyDo);
            } else {
                bookingService.updateStatus(id, status);
            }
            return Map.of("success", true, "status", status);
        } catch (IllegalStateException ex) {
            return Map.of("success", false, "message", ex.getMessage());
        } catch (Exception ex) {
            return Map.of("success", false, "message", "Không thể cập nhật trạng thái");
        }
    }

    @PostMapping("/{id}/cancel-ajax")
    @ResponseBody
    public Map<String, Object> cancelAjax(@PathVariable Integer id,
                                          @RequestParam("reason") String reason) {
        return updateStatusAjax(id, "Đã hủy", reason);
    }

    @PostMapping("/{id}/reschedule-ajax")
    @ResponseBody
    public Map<String, Object> rescheduleAjax(@PathVariable Integer id,
                                              @RequestParam("reason") String reason) {
        return updateStatusAjax(id, "Hẹn lại", reason);
    }
}
