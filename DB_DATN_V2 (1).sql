CREATE DATABASE DATN_V4
GO
USE DATN_V4
GO
-- Bảng NhanSu: Lưu trữ thông tin nhân viên
CREATE TABLE NhanSu (
  ID_NhanSu INT PRIMARY KEY IDENTITY(1,1),
  HoTen NVARCHAR(255) NOT NULL,
  SoDienThoai VARCHAR(15) NULL,
  Email VARCHAR(255) UNIQUE NULL,
  MatKhau NVARCHAR(255) NOT NULL,
  VaiTro NVARCHAR(50) NOT NULL CHECK (VaiTro IN (N'Bác sĩ', N'Trợ thủ', N'Lễ tân', N'Quản lý')),
  IsActive BIT DEFAULT 1
);
GO
-- Bảng KhachHang: Lưu trữ thông tin khách hàng/bệnh nhân
CREATE TABLE KhachHang (
  ID_KhachHang INT PRIMARY KEY IDENTITY(1,1),
  HoTen NVARCHAR(255) NOT NULL,
  SoDienThoai VARCHAR(15) NOT NULL UNIQUE,
  GioiTinh NVARCHAR(10) NULL CHECK (GioiTinh IN (N'Nam', N'Nữ', N'Khác')),
  NgaySinh DATE NULL,
  DiaChi NVARCHAR(MAX) NULL,
  NgheNghiep NVARCHAR(255) NULL, 
  Email VARCHAR(255) NULL,       
  CCCD VARCHAR(20) NULL,         
  TienSuBenh NVARCHAR(MAX) NULL,
  GhiChu NVARCHAR(MAX) NULL,
  ID_NhanSuTao INT NULL,
  NgayTao DATETIME NOT NULL DEFAULT GETDATE()
);
GO

-- Bảng DichVu: Danh mục các dịch vụ nha khoa
CREATE TABLE DichVu (
  ID_DichVu INT PRIMARY KEY IDENTITY(1,1),
  TenDichVu NVARCHAR(255) NOT NULL UNIQUE,
  DonGia DECIMAL(18, 2) NOT NULL DEFAULT 0
);
GO

-- Bảng LoaiThuoc: Danh mục loại thuốc
CREATE TABLE LoaiThuoc (
    ID_LoaiThuoc INT PRIMARY KEY IDENTITY(1,1),
    TenLoaiThuoc NVARCHAR(255) NOT NULL UNIQUE
);
GO

-- Bảng Thuoc: Danh mục thuốc trong kho
CREATE TABLE Thuoc (
    ID_Thuoc INT PRIMARY KEY IDENTITY(1,1),
    MaThuoc VARCHAR(50) UNIQUE NOT NULL,
    TenThuoc NVARCHAR(255) NOT NULL,
    ID_LoaiThuoc INT NOT NULL,
    SoLuongTon INT NOT NULL DEFAULT 0,
    DonViTinh NVARCHAR(50) NOT NULL,
    GiaBan DECIMAL(18, 2) NULL,
    GhiChu NVARCHAR(MAX) NULL,
    CONSTRAINT FK_Thuoc_LoaiThuoc FOREIGN KEY (ID_LoaiThuoc) REFERENCES LoaiThuoc(ID_LoaiThuoc)
);
GO


-- Bảng LoaiVatTu: Danh mục loại vật tư
CREATE TABLE LoaiVatTu (
    ID_LoaiVatTu INT PRIMARY KEY IDENTITY(1,1),
    TenLoaiVatTu NVARCHAR(255) NOT NULL UNIQUE
);
GO

-- Bảng VatTu: Danh mục vật tư trong kho
CREATE TABLE VatTu (
  ID_VatTu INT PRIMARY KEY IDENTITY(1,1),
  MaVatTu VARCHAR(50) UNIQUE NOT NULL,
  TenVatTu NVARCHAR(255) NOT NULL,
  SoLuongTon INT NOT NULL DEFAULT 0,
  DonViTinh NVARCHAR(50) NOT NULL,
  NhaCungCap NVARCHAR(255) NULL
);
GO

-- Bảng ChiTietLoaiVatTu: Bảng nối giữa VatTu và LoaiVatTu
CREATE TABLE ChiTietLoaiVatTu (
    ID_VatTu INT NOT NULL,
    ID_LoaiVatTu INT NOT NULL,
    PRIMARY KEY (ID_VatTu, ID_LoaiVatTu)
);
GO

-- Bảng LanKham: Ghi nhận các lần khám tổng quát
CREATE TABLE LanKham (
  ID_LanKham INT PRIMARY KEY IDENTITY(1,1),
  ID_KhachHang INT NOT NULL,
  ID_BacSi INT NOT NULL,
  NgayKham DATETIME NOT NULL,
  NoiDungKham NVARCHAR(MAX) NULL,
  ChanDoan NVARCHAR(MAX) NULL,
  KeHoachDieuTri NVARCHAR(MAX) NULL
);
GO

-- Bảng ChiTietDieuTri: Chi tiết các dịch vụ đã thực hiện cho khách hàng
CREATE TABLE ChiTietDieuTri (
  ID_DieuTri INT PRIMARY KEY IDENTITY(1,1),
  ID_KhachHang INT NOT NULL,
  ID_DichVu INT NOT NULL,
  ID_BacSi INT NOT NULL,
  ID_TroThu INT NULL,
  NgayDieuTri DATE NOT NULL,
  RangSo VARCHAR(50) NULL,
  SoLuong INT NOT NULL DEFAULT 1,
  DonGia DECIMAL(18, 2) NOT NULL,
  GiamGia DECIMAL(18, 2) NOT NULL DEFAULT 0,
  ThanhTien AS (ISNULL(SoLuong, 0) * ISNULL(DonGia, 0) - ISNULL(GiamGia, 0)), -- Cột tính toán
  TrangThai NVARCHAR(50) NOT NULL CHECK (TrangThai IN (N'Hoàn thành', N'Đang thực hiện', N'Kế hoạch')),
  NoiDung NVARCHAR(MAX) NULL
);
GO

-- Bảng DonThuoc: Thông tin chung của một đơn thuốc
CREATE TABLE DonThuoc (
  ID_DonThuoc INT PRIMARY KEY IDENTITY(1,1),
  ID_KhachHang INT NOT NULL,
  ID_BacSi INT NOT NULL,
  TenDonThuoc NVARCHAR(255) NULL,
  NgayKeDon DATE NOT NULL,
  GhiChu NVARCHAR(MAX) NULL,
  NgayTao DATETIME NOT NULL DEFAULT GETDATE()
);
GO

-- Bảng ChiTietDonThuoc: Các thuốc cụ thể trong một đơn
CREATE TABLE ChiTietDonThuoc (
  ID_DonThuoc INT NOT NULL,
  ID_Thuoc INT NOT NULL,
  SoLuong INT NOT NULL,
  LieuDung NVARCHAR(255) NOT NULL,
  PRIMARY KEY (ID_DonThuoc, ID_Thuoc)
);
GO

