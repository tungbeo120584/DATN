package com.example.datn_v2.controller;

import com.example.datn_v2.dto.NhanSuDto;
import com.example.datn_v2.dto.NhanSuRequest;
import com.example.datn_v2.entity.LichLamNhanSu;
import com.example.datn_v2.entity.NhanSu;
import com.example.datn_v2.repository.LichLamNhanSuRepository;
import com.example.datn_v2.repository.NhanSuRepository;
import com.example.datn_v2.service.NhanSuService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import com.example.datn_v2.repository.LichHenRepository;
import com.example.datn_v2.dto.DoctorAppointmentDto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Controller
@RequestMapping("/nhan-su")
@RequiredArgsConstructor
public class NhanSuController {

    private final NhanSuService nhanSuService;
    private final NhanSuRepository nhanSuRepo;
    private final LichLamNhanSuRepository lichLamRepo;
    private final ObjectMapper objectMapper;
    private final LichHenRepository lichHenRepo;
    /**
     * Trang chính quản lý nhân sự – load HTML + inject JSON staff + lịch làm.
     */
    @GetMapping
    public String index(@RequestParam(value = "selectedId", required = false) Integer selectedId,
                        Model model) throws JsonProcessingException {

        List<NhanSuDto> staffDtos = nhanSuService.danhSachNhanSu();

        if (staffDtos.isEmpty()) {
            model.addAttribute("staffJson", "[]");
            model.addAttribute("shiftJson", "{}");
            model.addAttribute("selectedStaffId", null);
            return "nhansu/index";
        }

        if (selectedId == null) {
            selectedId = staffDtos.get(0).getId();
        }

        // Lấy entity để load lịch làm
        List<NhanSu> staffsEntity = nhanSuRepo.findByIsActiveTrueOrderByHoTenAsc();
        List<LichLamNhanSu> allShifts = lichLamRepo.findByNhanSuIn(staffsEntity);

        Map<Integer, List<Map<String, Object>>> shiftsByStaff = new LinkedHashMap<>();
        for (LichLamNhanSu shift : allShifts) {
            Integer staffId = shift.getNhanSu().getId();
            shiftsByStaff.computeIfAbsent(staffId, k -> new ArrayList<>());

            Map<String, Object> s = new LinkedHashMap<>();
            s.put("id", shift.getId());
            s.put("date", shift.getNgay().toString());
            s.put("start", shift.getGioBatDau().toString());
            s.put("end", shift.getGioKetThuc().toString());
            s.put("type", shift.getLoaiCa());
            s.put("note", shift.getGhiChu());
            shiftsByStaff.get(staffId).add(s);
        }

        String staffJson = objectMapper.writeValueAsString(staffDtos);
        String shiftJson = objectMapper.writeValueAsString(shiftsByStaff);

        model.addAttribute("staffJson", staffJson);
        model.addAttribute("shiftJson", shiftJson);
        model.addAttribute("selectedStaffId", selectedId);

        return "nhansu/index";
    }

    // ====================== API NHÂN SỰ (JSON) ======================

    @GetMapping("/api")
    @ResponseBody
    public List<NhanSuDto> apiDanhSach(@RequestParam(value = "q", required = false) String q) {
        if (StringUtils.hasText(q)) {
            return nhanSuService.timKiemNhanSu(q);
        }
        return nhanSuService.danhSachNhanSu();
    }

    @PostMapping("/api/save")
    @ResponseBody
    public NhanSuDto apiLuuNhanSu(@RequestBody NhanSuRequest request) {
        return nhanSuService.luuNhanSu(request);
    }

