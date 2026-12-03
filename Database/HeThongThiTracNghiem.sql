-- ============================================================================
-- CƠ SỞ DỮ LIỆU HỆ THỐNG THI TRẮC NGHIỆM (HeThongThiTracNghiem)
-- Tương thích: XAMPP / MariaDB 10.4+ & MySQL 8.0+
-- Bảng mã: utf8mb4 / utf8mb4_unicode_ci
-- ============================================================================

SET NAMES utf8mb4;
SET SQL_MODE = 'NO_AUTO_VALUE_ON_ZERO';
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS `HeThongThiTracNghiem`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `HeThongThiTracNghiem`;

-- ============================================================================
-- XÓA BẢNG CŨ NẾU ĐÃ TỒN TẠI (hỗ trợ import lại sạch sẽ trên phpMyAdmin)
-- ============================================================================

DROP TABLE IF EXISTS `DapAnLuotThi`;
DROP TABLE IF EXISTS `CauHoiLuotThi`;
DROP TABLE IF EXISTS `LuotThi`;
DROP TABLE IF EXISTS `BoCauHoiKyThi`;
DROP TABLE IF EXISTS `KyThi`;
DROP TABLE IF EXISTS `QuyTacMaTranDe`;
DROP TABLE IF EXISTS `CauHoiMauDe`;
DROP TABLE IF EXISTS `MauDeThi`;
DROP TABLE IF EXISTS `PhuongAnTraLoi`;
DROP TABLE IF EXISTS `PhienBanCauHoi`;
DROP TABLE IF EXISTS `CauHoi`;
DROP TABLE IF EXISTS `Chuong`;
DROP TABLE IF EXISTS `DanhSachSinhVien`;
DROP TABLE IF EXISTS `LopHocPhan`;
DROP TABLE IF EXISTS `HocPhan`;
DROP TABLE IF EXISTS `Khoa`;
DROP TABLE IF EXISTS `HocKy`;
DROP TABLE IF EXISTS `KhoaHoc`;
DROP TABLE IF EXISTS `Users`;

-- ============================================================================
-- NHÓM 1: NGƯỜI DÙNG & HỌC VỤ (7 BẢNG)
-- ============================================================================