-- Bảng LichHen: Quản lý lịch hẹn của khách hàng
CREATE TABLE LichHen (
    ID_LichHen           INT PRIMARY KEY IDENTITY(1,1),
    ID_KhachHang         INT NOT NULL,
    ID_BacSi             INT NULL,
    ID_NhanVienDatLich   INT NULL,
    ID_DichVu            INT NULL,  -- bệnh nhân chọn dịch vụ khi đặt lịch

    ThoiGianBatDau       DATETIME NOT NULL,
    ThoiGianKetThuc      DATETIME NOT NULL,
    NoiDung              NVARCHAR(MAX) NULL,

    -- Trạng thái KHÔNG còn "Đã xác nhận"
    TrangThai NVARCHAR(50) NOT NULL CHECK (TrangThai IN (
        N'Chờ xác nhận',
        N'Đang khám',
        N'Hoàn thành',
        N'Vắng mặt',
        N'Đã hủy',
        N'Hẹn lại',
        N'Chưa đến',
        N'Đã đến'
    )),

    -- Thời điểm khách check-in & bắt đầu điều trị (phục vụ đồng hồ)
    ThoiGianDen              DATETIME NULL,  -- set khi chuyển sang "Đã đến"
    ThoiGianBatDauDieuTri    DATETIME NULL,  -- set khi chuyển sang "Đang khám"

    GhiChu   NVARCHAR(MAX) NULL,
    LyDoHuy  NVARCHAR(MAX) NULL,
    NgayTao  DATETIME NOT NULL DEFAULT GETDATE(),

    CONSTRAINT FK_LichHen_KhachHang
        FOREIGN KEY (ID_KhachHang) REFERENCES KhachHang(ID_KhachHang),

    CONSTRAINT FK_LichHen_BacSi
        FOREIGN KEY (ID_BacSi) REFERENCES NhanSu(ID_NhanSu),

    CONSTRAINT FK_LichHen_NhanVienDatLich
        FOREIGN KEY (ID_NhanVienDatLich) REFERENCES NhanSu(ID_NhanSu),

    CONSTRAINT FK_LichHen_DichVu
        FOREIGN KEY (ID_DichVu) REFERENCES DichVu(ID_DichVu)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);
GO
ALTER TABLE LichHen
ADD ThoiGianHoanThanh DATETIME NULL;
GO
-- Bảng PhieuThu: Ghi nhận các khoản thu tiền
CREATE TABLE PhieuThu (
  ID_PhieuThu INT PRIMARY KEY IDENTITY(1,1),
  MaPhieu VARCHAR(50) UNIQUE NOT NULL,
  ID_KhachHang INT NOT NULL,
  ID_NguoiTao INT NOT NULL,
  SoTien DECIMAL(18, 2) NOT NULL,
  HinhThucThanhToan NVARCHAR(50) NOT NULL CHECK (HinhThucThanhToan IN (N'Tiền mặt', N'Chuyển khoản', N'Thẻ')),
  NoiDung NVARCHAR(MAX) NULL,
  NgayLap DATETIME NOT NULL,
  TrangThai NVARCHAR(50) NOT NULL CHECK (TrangThai IN (N'Hoàn thành', N'Đã hủy'))
);
GO

-- Bảng ThanhToan_DieuTri: Liên kết giữa phiếu thu và các chi tiết điều trị
CREATE TABLE ThanhToan_DieuTri (
  ID_PhieuThu INT NOT NULL,
  ID_DieuTri INT NOT NULL,
  SoTienPhanBo DECIMAL(18, 2) NOT NULL,
  PRIMARY KEY (ID_PhieuThu, ID_DieuTri)
);
GO

-- Bảng PhieuChi: Ghi nhận các khoản chi của phòng khám
CREATE TABLE PhieuChi (
  ID_PhieuChi INT PRIMARY KEY IDENTITY(1,1),
  MaPhieu VARCHAR(50) UNIQUE NOT NULL,
  ID_NguoiTao INT NOT NULL,
  TenKhoanChi NVARCHAR(255) NOT NULL,
  SoTien DECIMAL(18, 2) NOT NULL,
  NgayLap DATETIME NOT NULL,
  GhiChu NVARCHAR(MAX) NULL
);
GO

-- =================================================================
-- THÊM DỮ LIỆU MẪU
-- =================================================================

-- Bảng NhanSu
INSERT INTO NhanSu (HoTen, SoDienThoai, Email, MatKhau, VaiTro) VALUES
(N'Trần Minh Quang', '0901112222', 'quang.tm@clinic.com', '123', N'Bác sĩ'),
(N'Nguyễn Thị Lan Anh', '0903334444', 'lananh.nt@clinic.com', '123', N'Bác sĩ'),
(N'Lê Thị Hoa', '0905556666', 'hoa.lt@clinic.com', '123', N'Trợ thủ'),
(N'Phạm Văn Cường', '0907778888', 'cuong.pv@clinic.com', '123', N'Trợ thủ'),
(N'Hoàng Thu Trang', '0909990000', 'trang.ht@clinic.com', '123', N'Lễ tân'),
(N'Vũ Đức Tuấn', '0912345678', 'tuan.vd@clinic.com', '123', N'Quản lý');
GO

-- Bảng DichVu
INSERT INTO DichVu (TenDichVu, DonGia) VALUES
(N'Khám và tư vấn', 100000),
(N'Cạo vôi răng siêu âm', 300000),
(N'Trám răng Composite', 400000),
(N'Nhổ răng khôn hàm trên', 1000000),
(N'Nhổ răng khôn hàm dưới', 1500000),
(N'Tẩy trắng răng tại nhà', 1200000),
(N'Bọc răng sứ Zirconia', 4500000);
GO

BEGIN TRAN;

-- Dữ liệu mẫu cho LOAITHUOC
INSERT INTO LoaiThuoc (TenLoaiThuoc) VALUES
 (N'Thuốc tê nha khoa'),
 (N'Kháng sinh nha khoa'),
 (N'Giảm đau - hạ sốt'),
 (N'Chống viêm - giảm phù nề'),
 (N'Sát khuẩn - súc miệng'),
 (N'Fluoride - phòng ngừa sâu răng'),
 (N'Vật liệu tái khoáng men răng'),
 (N'Gây tê bề mặt');

-- Dữ liệu mẫu cho THUOC

-- Thuốc tê nha khoa
INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-TE-001', N'Lidocain 2% 20ml', ID_LoaiThuoc, 120, N'Chai', 85000, N'Thuốc tê tiêm thường dùng'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Thuốc tê nha khoa';

INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-TE-002', N'Articain 4% + Adrenalin 1:100.000 (ống 1.7ml)', ID_LoaiThuoc, 300, N'Ống', 32000, N'Gây tê dẫn truyền/ thâm nhiễm'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Thuốc tê nha khoa';

-- Gây tê bề mặt
INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-GT-001', N'Benzocain 20% gel 30g', ID_LoaiThuoc, 60, N'Tuýp', 95000, N'Gây tê bề mặt trước khi tiêm'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Gây tê bề mặt';

INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-GT-002', N'Lidocain 10% xịt 50ml', ID_LoaiThuoc, 40, N'Chai', 125000, N'Giảm phản xạ nôn, tê bề mặt'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Gây tê bề mặt';

-- Kháng sinh nha khoa
INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-KS-001', N'Amoxicillin 500mg', ID_LoaiThuoc, 800, N'Vỉ', 18000, N'Nhiễm khuẩn răng miệng thường gặp'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Kháng sinh nha khoa';

INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-KS-002', N'Amoxicillin + Clavulanate 875/125mg', ID_LoaiThuoc, 300, N'Vỉ', 42000, N'Nhiễm khuẩn nặng, kháng thuốc'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Kháng sinh nha khoa';

INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-KS-003', N'Azithromycin 500mg', ID_LoaiThuoc, 220, N'Vỉ', 52000, N'Thay thế khi dị ứng penicillin'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Kháng sinh nha khoa';

-- Giảm đau - hạ sốt
INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-GD-001', N'Paracetamol 500mg', ID_LoaiThuoc, 1200, N'Vỉ', 8000, N'Giảm đau sau nhổ răng/ thủ thuật'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Giảm đau - hạ sốt';

INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-GD-002', N'Ibuprofen 400mg', ID_LoaiThuoc, 700, N'Vỉ', 15000, N'Giảm đau răng, viêm tủy'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Giảm đau - hạ sốt';

INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-GD-003', N'Naproxen 250mg', ID_LoaiThuoc, 350, N'Vỉ', 21000, N'Đau mức vừa - nặng'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Giảm đau - hạ sốt';

