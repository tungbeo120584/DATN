package com.example.datn_v2.service.impl;

import com.example.datn_v2.dto.OnlineBookingRequest;
import com.example.datn_v2.entity.*;
import com.example.datn_v2.repository.*;
import com.example.datn_v2.service.BookingService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingServiceImpl implements BookingService {

    private final LichHenRepository lichHenRepo;
    private final KhachHangRepository khRepo;
    private final NhanSuRepository nhanSuRepo;
    private final DichVuRepository dichVuRepo;
    private final ChiTietDieuTriRepository chiTietDieuTriRepo; // giờ sẽ dùng
    private final LanKhamRepository lanKhamRepo;               // repo lần khám

    /* ================== ĐẶT LỊCH ONLINE ================== */

    @Override
    public LichHen createOnlineBooking(OnlineBookingRequest req) {
        LocalDateTime start = LocalDateTime.of(req.getNgay(), req.getGioBatDau());
        LocalDateTime end   = start.plusMinutes(req.getThoiLuongPhut() == null ? 30 : req.getThoiLuongPhut());

        KhachHang kh = khRepo.findBySoDienThoai(req.getSoDienThoai())
                .orElseGet(() -> {
                    KhachHang k = new KhachHang();
                    k.setHoTen(req.getHoTen());
                    k.setSoDienThoai(req.getSoDienThoai());
                    k.setEmail(req.getEmail());
                    k.setNgayTao(LocalDateTime.now());
                    return khRepo.save(k);
                });

        NhanSu bacSi = null;
        if (req.getIdBacSi() != null) {
            bacSi = nhanSuRepo.findById(req.getIdBacSi())
                    .orElseThrow(() -> new IllegalArgumentException("Bác sĩ không tồn tại"));
            if (!isAvailable(bacSi.getId(), start, end)) {
                throw new IllegalStateException("Khung giờ đã kín, vui lòng chọn giờ khác");
            }
        }

        DichVu dv = dichVuRepo.findById(req.getIdDichVu())
                .orElseThrow(() -> new IllegalArgumentException("Dịch vụ không tồn tại"));

        LichHen lh = new LichHen();
        lh.setKhachHang(kh);
        lh.setBacSi(bacSi);
        lh.setThoiGianBatDau(start);
        lh.setThoiGianKetThuc(end);
        lh.setDichVu(dv);

        String noiDung = (req.getNoiDung() != null && !req.getNoiDung().isBlank())
                ? req.getNoiDung().trim()
                : dv.getTenDichVu();
        lh.setNoiDung(noiDung);

        lh.setGhiChu("Đặt online – DV: " + dv.getTenDichVu() + " (ID=" + dv.getId() + ")");
        lh.setTrangThai("Chờ xác nhận");
        lh.setNgayTao(LocalDateTime.now());

        return lichHenRepo.save(lh);
    }

    @Override
    public boolean isAvailable(Integer bacSiId, LocalDateTime start, LocalDateTime end) {
        if (bacSiId == null) return true;
        return lichHenRepo.countConflict(bacSiId, start, end) == 0;
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<String> unavailableSlots(LocalDate date, int slotMinutes) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay   = startOfDay.plusDays(1);

        var inDay = lichHenRepo.findAllOnDay(startOfDay, endOfDay);

        return inDay.stream()
                .map(lh -> lh.getThoiGianBatDau().toLocalTime())
                .map(t -> String.format("%02d:%02d", t.getHour(), t.getMinute()))
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /* ================== ADMIN: DANH SÁCH (LIST) ================== */

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<LichHen> listAppointments(String keyword, String trangThai, Pageable pageable) {
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        String st = (trangThai == null || trangThai.isBlank()) ? null : trangThai.trim();
        return lichHenRepo.search(kw, st, pageable);
    }

    /* ================== ADMIN: DỮ LIỆU CHO LỊCH (DAY/WEEK/MONTH) ================== */

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<LichHen> listAppointmentsForRange(String keyword,
                                                  String trangThai,
                                                  LocalDateTime from,
                                                  LocalDateTime to) {

        List<LichHen> base = lichHenRepo.findForCalendar(from, to, null);

        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim().toLowerCase();
        String st = (trangThai == null || trangThai.isBlank()) ? null : trangThai.trim();

        return base.stream()
                .filter(lh -> {
                    if (kw == null) return true;
                    String ten = lh.getKhachHang() != null ? lh.getKhachHang().getHoTen() : "";
                    String sdt = lh.getKhachHang() != null ? lh.getKhachHang().getSoDienThoai() : "";
                    return ten.toLowerCase().contains(kw) || sdt.contains(kw);
                })
                .filter(lh -> st == null || st.equals(lh.getTrangThai()))
                .sorted(Comparator.comparing(
                        LichHen::getThoiGianBatDau,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    /* ================== DUYỆT LỊCH (CHỜ XÁC NHẬN -> CHƯA ĐẾN) ================== */

    @Override
    public void markChoXacNhan(Integer id) {
        LichHen lh = lichHenRepo.findById(id).orElseThrow();
        if ("Chờ xác nhận".equals(lh.getTrangThai())) {
            lh.setTrangThai("Chưa đến");
            lichHenRepo.save(lh);
        }
    }

    /* ================== CẬP NHẬT / HỦY / HẸN LẠI ================== */

    @Override
    public void cancel(Integer id, String lyDo) {
        LichHen lh = lichHenRepo.findById(id).orElseThrow();
        if (isLockedStatus(lh.getTrangThai())) {
            throw new IllegalStateException("Lịch đã " + lh.getTrangThai() + ", không thể hủy.");
        }
        lh.setTrangThai("Đã hủy");
        lh.setLyDoHuy(lyDo);
        lichHenRepo.save(lh);
    }

    @Override
    public void reschedule(Integer id, String lyDo) {
        LichHen lh = lichHenRepo.findById(id).orElseThrow();
        if (isLockedStatus(lh.getTrangThai())) {
            throw new IllegalStateException("Lịch đã " + lh.getTrangThai() + ", không thể hẹn lại.");
        }
        lh.setTrangThai("Hẹn lại");
        lh.setLyDoHuy(lyDo);
        lichHenRepo.save(lh);
    }

    @Override
    public void updateStatus(Integer id, String trangThai) {
        LichHen lh = lichHenRepo.findById(id).orElseThrow();

        // 1) Rule cũ: không cho hủy/hẹn lại nếu đã ở trạng thái sau khi khách đến
        if (isLockedStatus(lh.getTrangThai())
                && ("Đã hủy".equals(trangThai) || "Hẹn lại".equals(trangThai))) {
            throw new IllegalStateException("Lịch đã " + lh.getTrangThai() + ", không thể hủy/hẹn lại.");
        }

        // 2) Rule mới (Bước 3):
        // Nếu lịch đã có điều trị "Đang thực hiện" hoặc "Hoàn thành"
        // thì KHÔNG cho chuyển về các trạng thái lùi:
        // Chờ xác nhận / Đã xác nhận / Chưa đến / Đã hủy / Hẹn lại / Vắng mặt
        boolean hasActiveTreatment = chiTietDieuTriRepo
                .existsByLichHen_IdAndTrangThaiIn(
                        id,
                        List.of("Đang thực hiện", "Hoàn thành")
                );

        if (hasActiveTreatment) {
            boolean isBackwardStatus =
                    "Chờ xác nhận".equals(trangThai)
                            || "Đã xác nhận".equals(trangThai)
                            || "Chưa đến".equals(trangThai)
                            || "Đã hủy".equals(trangThai)
                            || "Hẹn lại".equals(trangThai)
                            || "Vắng mặt".equals(trangThai);

            if (isBackwardStatus) {
                throw new IllegalStateException(
                        "Lịch đã có điều trị ở trạng thái Đang thực hiện/Hoàn thành, "
                                + "không thể chuyển sang trạng thái \"" + trangThai + "\".");
            }
        }

        LocalDateTime now = LocalDateTime.now();

        // 3) Đánh dấu các mốc thời gian
        if ("Đã đến".equals(trangThai) && lh.getThoiGianDen() == null) {
            lh.setThoiGianDen(now);
        }
        if ("Đang khám".equals(trangThai) && lh.getThoiGianBatDauDieuTri() == null) {
            lh.setThoiGianBatDauDieuTri(now);
        }
        if ("Hoàn thành".equals(trangThai) && lh.getThoiGianHoanThanh() == null) {
            lh.setThoiGianHoanThanh(now);
        }

        lh.setTrangThai(trangThai);
        lichHenRepo.save(lh);

        // 4) Khi chuyển sang ĐÃ ĐẾN => auto tạo Lần khám + Điều trị (kế hoạch)
        if ("Đã đến".equals(trangThai)) {
            ensureLanKhamAndDieuTriForCheckin(lh);
        }
    }

    @Override
    public void delete(Integer id) {
        lichHenRepo.deleteById(id);
    }

    /** Các trạng thái đã qua bước khách đến – không được hủy / hẹn lại. */
    private boolean isLockedStatus(String st) {
        if (st == null) return false;
        return "Đã đến".equals(st) || "Đang khám".equals(st) || "Hoàn thành".equals(st);
    }

    /* ================== HELPER AUTO-GEN ================== */

    /**
     * Khi lịch hẹn chuyển sang "Đã đến":
     *  - Nếu chưa có Lần khám gắn với lịch này -> tạo 1 LanKham
     *  - Nếu lịch có Dịch vụ -> tạo 1 ChiTietDieuTri trạng thái "Kế hoạch" gắn với lịch
     */
    private void ensureLanKhamAndDieuTriForCheckin(LichHen lh) {
        if (lh.getId() == null) return;

        // 1) Nếu đã có lần khám cho lịch này rồi thì bỏ qua (idempotent)
        if (lanKhamRepo.existsByLichHen_Id(lh.getId())) {
            return;
        }

        // Nếu chưa chọn bác sĩ thì không tạo (tránh null pointer)
        if (lh.getBacSi() == null) {
            return;
        }

        // 2) Tạo Lần khám
        LanKham lk = new LanKham();
        lk.setKhachHang(lh.getKhachHang());
        lk.setNhanSu(lh.getBacSi());
        lk.setNgayKham(lh.getThoiGianBatDau() != null ? lh.getThoiGianBatDau() : LocalDateTime.now());
        lk.setNoiDungKham(lh.getNoiDung());
        lk.setChanDoan(null);
        lk.setKeHoachDieuTri(null);
        lk.setLichHen(lh);

        lk = lanKhamRepo.save(lk);

        // 3) Tạo 1 dòng điều trị "Kế hoạch" nếu lịch có dịch vụ
        if (lh.getDichVu() != null) {
            ChiTietDieuTri dt = new ChiTietDieuTri();
            dt.setKhachHang(lh.getKhachHang());
            dt.setDichVu(lh.getDichVu());
            dt.setBacSi(lh.getBacSi());
            dt.setTroThu(null); // có thể set sau
            dt.setNgayDieuTri(
                    lh.getThoiGianBatDau() != null
                            ? lh.getThoiGianBatDau().toLocalDate()
                            : LocalDate.now()
            );
            dt.setRangSo(null);
            dt.setNoiDung(lh.getNoiDung());
            dt.setSoLuong(1);
            dt.setDonGia(lh.getDichVu().getDonGia() != null
                    ? lh.getDichVu().getDonGia()
                    : BigDecimal.ZERO);
            dt.setGiamGia(BigDecimal.ZERO);
            dt.setTrangThai("Kế hoạch");
            dt.setHoaDon(null);      // chưa gắn hóa đơn
            dt.setLichHen(lh);       // link về lịch hẹn

            chiTietDieuTriRepo.save(dt);
        }
    }
}
