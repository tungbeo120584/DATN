package com.example.datn_v2.controller;

import com.example.datn_v2.dto.OnlineBookingRequest;
import com.example.datn_v2.repository.DichVuRepository;
import com.example.datn_v2.repository.LichHenRepository;
import com.example.datn_v2.repository.NhanSuRepository;
import com.example.datn_v2.repository.KhachHangRepository;
import com.example.datn_v2.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.FormatterRegistry;
import org.springframework.format.datetime.standard.DateTimeFormatterRegistrar;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequiredArgsConstructor
public class PublicBookingController {

    private final BookingService bookingService;
    private final DichVuRepository dvRepo;
    private final NhanSuRepository nsRepo;
    private final LichHenRepository lhRepo;
    private final KhachHangRepository khRepo;

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        var cs = binder.getConversionService();
        if (cs instanceof FormatterRegistry reg) {
            var r = new DateTimeFormatterRegistrar();
            r.setDateFormatter(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            r.setTimeFormatter(DateTimeFormatter.ofPattern("HH:mm"));
            r.registerFormatters(reg);
        }
    }

    /** Form đặt lịch; có thể nhận ?phone= để prefill SĐT */
    @GetMapping("/dat-lich")
    public String bookingForm(@RequestParam(value = "phone", required = false) String phone,
                              Model model) {
        OnlineBookingRequest form = new OnlineBookingRequest();
        if (phone != null && phone.matches("\\d{10}")) {
            form.setSoDienThoai(phone);
            khRepo.findBySoDienThoai(phone).ifPresent(kh -> {
                form.setHoTen(kh.getHoTen());
                form.setEmail(kh.getEmail());
            });
        }

        model.addAttribute("form", form);
        model.addAttribute("dichVuList", dvRepo.findAll());

        // CHỈ LẤY NHÂN SỰ CÓ VAI TRÒ = "Bác sĩ" VÀ ĐANG ACTIVE
        model.addAttribute("bacSiList",
                nsRepo.findByVaiTroAndIsActiveTrueOrderByHoTenAsc("Bác sĩ"));

        return "booking/form";
    }

    /** Submit form -> tạo lịch online */
    @PostMapping("/dat-lich")
    public String submit(@Valid @ModelAttribute("form") OnlineBookingRequest form,
                         BindingResult br, Model model) {
        if (br.hasErrors()) {
            model.addAttribute("dichVuList", dvRepo.findAll());
            // LỖI VALIDATE THÌ CŨNG CHỈ ĐỔ LẠI BÁC SĨ
            model.addAttribute("bacSiList",
                    nsRepo.findByVaiTroAndIsActiveTrueOrderByHoTenAsc("Bác sĩ"));
            return "booking/form";
        }
        bookingService.createOnlineBooking(form);
        return "redirect:/dat-lich/thanh-cong";
    }

    @GetMapping("/dat-lich/thanh-cong")
    public String success() {
        return "booking/success";
    }

    // Ajax check bác sĩ
    @GetMapping("/api/lich-hen/availability")
    @ResponseBody
    public boolean check(@RequestParam Integer bacSiId,
                         @RequestParam String start, // 2025-11-05T14:00
                         @RequestParam String end) {
        return bookingService.isAvailable(
                bacSiId,
                java.time.LocalDateTime.parse(start),
                java.time.LocalDateTime.parse(end)
        );
    }

    // Ajax lấy danh sách slot bị chiếm (độc lập bác sĩ)
    @GetMapping("/api/lich-hen/unavailable")
    @ResponseBody
    public List<String> getUnavailableSlots(
            @RequestParam("date") String dateStr,   // yyyy-MM-dd
            @RequestParam("slot") int slotMinutes,  // bước slot (30)
            @RequestParam(value = "bacSiId", required = false) Integer bacSiId
    ) {
        LocalDate date = LocalDate.parse(dateStr);
        LocalDateTime from = date.atStartOfDay();
        LocalDateTime to   = date.plusDays(1).atStartOfDay();

        // Dùng hàm đã có: findForCalendar(from, to, bacSiId)
        var lichHens = lhRepo.findForCalendar(from, to, bacSiId);

        // Tập các HH:mm bị chiếm
        Set<String> busy = new LinkedHashSet<>();

        for (var lh : lichHens) {
            // Bỏ qua lịch đã hủy / vắng mặt
            String st = lh.getTrangThai();
            if ("Đã hủy".equalsIgnoreCase(st) || "Vắng mặt".equalsIgnoreCase(st)) {
                continue;
            }

            LocalDateTime startDt = lh.getThoiGianBatDau();
            LocalDateTime endDt   = lh.getThoiGianKetThuc();

            if (startDt == null) continue;
            if (endDt == null) {
                // nếu không có giờ kết thúc, mặc định = start + 30p
                endDt = startDt.plusMinutes(slotMinutes);
            }

            int startMin = startDt.getHour() * 60 + startDt.getMinute();
            int endMin   = endDt.getHour() * 60 + endDt.getMinute();

            // làm tròn xuống theo step slot
            int firstSlot = (startMin / slotMinutes) * slotMinutes;

            for (int m = firstSlot; m < endMin; m += slotMinutes) {
                int h = m / 60;
                int mm = m % 60;
                String hhmm = String.format("%02d:%02d", h, mm);
                busy.add(hhmm);
            }
        }

        return new ArrayList<>(busy);
    }


}