-- Chống viêm - giảm phù nề
INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-CV-001', N'Dexamethason 4mg', ID_LoaiThuoc, 280, N'Vỉ', 12000, N'Phù nề sau phẫu thuật răng khôn'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Chống viêm - giảm phù nề';

INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-CV-002', N'Alpha Chymotrypsin 21.000 UI', ID_LoaiThuoc, 260, N'Vỉ', 23000, N'Giảm sưng nề'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Chống viêm - giảm phù nề';

-- Sát khuẩn - súc miệng
INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-SK-001', N'Chlorhexidin 0,12% 250ml', ID_LoaiThuoc, 180, N'Chai', 48000, N'Súc miệng sau thủ thuật, kiểm soát mảng bám'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Sát khuẩn - súc miệng';

INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-SK-002', N'Povidon Iod 10% 100ml', ID_LoaiThuoc, 90, N'Chai', 35000, N'Sát khuẩn niêm mạc'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Sát khuẩn - súc miệng';

-- Fluoride - phòng ngừa sâu răng
INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-FL-001', N'NaF Varnish 5% (Sơn Fluoride) 10ml', ID_LoaiThuoc, 55, N'Chai', 265000, N'Phòng sâu răng, đặc biệt trẻ em'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Fluoride - phòng ngừa sâu răng';

INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-FL-002', N'Gel Fluoride 1,23% 100ml', ID_LoaiThuoc, 40, N'Chai', 185000, N'Điều trị dự phòng định kỳ'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Fluoride - phòng ngừa sâu răng';

-- Vật liệu tái khoáng men răng
INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-TM-001', N'CPP-ACP Paste 35g', ID_LoaiThuoc, 30, N'Tuýp', 315000, N'Tái khoáng men sau tẩy trắng/ ê buốt'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Vật liệu tái khoáng men răng';

INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-TM-002', N'Calcium Phosphate Varnish 10ml', ID_LoaiThuoc, 25, N'Chai', 298000, N'Hỗ trợ khoáng hoá men'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Vật liệu tái khoáng men răng';

-- Bổ sung thêm một số mặt hàng thông dụng
INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-GD-004', N'Paracetamol + Codein 500/30mg', ID_LoaiThuoc, 140, N'Vỉ', 26000, N'Đau sau nhổ răng mức vừa-nặng'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Giảm đau - hạ sốt';

INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-KS-004', N'Clindamycin 300mg', ID_LoaiThuoc, 180, N'Vỉ', 39000, N'Nhiễm khuẩn răng miệng; dị ứng penicillin'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Kháng sinh nha khoa';

INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-CV-003', N'Prednisolon 5mg', ID_LoaiThuoc, 260, N'Vỉ', 9000, N'Giảm viêm ngắn hạn'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Chống viêm - giảm phù nề';

INSERT INTO Thuoc (MaThuoc, TenThuoc, ID_LoaiThuoc, SoLuongTon, DonViTinh, GiaBan, GhiChu)
SELECT 'TH-SK-003', N'Chlorhexidin 0,2% 250ml', ID_LoaiThuoc, 120, N'Chai', 52000, N'Nồng độ cao hơn, dùng ngắn ngày'
FROM LoaiThuoc WHERE TenLoaiThuoc = N'Sát khuẩn - súc miệng';

COMMIT;

-- Bảng LoaiVatTu & VatTu & ChiTietLoaiVatTu
INSERT INTO LoaiVatTu(TenLoaiVatTu) VALUES (N'Vật tư tiêu hao'), (N'Vật liệu trám răng');
INSERT INTO VatTu (MaVatTu, TenVatTu, SoLuongTon, DonViTinh, NhaCungCap) VALUES
('VT001', N'Găng tay y tế', 20, N'Hộp', N'ABC Medical'),
('VT002', N'Khẩu trang y tế 4 lớp', 50, N'Hộp', N'DEF Pharma'),
('VT003', N'Composite trám Filtek Z250', 15, N'Tuýp', N'3M');
INSERT INTO ChiTietLoaiVatTu(ID_VatTu, ID_LoaiVatTu) VALUES (1, 1), (2, 1), (3, 2);
GO

-- Bảng KhachHang
INSERT INTO KhachHang (HoTen, SoDienThoai, GioiTinh, NgaySinh, DiaChi, NgheNghiep, Email, CCCD, ID_NhanSuTao, NgayTao) VALUES
(N'Nguyễn Văn An', '0987654321', N'Nam', '1990-05-15', N'123 Đường Láng, Đống Đa, Hà Nội', N'Kỹ sư phần mềm', 'an.nguyen@email.com', '001190123456', 5, '2025-08-10'),
(N'Trần Thị Bích', '0912345678', N'Nữ', '1995-11-20', N'456 Nguyễn Trãi, Thanh Xuân, Hà Nội', N'Chuyên viên marketing', 'bich.tran@email.com', '001295654321', 5, '2025-08-20'),
(N'Lê Hoàng Cường', '0934567890', N'Nam', '1988-01-30', N'789 Minh Khai, Hai Bà Trưng, Hà Nội', N'Giáo viên', 'cuong.le@email.com', '001088112233', 5, '2025-09-01'),
(N'Phạm Thị Dung', '0978112233', N'Nữ', '2000-07-25', N'101 Cầu Giấy, Cầu Giấy, Hà Nội', N'Sinh viên', 'dung.pham@email.com', '001300445566', 5, '2025-09-02'),
(N'Hoàng Văn Em', '0965432109', N'Nam', '1992-03-12', N'212 Bạch Mai, Hai Bà Trưng, Hà Nội', N'Nhân viên văn phòng', 'em.hoang@email.com', '001192778899', 5, '2025-09-04');
GO

-- Lịch sử điều trị, hẹn, thanh toán
-- KHÁCH HÀNG 1: Nguyễn Văn An (ID=1)
INSERT INTO ChiTietDieuTri (ID_KhachHang, ID_DichVu, ID_BacSi, ID_TroThu, NgayDieuTri, RangSo, SoLuong, DonGia, GiamGia, TrangThai) VALUES
(1, 3, 1, 3, '2025-08-15', '16', 1, 400000, 0, N'Hoàn thành'),
(1, 3, 1, 3, '2025-08-15', '26', 1, 400000, 50000, N'Hoàn thành');
INSERT INTO PhieuThu(MaPhieu, ID_KhachHang, ID_NguoiTao, SoTien, HinhThucThanhToan, NgayLap, TrangThai) VALUES ('PT00001', 1, 5, 750000, N'Tiền mặt', '2025-08-15 10:30:00', N'Hoàn thành');
INSERT INTO ThanhToan_DieuTri(ID_PhieuThu, ID_DieuTri, SoTienPhanBo) VALUES (1, 1, 400000), (1, 2, 350000);
INSERT INTO LichHen (ID_KhachHang, ID_BacSi, ID_NhanVienDatLich, ThoiGianBatDau, ThoiGianKetThuc, NoiDung, TrangThai) VALUES
(1, 1, 5, '2025-08-15 09:00:00', '2025-08-15 10:00:00', N'Trám 2 răng sâu', N'Hoàn thành');
GO

