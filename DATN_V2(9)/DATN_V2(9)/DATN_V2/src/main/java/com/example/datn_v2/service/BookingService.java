package com.example.datn_v2.service;

import com.example.datn_v2.dto.OnlineBookingRequest;
import com.example.datn_v2.entity.LichHen;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingService {

    LichHen createOnlineBooking(OnlineBookingRequest req);

    boolean isAvailable(Integer bacSiId, LocalDateTime start, LocalDateTime end);

    List<String> unavailableSlots(LocalDate date, int slotMinutes);

    Page<LichHen> listAppointments(String keyword, String trangThai, Pageable pageable);

    List<LichHen> listAppointmentsForRange(String keyword,
                                           String trangThai,
                                           LocalDateTime from,
                                           LocalDateTime to);

    /** Duyệt lịch: từ "Chờ xác nhận" -> "Chưa đến". */
    void markChoXacNhan(Integer id);

    void cancel(Integer id, String lyDo);

    void reschedule(Integer id, String lyDo);

    /** Cập nhật trạng thái, đồng thời ghi lại mốc thời gian đến / điều trị / hoàn thành. */
    void updateStatus(Integer id, String trangThai);

    void delete(Integer id);
}
