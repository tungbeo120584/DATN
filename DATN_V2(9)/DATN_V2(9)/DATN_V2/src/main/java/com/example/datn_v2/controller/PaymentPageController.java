// src/main/java/com/example/datn_v2/controller/PaymentPageController.java
package com.example.datn_v2.controller;

import com.example.datn_v2.dto.HoaDonDetailDto;
import com.example.datn_v2.dto.InvoiceCreateRequest;
import com.example.datn_v2.dto.InvoiceUpdateRequest;
import com.example.datn_v2.entity.HoaDon;
import com.example.datn_v2.entity.KhachHang;
import com.example.datn_v2.repository.ChiTietDieuTriRepository;
import com.example.datn_v2.repository.HoaDonRepository;
import com.example.datn_v2.repository.KhachHangRepository;
import com.example.datn_v2.repository.NhanSuRepository;
import com.example.datn_v2.service.HoaDonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequiredArgsConstructor
public class PaymentPageController {

    private final HoaDonService hoaDonService;
    private final KhachHangRepository khRepo;
    private final ChiTietDieuTriRepository dtRepo;
    private final NhanSuRepository nsRepo;
    private final HoaDonRepository hoaDonRepo;

    /* =======================================================
     *      VIEW CHUNG /thanh-toan
     * ======================================================= */
    @GetMapping("/thanh-toan")
    public String page(@RequestParam(required = false) Integer khId,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(defaultValue = "") String q,
                       Model model) {

        KhachHang kh = (khId != null) ? khRepo.findById(khId).orElse(null) : null;
        model.addAttribute("kh", kh);

        // Draft invoices
        Page<HoaDon> draftPage = Page.empty();
        if (kh != null) {
            Pageable pb = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "ngayLap"));
            draftPage = hoaDonRepo.findByKhachHangAndTrangThai(kh, HoaDonService.STATUS_MOI_TAO, pb);
        }
        model.addAttribute("draftPage", draftPage);

        // Paid invoices
        Pageable p2 = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "ngayLap"));
        Page<HoaDon> paidPage = (kh != null)
                ? hoaDonRepo.findByKhachHangAndTrangThai(kh, HoaDonService.STATUS_DA_THANH_TOAN, p2)
                : hoaDonRepo.findByTrangThai(HoaDonService.STATUS_DA_THANH_TOAN, p2);

        model.addAttribute("paidPage", paidPage);

        // ===== Tổng hợp tiền cho KH (nếu đã chọn) =====
        BigDecimal tongTruocGiam = BigDecimal.ZERO;
        BigDecimal tongGiamGia   = BigDecimal.ZERO;
        BigDecimal phaiThanhToan = BigDecimal.ZERO;
        BigDecimal daThanhToan   = BigDecimal.ZERO;
        BigDecimal conNo         = BigDecimal.ZERO;

        if (kh != null) {
            ChiTietDieuTriRepository.TongHop tong = dtRepo.tongHop(kh.getId());
            if (tong != null) {
                tongTruocGiam = tong.getTongDieuTri()   != null ? tong.getTongDieuTri()   : BigDecimal.ZERO;
                tongGiamGia   = tong.getTongGiamGia()   != null ? tong.getTongGiamGia()   : BigDecimal.ZERO;
                phaiThanhToan = tong.getPhaiThanhToan() != null ? tong.getPhaiThanhToan() : BigDecimal.ZERO;
            }

            // *** SỬA Ở ĐÂY: ĐÃ THANH TOÁN TÍNH THEO HÓA ĐƠN ***
            BigDecimal daThuHd = hoaDonRepo.tongDaThanhToan(
                    kh.getId(),
                    HoaDonService.STATUS_DA_THANH_TOAN
            );
            daThanhToan = (daThuHd != null) ? daThuHd : BigDecimal.ZERO;

            // Nếu còn dùng "Còn nợ" thì:
            conNo = phaiThanhToan.subtract(daThanhToan);
            // Nếu phòng khám không cho nợ, bạn có thể set luôn:
            // conNo = BigDecimal.ZERO;
        }

        model.addAttribute("tongTruocGiam", tongTruocGiam);
        model.addAttribute("tongGiamGia",   tongGiamGia);
        model.addAttribute("tongThuSauGiam", phaiThanhToan);
        model.addAttribute("daThu",         daThanhToan);
        model.addAttribute("congNo",        conNo);

        model.addAttribute("nhanSuList", nsRepo.findByIsActiveTrueOrderByHoTenAsc());
        model.addAttribute("hinhThucOptions", hoaDonService.hinhThucCoDinh());

        return "payment/index";
    }

    /* =======================================================
     *   TAB THANH TOÁN TRONG HỒ SƠ KHÁCH
     * ======================================================= */
    @GetMapping("/khach-hang/{id}/thanh-toan-tab")
    public String customerPayment(@PathVariable("id") Integer id,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  Model model) {

        KhachHang kh = khRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng"));
        model.addAttribute("kh", kh);
        model.addAttribute("tab", "thanh-toan");

        Pageable pb = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "ngayLap"));
        Page<HoaDon> draftPage = hoaDonRepo.findByKhachHangAndTrangThai(kh, HoaDonService.STATUS_MOI_TAO, pb);
        model.addAttribute("draftPage", draftPage);

        Pageable p2 = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "ngayLap"));
        Page<HoaDon> paidPage = hoaDonRepo.findByKhachHangAndTrangThai(kh, HoaDonService.STATUS_DA_THANH_TOAN, p2);
        model.addAttribute("paidPage", paidPage);

        // ===== Tổng hợp tiền cho KH này =====
        BigDecimal tongTruocGiam = BigDecimal.ZERO;
        BigDecimal tongGiamGia   = BigDecimal.ZERO;
        BigDecimal phaiThanhToan = BigDecimal.ZERO;
        BigDecimal daThanhToan   = BigDecimal.ZERO;
        BigDecimal conNo         = BigDecimal.ZERO;

        ChiTietDieuTriRepository.TongHop tong = dtRepo.tongHop(kh.getId());
        if (tong != null) {
            tongTruocGiam = tong.getTongDieuTri()   != null ? tong.getTongDieuTri()   : BigDecimal.ZERO;
            tongGiamGia   = tong.getTongGiamGia()   != null ? tong.getTongGiamGia()   : BigDecimal.ZERO;
            phaiThanhToan = tong.getPhaiThanhToan() != null ? tong.getPhaiThanhToan() : BigDecimal.ZERO;
        }

        // *** SỬA Ở ĐÂY: “ĐÃ THANH TOÁN” = TỔNG SỐ TIỀN CỦA CÁC HÓA ĐƠN ĐÃ THANH TOÁN ***
        BigDecimal daThuHd = hoaDonRepo.tongDaThanhToan(
                kh.getId(),
                HoaDonService.STATUS_DA_THANH_TOAN
        );
        daThanhToan = (daThuHd != null) ? daThuHd : BigDecimal.ZERO;

        // Nếu vẫn giữ "Còn nợ":
        conNo = phaiThanhToan.subtract(daThanhToan);
        // Nếu muốn bỏ nợ: conNo = BigDecimal.ZERO;

        model.addAttribute("tongTruocGiam", tongTruocGiam);
        model.addAttribute("tongGiamGia",   tongGiamGia);
        model.addAttribute("tongThuSauGiam", phaiThanhToan);
        model.addAttribute("daThu",         daThanhToan);
        model.addAttribute("congNo",        conNo);

        model.addAttribute("hinhThucOptions", hoaDonService.hinhThucCoDinh());

        return "customers/detail-thanh-toan";
    }

    /* =======================================================
     *                TẠO HÓA ĐƠN
     * ======================================================= */
    @PostMapping("/hoa-don")
    public String create(@Valid InvoiceCreateRequest req,
                         BindingResult br,
                         @RequestParam(required = false) String redirect,
                         Model model) {
        if (br.hasErrors()) {
            model.addAttribute("error", "Dữ liệu không hợp lệ");
            return "redirect:" + (redirect != null ? redirect : "/thanh-toan");
        }
        HoaDon hd = hoaDonService.create(req);
        return "redirect:" + (redirect != null ? redirect : "/thanh-toan") + "#hd-" + hd.getId();
    }

    /* =======================================================
     *      MODAL CHI TIẾT HÓA ĐƠN (SHOW + THANH TOÁN)
     * ======================================================= */

    // Cho các chỗ đang gọi GET /hoa-don/{id}
    @GetMapping("/hoa-don/{id}")
    public String detailModalShort(@PathVariable Integer id, Model model) {
        return detailModal(id, model);
    }
    // Cho các link cũ: /hoa-don/{id}/detail
    @GetMapping("/hoa-don/{id}/detail")
    public String detailModalLegacy(@PathVariable Integer id, Model model) {
        return detailModal(id, model);
    }

    // Route chính dùng chung
    @GetMapping("/hoa-don/{id}/detail-modal")
    public String detailModal(@PathVariable Integer id, Model model) {

        HoaDonDetailDto dto = hoaDonService.buildDetail(id);

        model.addAttribute("d", dto);
        model.addAttribute("hinhThucOptions", hoaDonService.hinhThucCoDinh());
        model.addAttribute("thuocItems", dto.getThuocItems());

        return "hoadon/detail :: modal";
    }


    /* =======================================================
     *                SỬA HÓA ĐƠN
     * ======================================================= */
    @GetMapping("/hoa-don/{id}/edit")
    public String editModal(@PathVariable Integer id, Model model) {

        HoaDon hd = hoaDonService.findOne(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn"));

        model.addAttribute("d", hd);
        model.addAttribute("hinhThucOptions", hoaDonService.hinhThucCoDinh());

        return "hoadon/edit :: modal";
    }

    @PostMapping("/hoa-don/{id}")
    public String update(@PathVariable Integer id,
                         @Valid InvoiceUpdateRequest req,
                         @RequestParam(required = false) String redirect) {

        hoaDonService.update(id, req);

        String target = (redirect == null || redirect.isBlank())
                ? "/thanh-toan#hd-" + id
                : redirect;

        return "redirect:" + target;
    }

    /* =======================================================
     *                XÓA HÓA ĐƠN
     * ======================================================= */
    @PostMapping("/hoa-don/{id}/delete")
    public String delete(@PathVariable Integer id,
                         @RequestParam(required = false) String redirect) {

        hoaDonService.delete(id);
        return "redirect:" + (redirect != null ? redirect : "/thanh-toan");
    }

    /* =======================================================
     *  GẮN CÁC ĐƠN THUỐC CHƯA CÓ HÓA ĐƠN VÀO HÓA ĐƠN NÀY
     * ======================================================= */
    @PostMapping("/hoa-don/{id}/attach-don-thuoc")
    public String attachDonThuoc(@PathVariable Integer id,
                                 @RequestParam(required = false) String redirect) {

        hoaDonService.attachUnbilledDonThuoc(id);

        String target = (redirect == null || redirect.isBlank())
                ? "/thanh-toan#hd-" + id
                : redirect;

        return "redirect:" + target;
    }

    /* =======================================================
     *  IN HÓA ĐƠN (in lại, KHÔNG đổi trạng thái)
     * ======================================================= */
    @GetMapping("/hoa-don/{id}/print")
    public String print(@PathVariable Integer id, Model model) {
        HoaDonDetailDto dto = hoaDonService.buildDetail(id);

        HoaDon hd = hoaDonService.findOne(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn"));
        KhachHang kh = hd.getKhachHang();

        model.addAttribute("d", dto);
        model.addAttribute("khTen",   kh.getHoTen());
        model.addAttribute("khPhone", kh.getSoDienThoai());
        model.addAttribute("khMa",    kh.getId() != null ? kh.getId().toString() : "");

        return "hoadon/print";
    }

    /* =======================================================
     *  THANH TOÁN + IN HÓA ĐƠN (nút trong modal)
     * ======================================================= */
    @PostMapping("/hoa-don/{id}/pay-and-print")
    public String payAndPrint(@PathVariable Integer id,
                              @RequestParam("hinhThucThanhToan") String hinhThucThanhToan,
                              @RequestParam(value = "ghiChu", required = false) String ghiChu,
                              Model model) {

        // 1. Đánh dấu đã thanh toán (update trạng thái + hình thức + ghi chú)
        InvoiceUpdateRequest req = new InvoiceUpdateRequest();
        req.setTrangThai(HoaDonService.STATUS_DA_THANH_TOAN);
        req.setHinhThucThanhToan(hinhThucThanhToan);
        req.setGhiChu(ghiChu);
        hoaDonService.update(id, req);

        // 2. Build DTO để in
        HoaDonDetailDto dto = hoaDonService.buildDetail(id);
        HoaDon hd = hoaDonService.findOne(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn"));
        KhachHang kh = hd.getKhachHang();

        model.addAttribute("d", dto);
        model.addAttribute("khTen",   kh.getHoTen());
        model.addAttribute("khPhone", kh.getSoDienThoai());
        model.addAttribute("khMa",    kh.getId() != null ? kh.getId().toString() : "");

        // Trang print sẽ tự window.print() + reload opener + close
        return "hoadon/print";
    }
}