-- KHÁCH HÀNG 2: Trần Thị Bích (ID=2)
INSERT INTO ChiTietDieuTri (ID_KhachHang, ID_DichVu, ID_BacSi, ID_TroThu, NgayDieuTri, RangSo, SoLuong, DonGia, GiamGia, TrangThai) VALUES
(2, 4, 2, 4, '2025-08-22', '18', 1, 1000000, 100000, N'Hoàn thành');
INSERT INTO PhieuThu(MaPhieu, ID_KhachHang, ID_NguoiTao, SoTien, HinhThucThanhToan, NgayLap, TrangThai) VALUES ('PT00002', 2, 5, 900000, N'Chuyển khoản', '2025-08-22 15:00:00', N'Hoàn thành');
INSERT INTO ThanhToan_DieuTri(ID_PhieuThu, ID_DieuTri, SoTienPhanBo) VALUES (2, 3, 900000);
INSERT INTO DonThuoc(ID_KhachHang, ID_BacSi, NgayKeDon) VALUES (2, 2, '2025-08-22');
INSERT INTO ChiTietDonThuoc(ID_DonThuoc, ID_Thuoc, SoLuong, LieuDung) VALUES (1, 1, 10, N'Sáng 1 viên, tối 1 viên sau ăn'), (1, 2, 10, N'Uống khi đau, cách nhau 4-6 tiếng');
INSERT INTO LichHen (ID_KhachHang, ID_BacSi, ID_NhanVienDatLich, ThoiGianBatDau, ThoiGianKetThuc, NoiDung, TrangThai) VALUES
(2, 2, 5, '2025-08-22 14:00:00', '2025-08-22 15:00:00', N'Nhổ răng khôn 18', N'Hoàn thành'),
(2, 2, 5, '2025-09-08 10:00:00', '2025-09-08 10:30:00', N'Tái khám sau nhổ răng', N'Hoàn thành');
GO

-- KHÁCH HÀNG 3: Lê Hoàng Cường (ID=3)
INSERT INTO ChiTietDieuTri (ID_KhachHang, ID_DichVu, ID_BacSi, ID_TroThu, NgayDieuTri, SoLuong, DonGia, GiamGia, TrangThai) VALUES
(3, 2, 1, 3, '2025-09-01', 1, 300000, 0, N'Hoàn thành');
INSERT INTO PhieuThu(MaPhieu, ID_KhachHang, ID_NguoiTao, SoTien, HinhThucThanhToan, NgayLap, TrangThai) VALUES ('PT00003', 3, 5, 300000, N'Thẻ', '2025-09-01 11:00:00', N'Hoàn thành');
INSERT INTO ThanhToan_DieuTri(ID_PhieuThu, ID_DieuTri, SoTienPhanBo) VALUES (3, 4, 300000);
GO

-- CÁC LỊCH HẸN KHÁC
INSERT INTO LichHen (ID_KhachHang, ID_BacSi, ID_NhanVienDatLich, ThoiGianBatDau, ThoiGianKetThuc, NoiDung, TrangThai) VALUES
(2, 2, 5, '2025-08-22 14:00:00', '2025-08-22 15:00:00', N'Nhổ răng khôn 18', N'Hoàn thành'),
(2, 2, 5, '2025-09-08 10:00:00', '2025-09-08 10:30:00', N'Tái khám sau nhổ răng', N'Chưa đến');
GO

-- Bảng PhieuChi
INSERT INTO PhieuChi (MaPhieu, ID_NguoiTao, TenKhoanChi, SoTien, NgayLap) VALUES
('PC00001', 6, N'Trả lương nhân viên tháng 08/2025', 80000000, '2025-09-01 17:00:00'),
('PC00002', 6, N'Thanh toán tiền điện nước', 5000000, '2025-09-03 11:00:00'),
('PC00003', 6, N'Nhập vật tư từ ABC Medical', 15000000, '2025-09-05 09:00:00');
GO

-- =================================================================
-- RÀNG BUỘC KHÓA NGOẠI (FOREIGN KEY)
-- =================================================================

ALTER TABLE KhachHang ADD CONSTRAINT FK_KhachHang_NhanSu FOREIGN KEY (ID_NhanSuTao) REFERENCES NhanSu(ID_NhanSu);
GO
ALTER TABLE LanKham ADD CONSTRAINT FK_LanKham_KhachHang FOREIGN KEY (ID_KhachHang) REFERENCES KhachHang(ID_KhachHang);
GO
ALTER TABLE LanKham ADD CONSTRAINT FK_LanKham_BacSi FOREIGN KEY (ID_BacSi) REFERENCES NhanSu(ID_NhanSu);
GO
ALTER TABLE ChiTietDieuTri ADD CONSTRAINT FK_DieuTri_KhachHang FOREIGN KEY (ID_KhachHang) REFERENCES KhachHang(ID_KhachHang);
GO
ALTER TABLE ChiTietDieuTri ADD CONSTRAINT FK_DieuTri_DichVu FOREIGN KEY (ID_DichVu) REFERENCES DichVu(ID_DichVu);
GO
ALTER TABLE ChiTietDieuTri ADD CONSTRAINT FK_DieuTri_BacSi FOREIGN KEY (ID_BacSi) REFERENCES NhanSu(ID_NhanSu);
GO
ALTER TABLE ChiTietDieuTri ADD CONSTRAINT FK_DieuTri_TroThu FOREIGN KEY (ID_TroThu) REFERENCES NhanSu(ID_NhanSu);
GO
ALTER TABLE DonThuoc ADD CONSTRAINT FK_DonThuoc_KhachHang FOREIGN KEY (ID_KhachHang) REFERENCES KhachHang(ID_KhachHang);
GO
ALTER TABLE DonThuoc ADD CONSTRAINT FK_DonThuoc_BacSi FOREIGN KEY (ID_BacSi) REFERENCES NhanSu(ID_NhanSu);
GO
ALTER TABLE ChiTietDonThuoc ADD CONSTRAINT FK_CTDT_DonThuoc FOREIGN KEY (ID_DonThuoc) REFERENCES DonThuoc(ID_DonThuoc);
GO
ALTER TABLE ChiTietDonThuoc ADD CONSTRAINT FK_CTDT_Thuoc FOREIGN KEY (ID_Thuoc) REFERENCES Thuoc(ID_Thuoc);
GO
ALTER TABLE ChiTietLoaiVatTu ADD CONSTRAINT FK_CTVT_VatTu FOREIGN KEY (ID_VatTu) REFERENCES VatTu(ID_VatTu);
GO
ALTER TABLE ChiTietLoaiVatTu ADD CONSTRAINT FK_CTVT_LoaiVatTu FOREIGN KEY (ID_LoaiVatTu) REFERENCES LoaiVatTu(ID_LoaiVatTu);
GO
ALTER TABLE LichHen ADD CONSTRAINT FK_LichHen_KhachHang FOREIGN KEY (ID_KhachHang) REFERENCES KhachHang(ID_KhachHang);
GO
ALTER TABLE LichHen ADD CONSTRAINT FK_LichHen_BacSi FOREIGN KEY (ID_BacSi) REFERENCES NhanSu(ID_NhanSu);
GO
ALTER TABLE LichHen ADD CONSTRAINT FK_LichHen_NhanVienDatLich FOREIGN KEY (ID_NhanVienDatLich) REFERENCES NhanSu(ID_NhanSu);
GO
ALTER TABLE PhieuThu ADD CONSTRAINT FK_PhieuThu_KhachHang FOREIGN KEY (ID_KhachHang) REFERENCES KhachHang(ID_KhachHang);
GO
ALTER TABLE PhieuThu ADD CONSTRAINT FK_PhieuThu_NguoiTao FOREIGN KEY (ID_NguoiTao) REFERENCES NhanSu(ID_NhanSu);
GO
ALTER TABLE ThanhToan_DieuTri ADD CONSTRAINT FK_TTDT_PhieuThu FOREIGN KEY (ID_PhieuThu) REFERENCES PhieuThu(ID_PhieuThu);
GO
ALTER TABLE ThanhToan_DieuTri ADD CONSTRAINT FK_TTDT_DieuTri FOREIGN KEY (ID_DieuTri) REFERENCES ChiTietDieuTri(ID_DieuTri);
GO
ALTER TABLE PhieuChi ADD CONSTRAINT FK_PhieuChi_NguoiTao FOREIGN KEY (ID_NguoiTao) REFERENCES NhanSu(ID_NhanSu);
GO
/* =======================================================================
   [ADD] PHÂN HỆ HÓA ĐƠN (append sau phần FK ở script cũ)
   ======================================================================= */