    @DeleteMapping("/api/{id}")
    @ResponseBody
    public Map<String, Object> apiXoaNhanSu(@PathVariable Integer id) {
        Map<String, Object> res = new HashMap<>();
        try {
            nhanSuService.xoaNhanSu(id);
            res.put("success", true);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    // ====================== API LỊCH LÀM (Đóng / Mở lịch 1 ngày) ======================

    /**
     * Tự "đóng lịch" 1 ngày:
     * - Xóa toàn bộ ca làm trong ngày đó
     * - Thêm 1 ca LoaiCa = 'Nghi' (nghỉ cả ngày)
     */
    @PostMapping("/dong-lich-ngay")
    @ResponseBody
    public Map<String, Object> dongLichNgay(@RequestParam("nhanSuId") Integer nhanSuId,
                                            @RequestParam("ngay") String ngay) {
        Map<String, Object> res = new HashMap<>();
        try {
            NhanSu ns = nhanSuRepo.findById(nhanSuId)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhân sự"));

            LocalDate date = LocalDate.parse(ngay);

            // Xóa mọi ca trong ngày đó
            lichLamRepo.deleteByNhanSuAndNgay(ns, date);

            // Tạo ca nghỉ cả ngày
            LichLamNhanSu off = new LichLamNhanSu();
            off.setNhanSu(ns);
            off.setNgay(date);
            off.setGioBatDau(LocalTime.of(0, 0));
            off.setGioKetThuc(LocalTime.of(23, 59));
            off.setLoaiCa("Nghi");
            off.setGhiChu("Nghỉ cả ngày (đóng lịch)");
            lichLamRepo.save(off);

            res.put("success", true);
            res.put("message", "Đã đóng lịch ngày " + ngay + " của " + ns.getHoTen());
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }

    /**
     * "Mở lịch" 1 ngày:
     * - Xóa ca có LoaiCa = 'Nghi' trong ngày đó
     * - Không tự tạo ca làm mới (quản lý sẽ set lịch lại sau)
     */
    @PostMapping("/mo-lich-ngay")
    @ResponseBody
    public Map<String, Object> moLichNgay(@RequestParam("nhanSuId") Integer nhanSuId,
                                          @RequestParam("ngay") String ngay) {
        Map<String, Object> res = new HashMap<>();
        try {
            NhanSu ns = nhanSuRepo.findById(nhanSuId)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhân sự"));

            LocalDate date = LocalDate.parse(ngay);

            // Chỉ xóa ca nghỉ
            lichLamRepo.deleteByNhanSuAndNgayAndLoaiCa(ns, date, "Nghi");

            res.put("success", true);
            res.put("message", "Đã mở lại lịch ngày " + ngay + " của " + ns.getHoTen());
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
        }
        return res;
    }
    @GetMapping("/api/lich-hen")
    @ResponseBody
    public List<DoctorAppointmentDto> getDoctorAppointmentsForMonth(
            @RequestParam("nhanSuId") Integer nhanSuId,
            @RequestParam("year") int year,
            @RequestParam("month") int month // 1-12
    ) {
        // from = 1st day of month 00:00, to = first day of next month 00:00
        LocalDate fromDate = LocalDate.of(year, month, 1);
        LocalDate toDate   = fromDate.plusMonths(1);

        LocalDateTime from = fromDate.atStartOfDay();
        LocalDateTime to   = toDate.atStartOfDay();

        // LichHenRepository đã có findForCalendar(from, to, bacSiId)
        var list = lichHenRepo.findForCalendar(from, to, nhanSuId);

        return list.stream()
                .map(lh -> {
                    var start = lh.getThoiGianBatDau();
                    var end   = lh.getThoiGianKetThuc();

                    String date = start.toLocalDate().toString();            // yyyy-MM-dd
                    String startTime = start.toLocalTime().toString();       // HH:mm[:ss]
                    String endTime   = end != null ? end.toLocalTime().toString() : "";

                    String patientName = lh.getKhachHang() != null
                            ? lh.getKhachHang().getHoTen()
                            : "Khách lẻ";

                    return new DoctorAppointmentDto(
                            date,
                            startTime.length() >= 5 ? startTime.substring(0, 5) : startTime,
                            endTime != null && endTime.length() >= 5 ? endTime.substring(0, 5) : endTime,
                            patientName,
                            lh.getKhachHang() != null ? lh.getKhachHang().getSoDienThoai() : "",
                            // ==== LẤY TÊN DỊCH VỤ (TenDichVu), FALLBACK VỀ NHÓM DỊCH VỤ CŨ ====
                            (lh.getDichVu() != null && lh.getDichVu().getTenDichVu() != null)
                                    ? lh.getDichVu().getTenDichVu()
                                    : "",
                            // ===============================================================
                            lh.getNoiDung() != null ? lh.getNoiDung() : "",
                            lh.getTrangThai()
                    );


                })
                .toList();
    }

}