-- 1. Tài khoản người dùng (Admin, Giáo viên, Sinh viên)
CREATE TABLE `Users` (
    `Id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `Username`     VARCHAR(50)  NOT NULL,
    `PasswordHash` VARCHAR(255) NOT NULL,
    `HoTen`        VARCHAR(150) NOT NULL,
    `MaSoSinhVien` VARCHAR(30)  DEFAULT NULL,
    `Email`        VARCHAR(150) DEFAULT NULL,
    `VaiTro`       ENUM('ADMIN','TEACHER','STUDENT') NOT NULL DEFAULT 'STUDENT',
    `TrangThai`    ENUM('ACTIVE','LOCKED')           NOT NULL DEFAULT 'ACTIVE',
    `NguoiTao`     BIGINT UNSIGNED DEFAULT NULL,
    `NgayTao`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`Id`),
    UNIQUE KEY `uq_Users_Username` (`Username`),
    UNIQUE KEY `uq_Users_MaSoSinhVien` (`MaSoSinhVien`),
    KEY `ix_Users_VaiTro_TrangThai` (`VaiTro`, `TrangThai`),
    CONSTRAINT `fk_Users_NguoiTao` FOREIGN KEY (`NguoiTao`) REFERENCES `Users` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Khóa học (VD: Khóa 2024)
CREATE TABLE `KhoaHoc` (
    `Id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `MaKhoaHoc`    VARCHAR(30)  NOT NULL,
    `TenKhoaHoc`   VARCHAR(100) NOT NULL,
    `DangHoatDong` TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (`Id`),
    UNIQUE KEY `uq_KhoaHoc_MaKhoaHoc` (`MaKhoaHoc`),
    UNIQUE KEY `uq_KhoaHoc_TenKhoaHoc` (`TenKhoaHoc`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Học kỳ thuộc Khóa học (VD: Học kỳ 1)
CREATE TABLE `HocKy` (
    `Id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `KhoaHocId`    BIGINT UNSIGNED NOT NULL,
    `MaHocKy`      VARCHAR(30)  NOT NULL,
    `TenHocKy`     VARCHAR(100) NOT NULL,
    `NgayBatDau`   DATE DEFAULT NULL,
    `NgayKetThuc`  DATE DEFAULT NULL,
    `DangHoatDong` TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (`Id`),
    UNIQUE KEY `uq_HocKy_KhoaHoc_Ma` (`KhoaHocId`, `MaHocKy`),
    CONSTRAINT `fk_HocKy_KhoaHoc` FOREIGN KEY (`KhoaHocId`) REFERENCES `KhoaHoc` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Khoa đào tạo (VD: Khoa CNTT)
CREATE TABLE `Khoa` (
    `Id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `MaKhoa`       VARCHAR(30)  NOT NULL,
    `TenKhoa`      VARCHAR(150) NOT NULL,
    `DangHoatDong` TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (`Id`),
    UNIQUE KEY `uq_Khoa_MaKhoa` (`MaKhoa`),
    UNIQUE KEY `uq_Khoa_TenKhoa` (`TenKhoa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Học phần cố định / Môn học gốc (VD: IT101 - Lập trình)
CREATE TABLE `HocPhan` (
    `Id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `MaMonHoc`     VARCHAR(30)  NOT NULL,
    `TenHocPhan`   VARCHAR(150) NOT NULL,
    `KhoaId`       BIGINT UNSIGNED NOT NULL,
    `SoTinChi`     TINYINT UNSIGNED NOT NULL DEFAULT 3,
    `DangHoatDong` TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (`Id`),
    UNIQUE KEY `uq_HocPhan_MaMonHoc` (`MaMonHoc`),
    KEY `ix_HocPhan_Khoa` (`KhoaId`),
    CONSTRAINT `fk_HocPhan_Khoa` FOREIGN KEY (`KhoaId`) REFERENCES `Khoa` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Lớp học phần (Khóa chính MaHocPhan: 24.10, 24.11, 24.12...)
-- Guest chỉ xem danh sách tổng quan bên ngoài từ bảng này
CREATE TABLE `LopHocPhan` (
    `MaHocPhan`     VARCHAR(30)  NOT NULL,
    `TenLopHocPhan` VARCHAR(200) NOT NULL,
    `HocPhanId`     BIGINT UNSIGNED NOT NULL,
    `KhoaHocId`     BIGINT UNSIGNED NOT NULL,
    `HocKyId`       BIGINT UNSIGNED NOT NULL,
    `KhoaId`        BIGINT UNSIGNED NOT NULL,
    `GiaoVienId`    BIGINT UNSIGNED NOT NULL,
    `TrangThai`     ENUM('OPEN','CLOSED','ARCHIVED') NOT NULL DEFAULT 'OPEN',
    `NgayTao`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`MaHocPhan`),
    KEY `ix_LopHocPhan_CongKhai` (`KhoaHocId`, `HocKyId`, `KhoaId`, `HocPhanId`),
    KEY `ix_LopHocPhan_GiaoVien` (`GiaoVienId`, `TrangThai`),
    CONSTRAINT `fk_LopHocPhan_HocPhan`  FOREIGN KEY (`HocPhanId`)  REFERENCES `HocPhan` (`Id`),
    CONSTRAINT `fk_LopHocPhan_KhoaHoc`  FOREIGN KEY (`KhoaHocId`)  REFERENCES `KhoaHoc` (`Id`),
    CONSTRAINT `fk_LopHocPhan_HocKy`    FOREIGN KEY (`HocKyId`)    REFERENCES `HocKy` (`Id`),
    CONSTRAINT `fk_LopHocPhan_Khoa`     FOREIGN KEY (`KhoaId`)     REFERENCES `Khoa` (`Id`),
    CONSTRAINT `fk_LopHocPhan_GiaoVien` FOREIGN KEY (`GiaoVienId`) REFERENCES `Users` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Danh sách sinh viên trong từng Lớp học phần
CREATE TABLE `DanhSachSinhVien` (
    `MaHocPhan`   VARCHAR(30)     NOT NULL,
    `SinhVienId`  BIGINT UNSIGNED NOT NULL,
    `NguoiThem`   BIGINT UNSIGNED NOT NULL,
    `NgayThamGia` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`MaHocPhan`, `SinhVienId`),
    KEY `ix_DanhSachSinhVien_SinhVien` (`SinhVienId`),
    CONSTRAINT `fk_DSSV_LopHocPhan` FOREIGN KEY (`MaHocPhan`)  REFERENCES `LopHocPhan` (`MaHocPhan`),
    CONSTRAINT `fk_DSSV_SinhVien`   FOREIGN KEY (`SinhVienId`) REFERENCES `Users` (`Id`),
    CONSTRAINT `fk_DSSV_NguoiThem`  FOREIGN KEY (`NguoiThem`)  REFERENCES `Users` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- NHÓM 2: NGÂN HÀNG CÂU HỎI - GẮN VỚI HocPhan (4 BẢNG)
-- ============================================================================

-- 8. Chương của Học phần cố định
CREATE TABLE `Chuong` (
    `Id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `HocPhanId`    BIGINT UNSIGNED NOT NULL,
    `TenChuong`    VARCHAR(150) NOT NULL,
    `ThuTuChuong`  SMALLINT UNSIGNED NOT NULL DEFAULT 1,
    `DangHoatDong` TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (`Id`),
    UNIQUE KEY `uq_Chuong_HocPhan_Ten` (`HocPhanId`, `TenChuong`),
    CONSTRAINT `fk_Chuong_HocPhan` FOREIGN KEY (`HocPhanId`) REFERENCES `HocPhan` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. Định danh câu hỏi trong ngân hàng
CREATE TABLE `CauHoi` (
    `Id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `HocPhanId`    BIGINT UNSIGNED NOT NULL,
    `PhamViChiaSe` ENUM('PRIVATE','SHARED') NOT NULL DEFAULT 'SHARED',
    `NguoiTao`     BIGINT UNSIGNED NOT NULL,
    `NgayTao`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `NgayLuuTru`   DATETIME DEFAULT NULL,
    PRIMARY KEY (`Id`),
    KEY `ix_CauHoi_HocPhan_LuuTru` (`HocPhanId`, `NgayLuuTru`),
    CONSTRAINT `fk_CauHoi_HocPhan`  FOREIGN KEY (`HocPhanId`) REFERENCES `HocPhan` (`Id`),
    CONSTRAINT `fk_CauHoi_NguoiTao` FOREIGN KEY (`NguoiTao`)  REFERENCES `Users` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. Phiên bản câu hỏi (sửa câu đã thi sẽ tạo phiên bản mới)
CREATE TABLE `PhienBanCauHoi` (
    `Id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `CauHoiId`   BIGINT UNSIGNED NOT NULL,
    `SoPhienBan` INT UNSIGNED NOT NULL DEFAULT 1,
    `ChuongId`   BIGINT UNSIGNED DEFAULT NULL,
    `DoKho`      ENUM('EASY','MEDIUM','HARD') NOT NULL DEFAULT 'MEDIUM',
    `LoaiCauHoi` ENUM('SINGLE_CHOICE','MULTIPLE_CHOICE') NOT NULL DEFAULT 'SINGLE_CHOICE',
    `NoiDung`    TEXT NOT NULL,
    `GiaiThich`  TEXT DEFAULT NULL,
    `TrangThai`  ENUM('DRAFT','READY') NOT NULL DEFAULT 'READY',
    `NguoiTao`   BIGINT UNSIGNED NOT NULL,
    `NgayTao`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`Id`),
    UNIQUE KEY `uq_PhienBanCauHoi_SoPhienBan` (`CauHoiId`, `SoPhienBan`),
    UNIQUE KEY `uq_PhienBanCauHoi_CauHoi_Id` (`CauHoiId`, `Id`),
    KEY `ix_PhienBanCauHoi_MaTran` (`ChuongId`, `DoKho`, `TrangThai`),
    CONSTRAINT `fk_PhienBan_CauHoi`   FOREIGN KEY (`CauHoiId`) REFERENCES `CauHoi` (`Id`),
    CONSTRAINT `fk_PhienBan_Chuong`   FOREIGN KEY (`ChuongId`) REFERENCES `Chuong` (`Id`),
    CONSTRAINT `fk_PhienBan_NguoiTao` FOREIGN KEY (`NguoiTao`) REFERENCES `Users` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. Các phương án trả lời của 1 phiên bản câu hỏi
CREATE TABLE `PhuongAnTraLoi` (
    `Id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `PhienBanCauHoiId` BIGINT UNSIGNED NOT NULL,
    `NoiDung`          TEXT NOT NULL,
    `ThuTuHienThi`     SMALLINT UNSIGNED NOT NULL,
    `LaDapAnDung`      TINYINT(1) NOT NULL DEFAULT 0,
    PRIMARY KEY (`Id`),
    UNIQUE KEY `uq_PhuongAn_ThuTu` (`PhienBanCauHoiId`, `ThuTuHienThi`),
    UNIQUE KEY `uq_PhuongAn_PhienBan_Id` (`PhienBanCauHoiId`, `Id`),
    CONSTRAINT `fk_PhuongAn_PhienBan` FOREIGN KEY (`PhienBanCauHoiId`) REFERENCES `PhienBanCauHoi` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- NHÓM 3: NGÂN HÀNG ĐỀ / MẪU ĐỀ - GẮN VỚI HocPhan (3 BẢNG)
-- ============================================================================

-- 12. Mẫu đề hỗ trợ cả 3 chế độ: FIXED / MATRIX / HYBRID
CREATE TABLE `MauDeThi` (
    `Id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `HocPhanId`    BIGINT UNSIGNED NOT NULL,
    `TieuDe`       VARCHAR(200) NOT NULL,
    `MoTa`         TEXT DEFAULT NULL,
    `CheDoTaoDe`   ENUM('FIXED','MATRIX','HYBRID') NOT NULL,
    `PhamViChiaSe` ENUM('PRIVATE','SHARED') NOT NULL DEFAULT 'SHARED',
    `TrangThai`    ENUM('DRAFT','READY')    NOT NULL DEFAULT 'DRAFT',
    `NguoiTao`     BIGINT UNSIGNED NOT NULL,
    `NgayTao`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `NgayLuuTru`   DATETIME DEFAULT NULL,
    PRIMARY KEY (`Id`),
    KEY `ix_MauDeThi_HocPhan_TrangThai` (`HocPhanId`, `NgayLuuTru`, `TrangThai`),
    CONSTRAINT `fk_MauDeThi_HocPhan`  FOREIGN KEY (`HocPhanId`) REFERENCES `HocPhan` (`Id`),
    CONSTRAINT `fk_MauDeThi_NguoiTao` FOREIGN KEY (`NguoiTao`)  REFERENCES `Users` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 13. Câu hỏi gắn trực tiếp vào Mẫu đề (FIXED, PINNED, EXCLUDED)
CREATE TABLE `CauHoiMauDe` (
    `MauDeThiId`   BIGINT UNSIGNED NOT NULL,
    `CauHoiId`     BIGINT UNSIGNED NOT NULL,
    `LoaiQuyTac`   ENUM('FIXED','PINNED','EXCLUDED') NOT NULL,
    `ThuTuHienThi` SMALLINT UNSIGNED DEFAULT NULL,
    PRIMARY KEY (`MauDeThiId`, `CauHoiId`),
    KEY `ix_CauHoiMauDe_Loai` (`MauDeThiId`, `LoaiQuyTac`),
    CONSTRAINT `fk_CauHoiMauDe_MauDe`  FOREIGN KEY (`MauDeThiId`) REFERENCES `MauDeThi` (`Id`),
    CONSTRAINT `fk_CauHoiMauDe_CauHoi` FOREIGN KEY (`CauHoiId`)   REFERENCES `CauHoi` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 14. Quy tắc Ma trận rút câu ngẫu nhiên (cho MATRIX & HYBRID)
CREATE TABLE `QuyTacMaTranDe` (
    `Id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `MauDeThiId` BIGINT UNSIGNED NOT NULL,
    `ChuongId`   BIGINT UNSIGNED DEFAULT NULL,
    `DoKho`      ENUM('EASY','MEDIUM','HARD') DEFAULT NULL,
    `SoLuongCau` SMALLINT UNSIGNED NOT NULL,
    PRIMARY KEY (`Id`),
    KEY `ix_QuyTacMaTranDe_MauDe` (`MauDeThiId`),
    CONSTRAINT `fk_QuyTac_MauDe`  FOREIGN KEY (`MauDeThiId`) REFERENCES `MauDeThi` (`Id`),
    CONSTRAINT `fk_QuyTac_Chuong` FOREIGN KEY (`ChuongId`)   REFERENCES `Chuong` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- NHÓM 4: KỲ THI THEO LỚP HỌC PHẦN & BÀI LÀM SINH VIÊN (5 BẢNG)
-- ============================================================================

-- 15. Kỳ thi / Ca thi gắn với 1 Lớp học phần cụ thể
CREATE TABLE `KyThi` (
    `Id`                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `MaKyThi`           VARCHAR(30)  NOT NULL,
    `MaHocPhan`         VARCHAR(30)  NOT NULL,
    `MauDeThiId`        BIGINT UNSIGNED NOT NULL,
    `TieuDe`            VARCHAR(200) NOT NULL,
    `MoTa`              TEXT DEFAULT NULL,
    `PhamViRutDe`       ENUM('PER_ATTEMPT','SHARED') NOT NULL DEFAULT 'PER_ATTEMPT',
    `TronCauHoi`        TINYINT(1) NOT NULL DEFAULT 1,
    `TronDapAn`         TINYINT(1) NOT NULL DEFAULT 0,
    `ThoiGianMo`        DATETIME DEFAULT NULL,
    `ThoiGianDong`      DATETIME DEFAULT NULL,
    `ThoiLuongPhut`     SMALLINT UNSIGNED NOT NULL DEFAULT 45,
    `SoLuotToiDa`       SMALLINT UNSIGNED NOT NULL DEFAULT 1,
    `MatKhauHash`       VARCHAR(255) DEFAULT NULL,
    `ChinhSachXemDapAn` ENUM('SCORE_ONLY','AFTER_SUBMIT','AFTER_CLOSE') NOT NULL DEFAULT 'SCORE_ONLY',
    `TrangThai`         ENUM('DRAFT','PUBLISHED','CLOSED','ARCHIVED')   NOT NULL DEFAULT 'DRAFT',
    `NguoiTao`          BIGINT UNSIGNED NOT NULL,
    `NgayTao`           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`Id`),
    UNIQUE KEY `uq_KyThi_MaKyThi` (`MaKyThi`),
    KEY `ix_KyThi_Lop_TrangThai` (`MaHocPhan`, `TrangThai`, `ThoiGianMo`),
    CONSTRAINT `fk_KyThi_LopHocPhan` FOREIGN KEY (`MaHocPhan`)  REFERENCES `LopHocPhan` (`MaHocPhan`),
    CONSTRAINT `fk_KyThi_MauDeThi`   FOREIGN KEY (`MauDeThiId`) REFERENCES `MauDeThi` (`Id`),
    CONSTRAINT `fk_KyThi_NguoiTao`   FOREIGN KEY (`NguoiTao`)   REFERENCES `Users` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 16. Bộ câu hỏi chốt chung cho cả lớp (chỉ dùng khi PhamViRutDe = 'SHARED')
CREATE TABLE `BoCauHoiKyThi` (
    `KyThiId`          BIGINT UNSIGNED NOT NULL,
    `CauHoiId`         BIGINT UNSIGNED NOT NULL,
    `PhienBanCauHoiId` BIGINT UNSIGNED NOT NULL,
    `ThuTuHienThi`     SMALLINT UNSIGNED NOT NULL,
    PRIMARY KEY (`KyThiId`, `CauHoiId`),
    UNIQUE KEY `uq_BoCauHoiKyThi_ThuTu` (`KyThiId`, `ThuTuHienThi`),
    CONSTRAINT `fk_BoCauHoi_KyThi`    FOREIGN KEY (`KyThiId`) REFERENCES `KyThi` (`Id`),
    CONSTRAINT `fk_BoCauHoi_PhienBan` FOREIGN KEY (`CauHoiId`, `PhienBanCauHoiId`)
        REFERENCES `PhienBanCauHoi` (`CauHoiId`, `Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 17. Lượt làm bài của Sinh viên
CREATE TABLE `LuotThi` (
    `Id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `KyThiId`        BIGINT UNSIGNED NOT NULL,
    `SinhVienId`     BIGINT UNSIGNED NOT NULL,
    `LanThiThu`      SMALLINT UNSIGNED NOT NULL DEFAULT 1,
    `ThoiGianBatDau` DATETIME NOT NULL,
    `HanNopBai`      DATETIME NOT NULL,
    `ThoiGianNop`    DATETIME DEFAULT NULL,
    `TrangThai`      ENUM('IN_PROGRESS','SUBMITTED','EXPIRED') NOT NULL DEFAULT 'IN_PROGRESS',
    `SoCauDung`      SMALLINT UNSIGNED DEFAULT NULL,
    `DiemSo`         DECIMAL(5,2) DEFAULT NULL,
    `SlotDangLam`    TINYINT GENERATED ALWAYS AS (CASE WHEN `TrangThai` = 'IN_PROGRESS' THEN 1 ELSE NULL END) STORED,
    PRIMARY KEY (`Id`),
    UNIQUE KEY `uq_LuotThi_LanThi` (`KyThiId`, `SinhVienId`, `LanThiThu`),
    UNIQUE KEY `uq_LuotThi_DangLam` (`KyThiId`, `SinhVienId`, `SlotDangLam`),
    KEY `ix_LuotThi_HetHan` (`TrangThai`, `HanNopBai`),
    KEY `ix_LuotThi_LichSu` (`SinhVienId`, `ThoiGianBatDau`),
    CONSTRAINT `fk_LuotThi_KyThi`    FOREIGN KEY (`KyThiId`)    REFERENCES `KyThi` (`Id`),
    CONSTRAINT `fk_LuotThi_SinhVien` FOREIGN KEY (`SinhVienId`) REFERENCES `Users` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 18. Danh sách câu hỏi đã phát cứng cho từng lượt thi
CREATE TABLE `CauHoiLuotThi` (
    `LuotThiId`        BIGINT UNSIGNED NOT NULL,
    `CauHoiId`         BIGINT UNSIGNED NOT NULL,
    `PhienBanCauHoiId` BIGINT UNSIGNED NOT NULL,
    `ThuTuHienThi`     SMALLINT UNSIGNED NOT NULL,
    `ThuTuDapAnJson`   VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (`LuotThiId`, `CauHoiId`),
    UNIQUE KEY `uq_CauHoiLuotThi_ThuTu` (`LuotThiId`, `ThuTuHienThi`),
    UNIQUE KEY `uq_CauHoiLuotThi_PhienBan` (`LuotThiId`, `CauHoiId`, `PhienBanCauHoiId`),
    CONSTRAINT `fk_CauHoiLuotThi_LuotThi`  FOREIGN KEY (`LuotThiId`) REFERENCES `LuotThi` (`Id`),
    CONSTRAINT `fk_CauHoiLuotThi_PhienBan` FOREIGN KEY (`CauHoiId`, `PhienBanCauHoiId`)
        REFERENCES `PhienBanCauHoi` (`CauHoiId`, `Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 19. Đáp án sinh viên đã chọn trong lượt thi
CREATE TABLE `DapAnLuotThi` (
    `LuotThiId`        BIGINT UNSIGNED NOT NULL,
    `CauHoiId`         BIGINT UNSIGNED NOT NULL,
    `PhienBanCauHoiId` BIGINT UNSIGNED NOT NULL,
    `PhuongAnId`       BIGINT UNSIGNED NOT NULL,
    `ThoiGianLuu`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`LuotThiId`, `CauHoiId`, `PhuongAnId`),
    CONSTRAINT `fk_DapAn_CauHoiLuotThi` FOREIGN KEY (`LuotThiId`, `CauHoiId`, `PhienBanCauHoiId`)
        REFERENCES `CauHoiLuotThi` (`LuotThiId`, `CauHoiId`, `PhienBanCauHoiId`),
    CONSTRAINT `fk_DapAn_PhuongAn` FOREIGN KEY (`PhienBanCauHoiId`, `PhuongAnId`)
        REFERENCES `PhuongAnTraLoi` (`PhienBanCauHoiId`, `Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Bật lại kiểm tra khóa ngoại trước khi đổ dữ liệu mẫu
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- DỮ LIỆU MẪU ĐỂ TEST NHANH TRÊN XAMPP
-- Mật khẩu mặc định của cả 4 tài khoản mẫu (admin, gv_cntt, sv01, sv02): 123456
-- ============================================================================

INSERT INTO `Users` (`Id`, `Username`, `PasswordHash`, `HoTen`, `MaSoSinhVien`, `Email`, `VaiTro`, `TrangThai`, `NguoiTao`) VALUES
(1, 'admin',   'pbkdf2-sha256$600000$Kdb1/uwOsFnr1gOZYm/hTA$CtfNfsevP5g5ojvKfylwG+ekRiLIo9q10+fdB6Reu3Q', 'Quản trị viên Hệ thống', NULL, 'admin@example.edu.vn', 'ADMIN', 'ACTIVE', NULL),
(2, 'gv_cntt', 'pbkdf2-sha256$600000$Kdb1/uwOsFnr1gOZYm/hTA$CtfNfsevP5g5ojvKfylwG+ekRiLIo9q10+fdB6Reu3Q', 'Nguyễn Văn Giảng',       NULL, 'gv_cntt@example.edu.vn', 'TEACHER', 'ACTIVE', 1),
(3, 'sv01',    'pbkdf2-sha256$600000$Kdb1/uwOsFnr1gOZYm/hTA$CtfNfsevP5g5ojvKfylwG+ekRiLIo9q10+fdB6Reu3Q', 'Trần Thị Minh Anh',      '102240001', 'sv01@example.edu.vn', 'STUDENT', 'ACTIVE', 2),
(4, 'sv02',    'pbkdf2-sha256$600000$Kdb1/uwOsFnr1gOZYm/hTA$CtfNfsevP5g5ojvKfylwG+ekRiLIo9q10+fdB6Reu3Q', 'Lê Hoàng Duy',           '102240002', 'sv02@example.edu.vn', 'STUDENT', 'ACTIVE', 2);

INSERT INTO `KhoaHoc` (`Id`, `MaKhoaHoc`, `TenKhoaHoc`, `DangHoatDong`) VALUES
(1, 'K2024', 'Khóa 2024', 1);

INSERT INTO `HocKy` (`Id`, `KhoaHocId`, `MaHocKy`, `TenHocKy`, `NgayBatDau`, `NgayKetThuc`, `DangHoatDong`) VALUES
(1, 1, 'HK1', 'Học kỳ 1', '2026-09-01', '2027-01-15', 1);

INSERT INTO `Khoa` (`Id`, `MaKhoa`, `TenKhoa`, `DangHoatDong`) VALUES
(1, 'CNTT', 'Khoa Công nghệ Thông tin', 1);

INSERT INTO `HocPhan` (`Id`, `MaMonHoc`, `TenHocPhan`, `KhoaId`, `SoTinChi`, `DangHoatDong`) VALUES
(1, 'IT101', 'Lập trình', 1, 3, 1);

INSERT INTO `LopHocPhan` (`MaHocPhan`, `TenLopHocPhan`, `HocPhanId`, `KhoaHocId`, `HocKyId`, `KhoaId`, `GiaoVienId`, `TrangThai`) VALUES
('24.10', 'Lập trình K26 Học kỳ 1', 1, 1, 1, 1, 2, 'OPEN'),
('24.11', 'Lập trình K26 Học kỳ 1', 1, 1, 1, 1, 2, 'OPEN'),
('24.12', 'Lập trình K26 Học kỳ 1', 1, 1, 1, 1, 2, 'OPEN');

INSERT INTO `DanhSachSinhVien` (`MaHocPhan`, `SinhVienId`, `NguoiThem`) VALUES
('24.10', 3, 2),
('24.10', 4, 2);

INSERT INTO `Chuong` (`Id`, `HocPhanId`, `TenChuong`, `ThuTuChuong`, `DangHoatDong`) VALUES
(1, 1, 'Chương 1: Biến và Kiểu dữ liệu', 1, 1),
(2, 1, 'Chương 2: Cấu trúc điều khiển và Vòng lặp', 2, 1);

INSERT INTO `CauHoi` (`Id`, `HocPhanId`, `PhamViChiaSe`, `NguoiTao`) VALUES
(1, 1, 'SHARED', 2),
(2, 1, 'SHARED', 2),
(3, 1, 'SHARED', 2),
(4, 1, 'SHARED', 2);

INSERT INTO `PhienBanCauHoi` (`Id`, `CauHoiId`, `SoPhienBan`, `ChuongId`, `DoKho`, `LoaiCauHoi`, `NoiDung`, `GiaiThich`, `TrangThai`, `NguoiTao`) VALUES
(1, 1, 1, 1, 'EASY',   'SINGLE_CHOICE',   'Trong Java, kiểu dữ liệu nào dùng để lưu số nguyên 32-bit?', 'Kiểu int có kích thước 32-bit có dấu.', 'READY', 2),
(2, 2, 1, 1, 'MEDIUM', 'SINGLE_CHOICE',   'Toán tử nào dùng để so sánh bằng hai giá trị nguyên thủy trong Java?', 'Toán tử == so sánh giá trị nguyên thủy.', 'READY', 2),
(3, 3, 1, 2, 'MEDIUM', 'SINGLE_CHOICE',   'Vòng lặp nào luôn thực thi phần thân ít nhất một lần trước khi kiểm tra điều kiện?', 'Vòng lặp do-while kiểm tra điều kiện ở cuối.', 'READY', 2),
(4, 4, 1, 2, 'HARD',   'MULTIPLE_CHOICE', 'Những câu lệnh nào dùng để điều hướng luồng trong vòng lặp Java?', 'break và continue dùng để thoát hoặc bỏ qua lượt lặp.', 'READY', 2);

INSERT INTO `PhuongAnTraLoi` (`Id`, `PhienBanCauHoiId`, `NoiDung`, `ThuTuHienThi`, `LaDapAnDung`) VALUES
(1,  1, 'short',   1, 0),
(2,  1, 'int',     2, 1),
(3,  1, 'double',  3, 0),
(4,  1, 'boolean', 4, 0),

(5,  2, '=',       1, 0),
(6,  2, '==',      2, 1),
(7,  2, '!=',      3, 0),
(8,  2, '===',     4, 0),

(9,  3, 'for',      1, 0),
(10, 3, 'while',    2, 0),
(11, 3, 'do-while', 3, 1),
(12, 3, 'switch',   4, 0),

(13, 4, 'break',    1, 1),
(14, 4, 'continue', 2, 1),
(15, 4, 'import',   3, 0),
(16, 4, 'extends',  4, 0);

-- 3 mẫu đề minh họa cả 3 chế độ: FIXED, MATRIX, HYBRID
INSERT INTO `MauDeThi` (`Id`, `HocPhanId`, `TieuDe`, `MoTa`, `CheDoTaoDe`, `PhamViChiaSe`, `TrangThai`, `NguoiTao`) VALUES
(1, 1, 'Đề mẫu cố định - Lập trình cơ bản', 'Chọn đích danh 3 câu hỏi cố định', 'FIXED', 'SHARED', 'READY', 2),
(2, 1, 'Đề mẫu ma trận - Lập trình cơ bản', 'Rút ngẫu nhiên mỗi chương 1 câu', 'MATRIX', 'SHARED', 'READY', 2),
(3, 1, 'Đề mẫu kết hợp - Giữa kỳ Lập trình', 'Ghim câu 1, loại câu 2 và rút thêm 1 câu ở Chương 2', 'HYBRID', 'SHARED', 'READY', 2);

INSERT INTO `CauHoiMauDe` (`MauDeThiId`, `CauHoiId`, `LoaiQuyTac`, `ThuTuHienThi`) VALUES
(1, 1, 'FIXED', 1),
(1, 2, 'FIXED', 2),
(1, 3, 'FIXED', 3),
(3, 1, 'PINNED', 1),
(3, 2, 'EXCLUDED', NULL);

INSERT INTO `QuyTacMaTranDe` (`Id`, `MauDeThiId`, `ChuongId`, `DoKho`, `SoLuongCau`) VALUES
(1, 2, 1, NULL, 1),
(2, 2, 2, NULL, 1),
(3, 3, 2, NULL, 1);

INSERT INTO `KyThi` (`Id`, `MaKyThi`, `MaHocPhan`, `MauDeThiId`, `TieuDe`, `MoTa`, `PhamViRutDe`, `TronCauHoi`, `TronDapAn`, `ThoiGianMo`, `ThoiGianDong`, `ThoiLuongPhut`, `SoLuotToiDa`, `MatKhauHash`, `ChinhSachXemDapAn`, `TrangThai`, `NguoiTao`) VALUES
(1, 'KT-2410-GK1', '24.10', 3, 'Kiểm tra giữa kỳ 1 - Lớp 24.10', 'Áp dụng đề kết hợp (Ghim + Ma trận)', 'PER_ATTEMPT', 1, 1, '2026-12-03 00:00:00', '2026-12-31 23:59:59', 30, 1, NULL, 'AFTER_SUBMIT', 'PUBLISHED', 2);