-- [ADD] 1) Bảng HoaDon
IF OBJECT_ID('dbo.HoaDon','U') IS NOT NULL
    DROP TABLE dbo.HoaDon;
GO

CREATE TABLE dbo.HoaDon (
  ID_HoaDon INT IDENTITY(1,1) PRIMARY KEY,
  MaHoaDon VARCHAR(30) NOT NULL UNIQUE,
  ID_KhachHang INT NOT NULL,
  ID_NguoiTao INT NOT NULL,
  NgayLap DATETIME2 NOT NULL,
  HinhThucThanhToan NVARCHAR(50) NOT NULL,
  GhiChu NVARCHAR(MAX) NULL,
  TrangThai NVARCHAR(50) NOT NULL,
  SoTien DECIMAL(18,2) NOT NULL DEFAULT 0,
  CONSTRAINT FK_HoaDon_KhachHang FOREIGN KEY (ID_KhachHang) REFERENCES dbo.KhachHang(ID_KhachHang),
  CONSTRAINT FK_HoaDon_NguoiTao   FOREIGN KEY (ID_NguoiTao)   REFERENCES dbo.NhanSu(ID_NhanSu)
);
GO

-- [ADD] 2) DEFAULT & CHECK an toàn (tránh lỗi cú pháp LIKE với [0-9])
IF NOT EXISTS (SELECT 1 FROM sys.default_constraints WHERE name = 'DF_HoaDon_NgayLap')
  ALTER TABLE dbo.HoaDon ADD CONSTRAINT DF_HoaDon_NgayLap DEFAULT SYSDATETIME() FOR NgayLap;

IF NOT EXISTS (SELECT 1 FROM sys.default_constraints WHERE name = 'DF_HoaDon_TrangThai')
  ALTER TABLE dbo.HoaDon ADD CONSTRAINT DF_HoaDon_TrangThai DEFAULT N'Đang xử lý' FOR TrangThai;

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_HoaDon_HTTT')
  ALTER TABLE dbo.HoaDon ADD CONSTRAINT CK_HoaDon_HTTT
  CHECK (HinhThucThanhToan IN (N'Tiền mặt', N'Chuyển khoản', N'Thẻ'));

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_HoaDon_TrangThai')
  ALTER TABLE dbo.HoaDon ADD CONSTRAINT CK_HoaDon_TrangThai
  CHECK (TrangThai IN (N'Đang xử lý', N'Đã thanh toán', N'Hủy'));

-- [ADD] Kiểm tra “khung” mã HĐ: HD_ddMMyyyy_XXXXX  (17 ký tự, vị trí '_' chuẩn)
IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_HoaDon_MaHoaDon_Format')
  ALTER TABLE dbo.HoaDon DROP CONSTRAINT CK_HoaDon_MaHoaDon_Format;
ALTER TABLE dbo.HoaDon ADD CONSTRAINT CK_HoaDon_MaHoaDon_Format
CHECK (
  LEFT(MaHoaDon, 3) = 'HD_' AND      -- 'HD_'
  LEN(MaHoaDon) = 17 AND              -- tổng chiều dài
  SUBSTRING(MaHoaDon, 12, 1) = '_'    -- dấu '_' thứ hai ở vị trí 12
);
GO

-- [ADD] 3) Thêm cột liên kết hóa đơn vào bảng ChiTietDieuTri
IF COL_LENGTH('dbo.ChiTietDieuTri','ID_HoaDon') IS NULL
  ALTER TABLE dbo.ChiTietDieuTri ADD ID_HoaDon INT NULL;
GO

-- [ADD] 4) FK ChiTietDieuTri -> HoaDon: ON DELETE SET NULL (xóa HĐ -> trả về “chưa thanh toán”)
IF EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = 'FK_ChiTietDieuTri_HoaDon')
  ALTER TABLE dbo.ChiTietDieuTri DROP CONSTRAINT FK_ChiTietDieuTri_HoaDon;
ALTER TABLE dbo.ChiTietDieuTri
  ADD CONSTRAINT FK_ChiTietDieuTri_HoaDon
  FOREIGN KEY (ID_HoaDon) REFERENCES dbo.HoaDon(ID_HoaDon)
  ON DELETE SET NULL;
GO

-- [ADD] 5) Index phục vụ tab & lọc
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_ChiTietDieuTri_Unpaid')
  CREATE INDEX IX_ChiTietDieuTri_Unpaid
    ON dbo.ChiTietDieuTri(ID_KhachHang, NgayDieuTri)
    WHERE ID_HoaDon IS NULL;

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_ChiTietDieuTri_ID_HoaDon')
  CREATE INDEX IX_ChiTietDieuTri_ID_HoaDon ON dbo.ChiTietDieuTri(ID_HoaDon);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_HoaDon_KhachHang_NgayLap')
  CREATE INDEX IX_HoaDon_KhachHang_NgayLap ON dbo.HoaDon(ID_KhachHang, NgayLap DESC);
GO

-- [ADD] 6) Trigger tự động cập nhật SoTien hóa đơn khi gắn/bỏ dòng điều trị
IF OBJECT_ID('dbo.trg_HoaDon_AutoUpdateSoTien','TR') IS NOT NULL
  DROP TRIGGER dbo.trg_HoaDon_AutoUpdateSoTien;
GO
CREATE TRIGGER dbo.trg_HoaDon_AutoUpdateSoTien
ON dbo.ChiTietDieuTri
AFTER INSERT, UPDATE, DELETE
AS
BEGIN
  SET NOCOUNT ON;

  ;WITH Affected AS (
    SELECT ID_HoaDon FROM inserted WHERE ID_HoaDon IS NOT NULL
    UNION
    SELECT ID_HoaDon FROM deleted  WHERE ID_HoaDon IS NOT NULL
  )
  UPDATE h
    SET SoTien = ISNULL(x.TongThanhTien, 0)
  FROM dbo.HoaDon h
  JOIN (
      SELECT dt.ID_HoaDon, SUM(dt.ThanhTien) AS TongThanhTien
      FROM dbo.ChiTietDieuTri dt
      WHERE dt.ID_HoaDon IN (SELECT ID_HoaDon FROM Affected)
      GROUP BY dt.ID_HoaDon
  ) x ON x.ID_HoaDon = h.ID_HoaDon;
END
GO

-- [ADD] 7) View xem chi tiết hóa đơn (phục vụ modal “Xem chi tiết hóa đơn”)
IF OBJECT_ID('dbo.v_HoaDonChiTiet','V') IS NOT NULL
  DROP VIEW dbo.v_HoaDonChiTiet;
GO
CREATE VIEW dbo.v_HoaDonChiTiet AS
SELECT
  h.ID_HoaDon, h.MaHoaDon, h.NgayLap, h.HinhThucThanhToan, h.TrangThai, h.GhiChu, h.SoTien,
  kh.ID_KhachHang, kh.HoTen AS TenKhachHang,
  dt.ID_DieuTri, dt.NgayDieuTri, dt.RangSo, dv.TenDichVu,
  dt.SoLuong, dt.DonGia, dt.GiamGia, dt.ThanhTien
FROM dbo.HoaDon h
JOIN dbo.KhachHang kh ON kh.ID_KhachHang = h.ID_KhachHang
LEFT JOIN dbo.ChiTietDieuTri dt ON dt.ID_HoaDon = h.ID_HoaDon
LEFT JOIN dbo.DichVu dv ON dv.ID_DichVu = dt.ID_DichVu;
GO

-- [ADD] 8) View danh sách “chưa thanh toán” (dễ bind vào tab “Hóa đơn chưa thanh toán”)
IF OBJECT_ID('dbo.v_DieuTri_ChuaThanhToan','V') IS NOT NULL
  DROP VIEW dbo.v_DieuTri_ChuaThanhToan;
