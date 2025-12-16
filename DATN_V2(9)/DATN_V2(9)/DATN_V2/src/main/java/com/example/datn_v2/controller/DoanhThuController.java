package com.example.datn_v2.controller;

import com.example.datn_v2.dto.BaoCaoDoanhThuRow;
import com.example.datn_v2.dto.KpiDoanhThu;
import com.example.datn_v2.entity.NhanSu;
import com.example.datn_v2.repository.HoaDonRepository;
import com.example.datn_v2.repository.NhanSuRepository;
import com.example.datn_v2.service.HoaDonService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class DoanhThuController {

    private final HoaDonRepository hoaDonRepo;
    private final NhanSuRepository nhanSuRepo;
    private final HoaDonService hoaDonService; // để lấy danh sách hình thức cố định + các báo cáo đã map DTO

    private static final String[] STATUS_OPTIONS = {"", "Đang xử lý", "Đã thanh toán", "Hủy"};

    @GetMapping("/doanh-thu")
    public String index(@RequestParam(required = false) String from,
                        @RequestParam(required = false) String to,
                        @RequestParam(required = false) String hinhThuc,
                        @RequestParam(required = false) String status,
                        @RequestParam(required = false) Integer bacSiId,
                        @RequestParam(defaultValue = "day") String groupBy,
                        // ==== thêm 2 tham số cho chức năng so sánh ====
                        @RequestParam(required = false) String cheDoSoSanh,   // day / week / month / year / null
                        @RequestParam(required = false) String ngayGoc,       // yyyy-MM-dd
                        // =================================================
                        Model model) {

        // --------- Chuẩn hoá tham số thời gian ---------
        LocalDateTime fromDt = null, toDt = null;
        if (StringUtils.hasText(from)) {
            fromDt = LocalDate.parse(from).atStartOfDay();
        }
        if (StringUtils.hasText(to)) {
            toDt = LocalDate.parse(to).atTime(LocalTime.MAX);
        }

        // --------- Danh sách bác sĩ & hình thức & trạng thái ---------
        List<NhanSu> nhanSuList = nhanSuRepo.findByIsActiveTrueOrderByHoTenAsc();
        model.addAttribute("nhanSuList", nhanSuList);
        model.addAttribute("hinhThucOptions", hoaDonService.hinhThucCoDinh());
        model.addAttribute("statusOptions", STATUS_OPTIONS);

        // --------- Tính KPI tổng hợp ---------
        KpiDoanhThu kpi = buildKpi(fromDt, toDt, hinhThuc, status, bacSiId);
        model.addAttribute("kpi", kpi);

        // --------- Dữ liệu báo cáo chi tiết (groupBy) ---------
        List<BaoCaoDoanhThuRow> baoCao = fetchGroupReport(groupBy, fromDt, toDt, hinhThuc, status, bacSiId);
        model.addAttribute("baoCao", baoCao);
        model.addAttribute("groupBy", groupBy);
        model.addAttribute("groupLabel", mapGroupLabel(groupBy));

        // --------- Echo lại filter để giữ trên view ---------
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("hinhThuc", hinhThuc);
        model.addAttribute("status", status);
        model.addAttribute("bacSiId", bacSiId);

        // --------- So sánh doanh thu (ngày / tuần / tháng / năm) ---------
        SoSanhDoanhThu soSanh = taoSoSanhDoanhThu(
                cheDoSoSanh,
                ngayGoc,
                fromDt,
                toDt,
                hinhThuc,
                status,
                bacSiId
        );
        model.addAttribute("soSanh", soSanh);
        model.addAttribute("cheDoSoSanh", cheDoSoSanh);

        if (!StringUtils.hasText(ngayGoc)) {
            ngayGoc = LocalDate.now().toString();
        }
        model.addAttribute("ngayGoc", ngayGoc);

        return "doanhthu/index";
    }

    @GetMapping("/doanh-thu/export-report")
    public void exportReport(@RequestParam(required = false) String from,
                             @RequestParam(required = false) String to,
                             @RequestParam(required = false) String hinhThuc,
                             @RequestParam(required = false) String status,
                             @RequestParam(required = false) Integer bacSiId,
                             @RequestParam(defaultValue = "day") String groupBy,
                             HttpServletResponse resp) {
        try {
            // chuẩn hoá thời gian
            LocalDateTime fromDt = null, toDt = null;
            if (StringUtils.hasText(from)) fromDt = LocalDate.parse(from).atStartOfDay();
            if (StringUtils.hasText(to))   toDt   = LocalDate.parse(to).atTime(LocalTime.MAX);

            List<BaoCaoDoanhThuRow> rows = fetchGroupReport(groupBy, fromDt, toDt, hinhThuc, status, bacSiId);

            String filename = "BaoCaoDoanhThu_" + groupBy + "_" +
                    (from != null ? from : "all") + "_" + (to != null ? to : "all") + ".csv";
            resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
            resp.setContentType("text/csv; charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

            try (PrintWriter w = resp.getWriter()) {
                w.println("\uFEFF#," + mapGroupLabel(groupBy) + ",SoHoaDon,TongDoanhThu,TrungBinh");
                int i = 1;
                for (BaoCaoDoanhThuRow r : rows) {
                    w.printf("%d,%s,%d,%s,%s%n",
                            i++,
                            safeCsv(r.getTenNhom()),
                            r.getSoHoaDon(),
                            r.getTongTien(),
                            r.getTrungBinh()
                    );
                }
            }
        } catch (Exception e) {
            resp.setStatus(500);
        }
    }

    /* ================================= Helpers ================================= */

    private String mapGroupLabel(String groupBy) {
        return switch (groupBy) {
            case "day"     -> "Ngày";
            case "week"    -> "Tuần";
            case "month"   -> "Tháng";
            case "quarter" -> "Quý";
            case "year"    -> "Năm";
            case "doctor"  -> "Bác sĩ";
            case "method"  -> "Hình thức";
            default        -> "Nhóm";
        };
    }

    private String safeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    /**
     * KPI:
     * - Nếu không chọn bác sĩ: dùng các hàm tổng hợp trong repository.
     * - Nếu chọn bác sĩ: dựng KPI theo đúng bác sĩ đó (dựa trên list group-by bác sĩ),
     *   breakdown theo hình thức sẽ để 0 (chưa có truy vấn chi tiết theo bác sĩ + hình thức).
     */
    private KpiDoanhThu buildKpi(LocalDateTime fromDt,
                                 LocalDateTime toDt,
                                 String hinhThuc,
                                 String status,
                                 Integer bacSiId) {
        String ht = (StringUtils.hasText(hinhThuc) ? hinhThuc : null);
        String st = (StringUtils.hasText(status) ? status : null);

        if (bacSiId == null) {
            // Tổng doanh thu + số HĐ + trung bình theo bộ lọc hiện tại
            BigDecimal tong = nz(hoaDonRepo.sumSoTien(fromDt, toDt, ht, st));
            Long soHd       = n0(hoaDonRepo.countHoaDon(fromDt, toDt, ht, st));
            BigDecimal avg  = nz(hoaDonRepo.avgSoTien(fromDt, toDt, ht, st));

            BigDecimal tm  = BigDecimal.ZERO;
            BigDecimal ck  = BigDecimal.ZERO;
            BigDecimal the = BigDecimal.ZERO;

            // Nếu KHÔNG lọc theo hình thức thanh toán -> hiển thị đủ 3 loại
            if (!StringUtils.hasText(hinhThuc)) {
                tm  = nz(hoaDonRepo.sumSoTien(fromDt, toDt, "Tiền mặt",     st));
                ck  = nz(hoaDonRepo.sumSoTien(fromDt, toDt, "Chuyển khoản", st));
                the = nz(hoaDonRepo.sumSoTien(fromDt, toDt, "Thẻ",          st));
            } else {
                // Nếu ĐÃ chọn 1 hình thức -> chỉ hiện hình thức đó, còn lại = 0
                BigDecimal only = tong; // vì tong đã tính theo ht ở trên
                switch (ht) {
                    case "Tiền mặt" -> tm = only;
                    case "Chuyển khoản" -> ck = only;
                    case "Thẻ" -> the = only;
                    default -> { /* không khớp 3 loại chuẩn thì để 0 hết */ }
                }
            }

            return new KpiDoanhThu(tong, soHd, avg, tm, ck, the);
        } else {
            List<BaoCaoDoanhThuRow> all = hoaDonService.baoCaoTheoBacSi(fromDt, toDt, ht, st);
            Optional<NhanSu> nsOpt = nhanSuRepo.findById(bacSiId);
            String ten = nsOpt.map(NhanSu::getHoTen).orElse(null);

            BaoCaoDoanhThuRow row = all.stream()
                    .filter(r -> Objects.equals(r.getTenNhom(), ten))
                    .findFirst()
                    .orElse(new BaoCaoDoanhThuRow(ten != null ? ten : "Bác sĩ #" + bacSiId,
                            0L, BigDecimal.ZERO, BigDecimal.ZERO));

            return new KpiDoanhThu(row.getTongTien(), row.getSoHoaDon(), row.getTrungBinh(),
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }
    }

    private BigDecimal nz(BigDecimal v) { return v != null ? v : BigDecimal.ZERO; }
    private Long n0(Long v) { return v != null ? v : 0L; }

    /**
     * Lấy báo cáo chi tiết theo groupBy — dùng các wrapper trong HoaDonService
     * để nhận List<BaoCaoDoanhThuRow>.
     */
    private List<BaoCaoDoanhThuRow> fetchGroupReport(String groupBy,
                                                     LocalDateTime fromDt,
                                                     LocalDateTime toDt,
                                                     String hinhThuc,
                                                     String status,
                                                     Integer bacSiId) {

        String ht = (StringUtils.hasText(hinhThuc) ? hinhThuc : null);
        String st = (StringUtils.hasText(status) ? status : null);

        List<BaoCaoDoanhThuRow> result;
        switch (groupBy) {
            case "day"     -> result = hoaDonService.baoCaoTheoNgay(fromDt, toDt, ht, st);
            case "week"    -> result = hoaDonService.baoCaoTheoTuan(fromDt, toDt, ht, st);
            case "month"   -> result = hoaDonService.baoCaoTheoThang(fromDt, toDt, ht, st);
            case "quarter" -> result = hoaDonService.baoCaoTheoQuy(fromDt, toDt, ht, st);
            case "year"    -> result = hoaDonService.baoCaoTheoNam(fromDt, toDt, ht, st);
            case "doctor"  -> {
                result = hoaDonService.baoCaoTheoBacSi(fromDt, toDt, ht, st);
                if (bacSiId != null) {
                    String ten = nhanSuRepo.findById(bacSiId).map(NhanSu::getHoTen).orElse(null);
                    if (ten != null) {
                        result = result.stream()
                                .filter(r -> Objects.equals(r.getTenNhom(), ten))
                                .collect(Collectors.toList());
                    } else {
                        result = List.of();
                    }
                }
            }
            case "method"  -> result = hoaDonService.baoCaoTheoHinhThuc(fromDt, toDt, st);
            default        -> result = hoaDonService.baoCaoTheoNgay(fromDt, toDt, ht, st);
        }
        return result;
    }

    /* ====================== SO SÁNH DOANH THU ====================== */

    private static final DateTimeFormatter DINH_DANG_NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static class KhoangThoiGian {
        final LocalDateTime tu;
        final LocalDateTime den;

        KhoangThoiGian(LocalDateTime tu, LocalDateTime den) {
            this.tu = tu;
            this.den = den;
        }
    }

    public static class SoSanhDoanhThu {
        private final String cheDo;
        private final String khoangHienTai;
        private final String khoangTruocDo;
        private final BigDecimal doanhThuHienTai;
        private final BigDecimal doanhThuTruocDo;
        private final BigDecimal chenhlech;
        private final BigDecimal tyLe;

        public SoSanhDoanhThu(String cheDo,
                              String khoangHienTai,
                              String khoangTruocDo,
                              BigDecimal doanhThuHienTai,
                              BigDecimal doanhThuTruocDo,
                              BigDecimal chenhlech,
                              BigDecimal tyLe) {
            this.cheDo = cheDo;
            this.khoangHienTai = khoangHienTai;
            this.khoangTruocDo = khoangTruocDo;
            this.doanhThuHienTai = doanhThuHienTai;
            this.doanhThuTruocDo = doanhThuTruocDo;
            this.chenhlech = chenhlech;
            this.tyLe = tyLe;
        }

        public String getCheDo() { return cheDo; }
        public String getKhoangHienTai() { return khoangHienTai; }
        public String getKhoangTruocDo() { return khoangTruocDo; }
        public BigDecimal getDoanhThuHienTai() { return doanhThuHienTai; }
        public BigDecimal getDoanhThuTruocDo() { return doanhThuTruocDo; }
        public BigDecimal getChenhlech() { return chenhlech; }
        public BigDecimal getTyLe() { return tyLe; }
    }

    private SoSanhDoanhThu taoSoSanhDoanhThu(String cheDoSoSanh,
                                             String ngayGocStr,
                                             LocalDateTime fromFilter,
                                             LocalDateTime toFilter,
                                             String hinhThuc,
                                             String trangThai,
                                             Integer bacSiId) {
        // không chọn chế độ thì bỏ qua
        if (!StringUtils.hasText(cheDoSoSanh)) return null;
        if (!List.of("day", "week", "month", "year").contains(cheDoSoSanh)) return null;

        LocalDate ngayGoc = StringUtils.hasText(ngayGocStr)
                ? LocalDate.parse(ngayGocStr)
                : LocalDate.now();

        // Kỳ hiện tại + kỳ trước
        KhoangThoiGian hienTai = xacDinhKhoangHienTai(cheDoSoSanh, ngayGoc);
        KhoangThoiGian truocDo = xacDinhKhoangTruocDo(cheDoSoSanh, hienTai);

        String ht = (StringUtils.hasText(hinhThuc) ? hinhThuc : null);
        String st = (StringUtils.hasText(trangThai) ? trangThai : null);

        BigDecimal dtHienTai = tinhTongDoanhThu(hienTai.tu, hienTai.den, ht, st, bacSiId);
        BigDecimal dtTruocDo = tinhTongDoanhThu(truocDo.tu, truocDo.den, ht, st, bacSiId);

        BigDecimal chenhLech = dtHienTai.subtract(dtTruocDo);
        BigDecimal tyLe = BigDecimal.ZERO;
        if (dtTruocDo.compareTo(BigDecimal.ZERO) != 0) {
            tyLe = chenhLech
                    .multiply(BigDecimal.valueOf(100))
                    .divide(dtTruocDo, 2, RoundingMode.HALF_UP);
        }

        String cheDoLabel = mapGroupLabel(cheDoSoSanh);
        String khoangHienTai = DINH_DANG_NGAY.format(hienTai.tu.toLocalDate())
                + " - " +
                DINH_DANG_NGAY.format(hienTai.den.toLocalDate());

        String khoangTruoc = DINH_DANG_NGAY.format(truocDo.tu.toLocalDate())
                + " - " +
                DINH_DANG_NGAY.format(truocDo.den.toLocalDate());

        return new SoSanhDoanhThu(cheDoLabel, khoangHienTai, khoangTruoc, dtHienTai, dtTruocDo, chenhLech, tyLe);
    }

    private KhoangThoiGian xacDinhKhoangHienTai(String cheDo, LocalDate ngay) {
        return switch (cheDo) {
            case "day" -> {
                LocalDateTime tu = ngay.atStartOfDay();
                LocalDateTime den = ngay.atTime(LocalTime.MAX);
                yield new KhoangThoiGian(tu, den);
            }
            case "week" -> {
                LocalDate thuHai = ngay.with(java.time.DayOfWeek.MONDAY);
                LocalDate chuNhat = thuHai.plusDays(6);
                yield new KhoangThoiGian(thuHai.atStartOfDay(), chuNhat.atTime(LocalTime.MAX));
            }
            case "month" -> {
                LocalDate dau = ngay.withDayOfMonth(1);
                LocalDate cuoi = dau.plusMonths(1).minusDays(1);
                yield new KhoangThoiGian(dau.atStartOfDay(), cuoi.atTime(LocalTime.MAX));
            }
            case "year" -> {
                LocalDate dau = ngay.withDayOfYear(1);
                LocalDate cuoi = dau.plusYears(1).minusDays(1);
                yield new KhoangThoiGian(dau.atStartOfDay(), cuoi.atTime(LocalTime.MAX));
            }
            default -> {
                LocalDateTime tu = ngay.atStartOfDay();
                LocalDateTime den = ngay.atTime(LocalTime.MAX);
                yield new KhoangThoiGian(tu, den);
            }
        };
    }

    private KhoangThoiGian xacDinhKhoangTruocDo(String cheDo, KhoangThoiGian hienTai) {
        return switch (cheDo) {
            case "day"   -> new KhoangThoiGian(hienTai.tu.minusDays(1),   hienTai.den.minusDays(1));
            case "week"  -> new KhoangThoiGian(hienTai.tu.minusWeeks(1),  hienTai.den.minusWeeks(1));
            case "month" -> new KhoangThoiGian(hienTai.tu.minusMonths(1), hienTai.den.minusMonths(1));
            case "year"  -> new KhoangThoiGian(hienTai.tu.minusYears(1),  hienTai.den.minusYears(1));
            default      -> new KhoangThoiGian(hienTai.tu.minusDays(1),   hienTai.den.minusDays(1));
        };
    }

    /** Tính tổng doanh thu cho một khoảng thời gian, có xét theo bác sĩ (nếu có chọn). */
    private BigDecimal tinhTongDoanhThu(LocalDateTime tu,
                                        LocalDateTime den,
                                        String hinhThuc,
                                        String trangThai,
                                        Integer bacSiId) {

        String ht = (StringUtils.hasText(hinhThuc) ? hinhThuc : null);
        String st = (StringUtils.hasText(trangThai) ? trangThai : null);

        if (bacSiId == null) {
            return nz(hoaDonRepo.sumSoTien(tu, den, ht, st));
        }

        // Trường hợp lọc theo bác sĩ: dùng báo cáo theo bác sĩ để lấy đúng bác sĩ đó
        List<BaoCaoDoanhThuRow> list = hoaDonService.baoCaoTheoBacSi(tu, den, ht, st);
        Optional<NhanSu> nsOpt = nhanSuRepo.findById(bacSiId);
        String ten = nsOpt.map(NhanSu::getHoTen).orElse(null);

        return list.stream()
                .filter(r -> Objects.equals(r.getTenNhom(), ten))
                .map(BaoCaoDoanhThuRow::getTongTien)
                .findFirst()
                .orElse(BigDecimal.ZERO);
    }
}