GO
CREATE VIEW dbo.v_DieuTri_ChuaThanhToan AS
SELECT
  dt.ID_DieuTri,
  dt.ID_KhachHang,
  kh.HoTen AS TenKhachHang,
  dt.NgayDieuTri,
  dt.RangSo,
  dv.TenDichVu,
  dt.SoLuong, dt.DonGia, dt.GiamGia, dt.ThanhTien,
  dt.TrangThai
FROM dbo.ChiTietDieuTri dt
JOIN dbo.KhachHang kh ON kh.ID_KhachHang = dt.ID_KhachHang
JOIN dbo.DichVu dv ON dv.ID_DichVu = dt.ID_DichVu
WHERE dt.ID_HoaDon IS NULL;
GO
INSERT INTO HoaDon (MaHoaDon, ID_KhachHang, ID_NguoiTao, NgayLap, HinhThucThanhToan, GhiChu, TrangThai, SoTien)
VALUES 
('HD_04112025_12345', 1, 6, SYSDATETIME(), N'Tiền mặt', N'Hóa đơn test KH 1', N'Đang xử lý', 0),
('HD_04112025_67890', 2, 6, SYSDATETIME(), N'Chuyển khoản', N'Hóa đơn test KH 2', N'Đang xử lý', 0);
GO

-- Gắn 1 vài dòng điều trị vào hóa đơn 1 & 2
UPDATE ChiTietDieuTri
SET ID_HoaDon = 1
WHERE ID_KhachHang = 1 AND ID_DieuTri IN (1,2);

UPDATE ChiTietDieuTri
SET ID_HoaDon = 2
WHERE ID_KhachHang = 2 AND ID_DieuTri = 3;
GO
-- Bổ sung thông tin hành chính & chuyên môn cho NhanSu
IF COL_LENGTH('dbo.NhanSu', 'NgayVaoLam') IS NULL
    ALTER TABLE dbo.NhanSu ADD NgayVaoLam DATE NULL;
GO

IF COL_LENGTH('dbo.NhanSu', 'LuongCoBan') IS NULL
    ALTER TABLE dbo.NhanSu ADD LuongCoBan DECIMAL(18,2) NULL;
GO

IF COL_LENGTH('dbo.NhanSu', 'TyLeHoaHong') IS NULL
    ALTER TABLE dbo.NhanSu ADD TyLeHoaHong DECIMAL(5,2) NULL;
GO

IF COL_LENGTH('dbo.NhanSu', 'ChuyenKhoa') IS NULL
    ALTER TABLE dbo.NhanSu ADD ChuyenKhoa NVARCHAR(255) NULL;
GO

IF COL_LENGTH('dbo.NhanSu', 'NamKinhNghiem') IS NULL
    ALTER TABLE dbo.NhanSu ADD NamKinhNghiem INT NULL;
GO

IF COL_LENGTH('dbo.NhanSu', 'ChungChi') IS NULL
    ALTER TABLE dbo.NhanSu ADD ChungChi NVARCHAR(MAX) NULL;
GO


-- Bảng lịch làm theo ngày/giờ của nhân sự
IF OBJECT_ID('dbo.LichLamNhanSu','U') IS NULL
BEGIN
    CREATE TABLE dbo.LichLamNhanSu (
        ID_LichLam INT IDENTITY(1,1) PRIMARY KEY,
        ID_NhanSu INT NOT NULL,
        Ngay DATE NOT NULL,
        GioBatDau TIME(0) NOT NULL,
        GioKetThuc TIME(0) NOT NULL,
        LoaiCa NVARCHAR(20) NOT NULL CHECK (LoaiCa IN (N'LamViec', N'Nghi', N'LamThem')),
        GhiChu NVARCHAR(MAX) NULL,
        CONSTRAINT FK_LichLamNhanSu_NhanSu FOREIGN KEY (ID_NhanSu)
            REFERENCES dbo.NhanSu(ID_NhanSu)
    );
END
GO

-- ====== BỔ SUNG THÔNG TIN HÀNH CHÍNH & CHUYÊN MÔN CHO NHÂN SỰ ======
-- Bác sĩ 1: Trần Minh Quang
UPDATE NhanSu
SET 
    NgayVaoLam    = '2023-01-05',
    LuongCoBan    = 25000000,
    TyLeHoaHong   = 10,                     -- 10%
    ChuyenKhoa    = N'Nha khoa tổng quát',
    NamKinhNghiem = 7,
    ChungChi      = N'Chứng chỉ Implant nâng cao
Chứng chỉ chỉnh nha căn bản'
WHERE HoTen = N'Trần Minh Quang';

-- Bác sĩ 2: Nguyễn Thị Lan Anh
UPDATE NhanSu
SET 
    NgayVaoLam    = '2024-03-10',
    LuongCoBan    = 23000000,
    TyLeHoaHong   = 8,
    ChuyenKhoa    = N'Nha khoa thẩm mỹ',
    NamKinhNghiem = 5,
    ChungChi      = N'Chứng chỉ phục hình sứ
Khóa đào tạo tẩy trắng răng chuyên sâu'
WHERE HoTen = N'Nguyễn Thị Lan Anh';

-- Trợ thủ 1: Lê Thị Hoa
UPDATE NhanSu
SET 
    NgayVaoLam    = '2024-06-01',
    LuongCoBan    = 9000000,
    TyLeHoaHong   = 0,
    ChuyenKhoa    = N'Trợ thủ ghế nha khoa',
    NamKinhNghiem = 2,
    ChungChi      = N'Khóa trợ thủ nha khoa cơ bản'
WHERE HoTen = N'Lê Thị Hoa';

-- Trợ thủ 2: Phạm Văn Cường
UPDATE NhanSu
SET 
    NgayVaoLam    = '2023-11-15',
    LuongCoBan    = 10000000,
    TyLeHoaHong   = 0,
    ChuyenKhoa    = N'Trợ thủ phẫu thuật',
    NamKinhNghiem = 3,
    ChungChi      = N'Chứng chỉ kiểm soát vô khuẩn'
WHERE HoTen = N'Phạm Văn Cường';

-- Lễ tân: Hoàng Thu Trang
UPDATE NhanSu
SET 
    NgayVaoLam    = '2025-01-02',
    LuongCoBan    = 8000000,
    TyLeHoaHong   = 0,
    ChuyenKhoa    = N'Lễ tân phòng khám',
    NamKinhNghiem = 1,
ChungChi      = N'Khóa chăm sóc khách hàng'
WHERE HoTen = N'Hoàng Thu Trang';

-- Quản lý: Vũ Đức Tuấn
UPDATE NhanSu
SET 
    NgayVaoLam    = '2022-09-01',
    LuongCoBan    = 30000000,
    TyLeHoaHong   = 0,
    ChuyenKhoa    = N'Quản lý phòng khám',
    NamKinhNghiem = 8,
    ChungChi      = N'Chứng chỉ quản trị cơ sở y tế
Khóa quản lý tài chính phòng khám'
WHERE HoTen = N'Vũ Đức Tuấn';

GO

/* ==========================================================
   PHÂN HỆ DỊCH VỤ – LOẠI DỊCH VỤ + MỞ RỘNG DICHVU + LỊCH SỬ GIÁ
   (Đặt đoạn này ở CUỐI file sau khi đã tạo xong các bảng gốc)
   ========================================================== */

--------------------------------------------------------------
-- 1) BẢNG LOAIDICHVU
--------------------------------------------------------------
IF OBJECT_ID('dbo.LoaiDichVu','U') IS NULL
BEGIN
    CREATE TABLE dbo.LoaiDichVu (
        ID_LoaiDichVu INT IDENTITY(1,1) PRIMARY KEY,
        TenLoaiDichVu NVARCHAR(255) NOT NULL UNIQUE,
        MoTa NVARCHAR(MAX) NULL,
        ThuTu INT NULL,
        IsActive BIT NOT NULL DEFAULT 1
    );
END;
GO

-- Seed dữ liệu cho LoaiDichVu (khớp dropdown trên UI)
IF NOT EXISTS (SELECT 1 FROM dbo.LoaiDichVu)
BEGIN
    INSERT INTO dbo.LoaiDichVu (TenLoaiDichVu, MoTa, ThuTu) VALUES
    (N'Khám & tư vấn',          N'Khám tổng quát, tư vấn kế hoạch điều trị', 1),
    (N'Điều trị phục hồi',      N'Cạo vôi, trám răng, điều trị tủy...',      2),
    (N'Phẫu thuật / Nhổ răng',  N'Nhổ răng khôn, tiểu phẫu',                 3),
    (N'Thẩm mỹ răng',           N'Bọc sứ, tẩy trắng, veneer...',             4);
END;
GO

--------------------------------------------------------------
-- 2) BỔ SUNG CỘT CHO BẢNG DICHVU
--------------------------------------------------------------

-- Thêm cột ID_LoaiDichVu (FK)
IF COL_LENGTH('dbo.DichVu','ID_LoaiDichVu') IS NULL
    ALTER TABLE dbo.DichVu ADD ID_LoaiDichVu INT NULL;
GO

-- Thời lượng (phút)
IF COL_LENGTH('dbo.DichVu','ThoiLuongPhut') IS NULL
    ALTER TABLE dbo.DichVu ADD ThoiLuongPhut INT NULL;
GO

-- Trạng thái (Hoạt động / Ngưng sử dụng)
IF COL_LENGTH('dbo.DichVu','TrangThai') IS NULL
    ALTER TABLE dbo.DichVu ADD TrangThai NVARCHAR(50) NULL;
GO

-- Mô tả ngắn
IF COL_LENGTH('dbo.DichVu','MoTaNgan') IS NULL
    ALTER TABLE dbo.DichVu ADD MoTaNgan NVARCHAR(255) NULL;
GO

-- Mô tả chi tiết
IF COL_LENGTH('dbo.DichVu','MoTaChiTiet') IS NULL
    ALTER TABLE dbo.DichVu ADD MoTaChiTiet NVARCHAR(MAX) NULL;
GO

-- Cờ hiển thị nhanh (pin lên UI)
IF COL_LENGTH('dbo.DichVu','HienThiNhanh') IS NULL
    ALTER TABLE dbo.DichVu ADD HienThiNhanh BIT NULL;
GO

-- Ngày tạo
IF COL_LENGTH('dbo.DichVu','NgayTao') IS NULL
    ALTER TABLE dbo.DichVu ADD NgayTao DATETIME2 NULL;
GO

-- Ngày cập nhật
IF COL_LENGTH('dbo.DichVu','NgayCapNhat') IS NULL
    ALTER TABLE dbo.DichVu ADD NgayCapNhat DATETIME2 NULL;
GO

--------------------------------------------------------------
-- 3) GÁN GIÁ TRỊ MẶC ĐỊNH CHO DỮ LIỆU HIỆN CÓ
--------------------------------------------------------------

-- Gán TrangThai mặc định cho các dòng hiện có
UPDATE dbo.DichVu
SET TrangThai = N'Hoạt động'
WHERE TrangThai IS NULL;
GO

-- Gán HienThiNhanh = 0 nếu đang NULL
UPDATE dbo.DichVu
SET HienThiNhanh = 0
WHERE HienThiNhanh IS NULL;
GO

-- Gán NgayTao / NgayCapNhat cho dữ liệu cũ nếu đang NULL
UPDATE dbo.DichVu
SET 
    NgayTao = ISNULL(NgayTao, SYSDATETIME()),
    NgayCapNhat = ISNULL(NgayCapNhat, SYSDATETIME());
GO

-- Gán ThoiLuongPhut demo theo tên dịch vụ
UPDATE dbo.DichVu
SET ThoiLuongPhut = CASE TenDichVu
    WHEN N'Khám và tư vấn'           THEN 20
    WHEN N'Cạo vôi răng siêu âm'     THEN 40
    WHEN N'Trám răng Composite'      THEN 45
    WHEN N'Nhổ răng khôn hàm trên'   THEN 60
    WHEN N'Nhổ răng khôn hàm dưới'   THEN 75
    WHEN N'Tẩy trắng răng tại nhà'   THEN 90
    WHEN N'Bọc răng sứ Zirconia'     THEN 120
    ELSE 30
END
WHERE ThoiLuongPhut IS NULL;
GO

-- Gán ID_LoaiDichVu cho các dịch vụ demo theo tên
UPDATE dv
SET dv.ID_LoaiDichVu = ldv.ID_LoaiDichVu
FROM dbo.DichVu dv
JOIN dbo.LoaiDichVu ldv
    ON (
           (dv.TenDichVu = N'Khám và tư vấn'          AND ldv.TenLoaiDichVu = N'Khám & tư vấn')
        OR (dv.TenDichVu = N'Cạo vôi răng siêu âm'    AND ldv.TenLoaiDichVu = N'Điều trị phục hồi')
        OR (dv.TenDichVu = N'Trám răng Composite'     AND ldv.TenLoaiDichVu = N'Điều trị phục hồi')
        OR (dv.TenDichVu = N'Nhổ răng khôn hàm trên'  AND ldv.TenLoaiDichVu = N'Phẫu thuật / Nhổ răng')
        OR (dv.TenDichVu = N'Nhổ răng khôn hàm dưới'  AND ldv.TenLoaiDichVu = N'Phẫu thuật / Nhổ răng')
        OR (dv.TenDichVu = N'Tẩy trắng răng tại nhà'  AND ldv.TenLoaiDichVu = N'Thẩm mỹ răng')
        OR (dv.TenDichVu = N'Bọc răng sứ Zirconia'    AND ldv.TenLoaiDichVu = N'Thẩm mỹ răng')
       );
GO

--------------------------------------------------------------
-- 4) RÀNG BUỘC FK + CHECK + DEFAULT CHO DICHVU
--------------------------------------------------------------

-- FK DichVu -> LoaiDichVu
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = 'FK_DichVu_LoaiDichVu')
BEGIN
    ALTER TABLE dbo.DichVu
    ADD CONSTRAINT FK_DichVu_LoaiDichVu
        FOREIGN KEY (ID_LoaiDichVu) REFERENCES dbo.LoaiDichVu(ID_LoaiDichVu);
END;
GO

-- CHECK trạng thái chỉ cho phép 2 giá trị
IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_DichVu_TrangThai')
BEGIN
    ALTER TABLE dbo.DichVu DROP CONSTRAINT CK_DichVu_TrangThai;
END;
GO

ALTER TABLE dbo.DichVu
ADD CONSTRAINT CK_DichVu_TrangThai
CHECK (TrangThai IN (N'Hoạt động', N'Ngưng sử dụng'));
GO

-- DEFAULT cho TrangThai
DECLARE @dfTrangThai NVARCHAR(128);
SELECT @dfTrangThai = dc.name
FROM sys.default_constraints dc
JOIN sys.columns c ON dc.parent_object_id = c.object_id AND dc.parent_column_id = c.column_id
WHERE dc.parent_object_id = OBJECT_ID('dbo.DichVu')
  AND c.name = 'TrangThai';

IF @dfTrangThai IS NOT NULL
BEGIN
    DECLARE @sqlDropDfTrangThai NVARCHAR(4000) =
        N'ALTER TABLE dbo.DichVu DROP CONSTRAINT ' + QUOTENAME(@dfTrangThai) + ';';
    EXEC (@sqlDropDfTrangThai);
END;
GO

ALTER TABLE dbo.DichVu
ADD CONSTRAINT DF_DichVu_TrangThai
DEFAULT N'Hoạt động' FOR TrangThai;
GO

-- Cho TrangThai NOT NULL sau khi đã fill dữ liệu
ALTER TABLE dbo.DichVu
ALTER COLUMN TrangThai NVARCHAR(50) NOT NULL;
GO

-- DEFAULT cho HienThiNhanh
DECLARE @dfHienThi NVARCHAR(128);
SELECT @dfHienThi = dc.name
FROM sys.default_constraints dc
JOIN sys.columns c ON dc.parent_object_id = c.object_id AND dc.parent_column_id = c.column_id
WHERE dc.parent_object_id = OBJECT_ID('dbo.DichVu')
  AND c.name = 'HienThiNhanh';

IF @dfHienThi IS NOT NULL
BEGIN
    DECLARE @sqlDropDfHienThi NVARCHAR(4000) =
        N'ALTER TABLE dbo.DichVu DROP CONSTRAINT ' + QUOTENAME(@dfHienThi) + ';';
    EXEC (@sqlDropDfHienThi);
END;
GO

ALTER TABLE dbo.DichVu
ADD CONSTRAINT DF_DichVu_HienThiNhanh
DEFAULT 0 FOR HienThiNhanh;
GO

ALTER TABLE dbo.DichVu
ALTER COLUMN HienThiNhanh BIT NOT NULL;
GO

--------------------------------------------------------------
-- 5) BẢNG LỊCH SỬ GIÁ DỊCH VỤ
--------------------------------------------------------------
IF OBJECT_ID('dbo.LichSuGiaDichVu','U') IS NULL
BEGIN
    CREATE TABLE dbo.LichSuGiaDichVu (
        ID_LichSuGia INT IDENTITY(1,1) PRIMARY KEY,
        ID_DichVu INT NOT NULL,
        DonGiaCu DECIMAL(18,2) NULL,
        DonGiaMoi DECIMAL(18,2) NOT NULL,
        NgayHieuLuc DATE NOT NULL,
        ID_NguoiSua INT NULL,
        GhiChu NVARCHAR(MAX) NULL,
        NgayTao DATETIME2 NOT NULL DEFAULT SYSDATETIME(),

        CONSTRAINT FK_LichSuGia_DichVu
            FOREIGN KEY (ID_DichVu) REFERENCES dbo.DichVu(ID_DichVu),

        CONSTRAINT FK_LichSuGia_NhanSu
            FOREIGN KEY (ID_NguoiSua) REFERENCES dbo.NhanSu(ID_NhanSu)
    );
END;
GO

-- Seed một ít lịch sử giá demo
DECLARE @idDV_Kham INT = (SELECT TOP 1 ID_DichVu FROM dbo.DichVu WHERE TenDichVu = N'Khám và tư vấn');
DECLARE @idDV_CaoVoi INT = (SELECT TOP 1 ID_DichVu FROM dbo.DichVu WHERE TenDichVu = N'Cạo vôi răng siêu âm');

IF @idDV_Kham IS NOT NULL
BEGIN
    INSERT INTO dbo.LichSuGiaDichVu (ID_DichVu, DonGiaCu, DonGiaMoi, NgayHieuLuc, ID_NguoiSua, GhiChu)
    VALUES
    (@idDV_Kham, 80000, 100000, '2025-10-01', 6, N'Điều chỉnh theo bảng giá mới'),
    (@idDV_Kham, 60000,  80000, '2025-08-01', 6, N'Tăng nhẹ do chi phí vận hành');
END;

IF @idDV_CaoVoi IS NOT NULL
BEGIN
    INSERT INTO dbo.LichSuGiaDichVu (ID_DichVu, DonGiaCu, DonGiaMoi, NgayHieuLuc, ID_NguoiSua, GhiChu)
    VALUES
    (@idDV_CaoVoi, 250000, 300000, '2025-11-01', 6, N'Tăng giá do nâng cấp máy siêu âm');
END;
GO

/* ==========================================================
   LIÊN KẾT LichHen <-> LanKham
   (1 lịch hẹn có thể sinh ra 1 lần khám)
   ========================================================== */

-- 1) Thêm cột ID_LichHen vào LanKham (nếu chưa có)
IF COL_LENGTH('dbo.LanKham', 'ID_LichHen') IS NULL
BEGIN
    ALTER TABLE dbo.LanKham
        ADD ID_LichHen INT NULL;
END
GO

-- 2) Thêm FK LanKham -> LichHen (nếu chưa có)
IF NOT EXISTS (
    SELECT 1
    FROM sys.foreign_keys
    WHERE name = 'FK_LanKham_LichHen'
      AND parent_object_id = OBJECT_ID('dbo.LanKham')
)
BEGIN
    ALTER TABLE dbo.LanKham
        ADD CONSTRAINT FK_LanKham_LichHen
            FOREIGN KEY (ID_LichHen)
            REFERENCES dbo.LichHen(ID_LichHen);
END
GO

-- 3) Index phục vụ truy vấn theo lịch hẹn
IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = 'IX_LanKham_ID_LichHen'
      AND object_id = OBJECT_ID('dbo.LanKham')
)
BEGIN
    CREATE INDEX IX_LanKham_ID_LichHen
        ON dbo.LanKham(ID_LichHen);
END
GO
/* ==========================================================
   LIÊN KẾT LichHen <-> ChiTietDieuTri (tuỳ chọn)
   Mỗi dòng điều trị có thể biết nó xuất phát từ lịch hẹn nào
   ========================================================== */

-- 1) Thêm cột ID_LichHen vào ChiTietDieuTri (nếu chưa có)
IF COL_LENGTH('dbo.ChiTietDieuTri', 'ID_LichHen') IS NULL
BEGIN
    ALTER TABLE dbo.ChiTietDieuTri
        ADD ID_LichHen INT NULL;
END
GO

-- 2) Thêm FK ChiTietDieuTri -> LichHen (nếu chưa có)
IF NOT EXISTS (
    SELECT 1
    FROM sys.foreign_keys
    WHERE name = 'FK_DieuTri_LichHen'
      AND parent_object_id = OBJECT_ID('dbo.ChiTietDieuTri')
)
BEGIN
    ALTER TABLE dbo.ChiTietDieuTri
        ADD CONSTRAINT FK_DieuTri_LichHen
            FOREIGN KEY (ID_LichHen)
            REFERENCES dbo.LichHen(ID_LichHen);
END
GO

-- 3) Index phục vụ truy vấn theo lịch hẹn
IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = 'IX_ChiTietDieuTri_ID_LichHen'
      AND object_id = OBJECT_ID('dbo.ChiTietDieuTri')
)
BEGIN
    CREATE INDEX IX_ChiTietDieuTri_ID_LichHen
        ON dbo.ChiTietDieuTri(ID_LichHen);
END
GO
----- Gen don thuoc vao hoa don 
IF COL_LENGTH('dbo.DonThuoc','ID_HoaDon') IS NULL
    ALTER TABLE dbo.DonThuoc ADD ID_HoaDon INT NULL;
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = 'FK_DonThuoc_HoaDon')
BEGIN
    ALTER TABLE dbo.DonThuoc
    ADD CONSTRAINT FK_DonThuoc_HoaDon
        FOREIGN KEY (ID_HoaDon) REFERENCES dbo.HoaDon(ID_HoaDon)
        ON DELETE SET NULL;
END;
GO

-- Index cho các đơn thuốc chưa gắn hoá đơn (phục vụ màn chọn đơn thuốc)
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_DonThuoc_Unpaid')
    CREATE INDEX IX_DonThuoc_Unpaid
        ON dbo.DonThuoc(ID_KhachHang, NgayKeDon)
        WHERE ID_HoaDon IS NULL;
GO

ALTER TABLE DonThuoc
    ADD ID_DieuTri INT NULL;

ALTER TABLE DonThuoc
    ADD CONSTRAINT FK_DonThuoc_ChiTietDieuTri
        FOREIGN KEY (ID_DieuTri) REFERENCES ChiTietDieuTri(ID_DieuTri);