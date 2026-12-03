# Cơ Sở Dữ Liệu Hệ Thống Thi Trắc Nghiệm (`HeThongThiTracNghiem`)

* **Tên cơ sở dữ liệu:** `HeThongThiTracNghiem`
* **Hệ quản trị:** MySQL 8+ / MariaDB 10.4+ (`InnoDB`, `utf8mb4_unicode_ci`)
* **Tổng số bảng:** 19 bảng (chia làm 4 nhóm)

---

## Sơ đồ thực thể liên kết (ERD)

```mermaid
erDiagram
    Users ||--o{ LopHocPhan : teaches
    KhoaHoc ||--o{ HocKy : has
    KhoaHoc ||--o{ LopHocPhan : contains
    HocKy ||--o{ LopHocPhan : contains
    Khoa ||--o{ HocPhan : manages
    Khoa ||--o{ LopHocPhan : owns
    HocPhan ||--o{ LopHocPhan : instantiates
    LopHocPhan ||--o{ DanhSachSinhVien : has
    Users ||--o{ DanhSachSinhVien : enrolls

    HocPhan ||--o{ Chuong : contains
    HocPhan ||--o{ CauHoi : owns
    Chuong ||--o{ PhienBanCauHoi : categorizes
    CauHoi ||--o{ PhienBanCauHoi : versions
    PhienBanCauHoi ||--o{ PhuongAnTraLoi : has

    HocPhan ||--o{ MauDeThi : owns
    MauDeThi ||--o{ CauHoiMauDe : configures
    CauHoi ||--o{ CauHoiMauDe : referenced_by
    MauDeThi ||--o{ QuyTacMaTranDe : has_rules
    Chuong ||--o{ QuyTacMaTranDe : filters

    LopHocPhan ||--o{ KyThi : schedules
    MauDeThi ||--o{ KyThi : uses
    KyThi ||--o{ BoCauHoiKyThi : freezes
    KyThi ||--o{ LuotThi : records
    Users ||--o{ LuotThi : submits
    LuotThi ||--o{ CauHoiLuotThi : assigns
    PhienBanCauHoi ||--o{ CauHoiLuotThi : snapshot
    CauHoiLuotThi ||--o{ DapAnLuotThi : stores
    PhuongAnTraLoi ||--o{ DapAnLuotThi : selected
```

---

## Nhóm 1: Người dùng & Học vụ

### 1. `Users` — Tài khoản người dùng (Admin, Giáo viên, Sinh viên)
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `Id` | `PK` | Mã tự tăng tài khoản |
| `Username` | `UNIQUE` | Tên đăng nhập |
| `PasswordHash` | `NOT NULL` | Mật khẩu đã băm (PBKDF2 / BCrypt) |
| `HoTen` | `NOT NULL` | Họ và tên hiển thị |
| `MaSoSinhVien` | `UNIQUE, NULL` | Mã số sinh viên (chỉ `STUDENT` có) |
| `Email` | `NULL` | Địa chỉ email |
| `VaiTro` | `ENUM` | `ADMIN` / `TEACHER` / `STUDENT` |
| `TrangThai` | `ENUM` | `ACTIVE` (hoạt động) / `LOCKED` (bị khóa) |
| `NguoiTao` | `FK → Users(Id)` | Admin hoặc Giáo viên tạo tài khoản |
| `NgayTao` | `DATETIME` | Thời điểm tạo tài khoản |

### 2. `KhoaHoc` — Khóa học (VD: Khóa 2024)
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `Id` | `PK` | Mã tự tăng khóa học |
| `MaKhoaHoc` | `UNIQUE` | Mã khóa (VD: `K2024`) |
| `TenKhoaHoc` | `UNIQUE` | Tên khóa học (VD: `Khóa 2024`) |
| `DangHoatDong` | `TINYINT(1)` | `1` = đang hoạt động, `0` = ngừng hoạt động |

### 3. `HocKy` — Học kỳ thuộc Khóa học (VD: Học kỳ 1)
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `Id` | `PK` | Mã tự tăng học kỳ |
| `KhoaHocId` | `FK → KhoaHoc(Id)` | Thuộc khóa học nào |
| `MaHocKy` | `UNIQUE(KhoaHocId, MaHocKy)` | Mã học kỳ (VD: `HK1`, `HK2`) |
| `TenHocKy` | `NOT NULL` | Tên học kỳ (VD: `Học kỳ 1`) |
| `NgayBatDau` | `DATE, NULL` | Ngày bắt đầu học kỳ |
| `NgayKetThuc` | `DATE, NULL` | Ngày kết thúc học kỳ |
| `DangHoatDong` | `TINYINT(1)` | `1` = đang hoạt động, `0` = ngừng hoạt động |

### 4. `Khoa` — Khoa đào tạo (VD: Khoa CNTT)
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `Id` | `PK` | Mã tự tăng khoa |
| `MaKhoa` | `UNIQUE` | Mã khoa (VD: `CNTT`) |
| `TenKhoa` | `UNIQUE` | Tên khoa (VD: `Khoa Công nghệ Thông tin`) |
| `DangHoatDong` | `TINYINT(1)` | `1` = đang hoạt động, `0` = ngừng hoạt động |

### 5. `HocPhan` — Học phần cố định / Môn học gốc (VD: `IT101` – Lập trình)
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `Id` | `PK` | Mã tự tăng học phần |
| `MaMonHoc` | `UNIQUE` | Mã học phần cố định (VD: `IT101`) |
| `TenHocPhan` | `NOT NULL` | Tên học phần (VD: `Lập trình`) |
| `KhoaId` | `FK → Khoa(Id)` | Khoa quản lý học phần |
| `SoTinChi` | `TINYINT` | Số tín chỉ |
| `DangHoatDong` | `TINYINT(1)` | `1` = đang hoạt động, `0` = ngừng hoạt động |

### 6. `LopHocPhan` — Lớp học phần (Guest chỉ xem được danh sách bên ngoài từ bảng này)
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `MaHocPhan` | `PK` | Mã lớp học phần (VD: `24.10`, `24.11`, `24.12`) |
| `TenLopHocPhan` | `NOT NULL` | Tên lớp (VD: `Lập trình K26 Học kỳ 1`) |
| `HocPhanId` | `FK → HocPhan(Id)` | Tham chiếu học phần cố định |
| `KhoaHocId` | `FK → KhoaHoc(Id)` | Thuộc khóa học |
| `HocKyId` | `FK → HocKy(Id)` | Thuộc học kỳ |
| `KhoaId` | `FK → Khoa(Id)` | Thuộc khoa |
| `GiaoVienId` | `FK → Users(Id)` | Giáo viên phụ trách lớp |
| `TrangThai` | `ENUM` | `OPEN` / `CLOSED` / `ARCHIVED` |
| `NgayTao` | `DATETIME` | Thời điểm mở lớp |

### 7. `DanhSachSinhVien` — Sinh viên thuộc từng Lớp học phần
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `MaHocPhan` | `PK, FK → LopHocPhan(MaHocPhan)` | Mã lớp học phần |
| `SinhVienId` | `PK, FK → Users(Id)` | Sinh viên được thêm vào lớp |
| `NguoiThem` | `FK → Users(Id)` | Giáo viên/Admin thêm sinh viên |
| `NgayThamGia` | `DATETIME` | Thời điểm thêm vào lớp |

---

## Nhóm 2: Ngân hàng câu hỏi *(gắn với `HocPhan`)*

### 8. `Chuong` — Chương của Học phần cố định
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `Id` | `PK` | Mã tự tăng chương |
| `HocPhanId` | `FK → HocPhan(Id)` | Thuộc học phần cố định |
| `TenChuong` | `UNIQUE(HocPhanId, TenChuong)` | Tên chương |
| `ThuTuChuong` | `SMALLINT` | Thứ tự hiển thị của chương |
| `DangHoatDong` | `TINYINT(1)` | `1` = đang hoạt động, `0` = ngừng hoạt động |

### 9. `CauHoi` — Định danh câu hỏi trong ngân hàng
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `Id` | `PK` | Mã tự tăng câu hỏi |
| `HocPhanId` | `FK → HocPhan(Id)` | Thuộc học phần cố định |
| `PhamViChiaSe` | `ENUM` | `PRIVATE` (riêng GV tạo) / `SHARED` (dùng chung trong học phần) |
| `NguoiTao` | `FK → Users(Id)` | Giáo viên/Admin tạo câu hỏi |
| `NgayTao` | `DATETIME` | Thời điểm tạo |
| `NgayLuuTru` | `DATETIME, NULL` | `NULL` = đang dùng; có giá trị = đã xóa mềm |

### 10. `PhienBanCauHoi` — Nội dung từng phiên bản câu hỏi *(sửa câu đã thi sẽ tạo bản mới)*
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `Id` | `PK` | Mã tự tăng phiên bản |
| `CauHoiId` | `FK → CauHoi(Id)` | Thuộc câu hỏi gốc |
| `SoPhienBan` | `UNIQUE(CauHoiId, SoPhienBan)` | Số thứ tự phiên bản (`1, 2, 3...`) |
| `ChuongId` | `FK → Chuong(Id)` | Thuộc chương nào |
| `DoKho` | `ENUM` | `EASY` / `MEDIUM` / `HARD` |
| `LoaiCauHoi` | `ENUM` | `SINGLE_CHOICE` (1 đáp án) / `MULTIPLE_CHOICE` (nhiều đáp án) |
| `NoiDung` | `TEXT` | Nội dung câu hỏi |
| `GiaiThich` | `TEXT, NULL` | Lời giải thích khi xem lại đáp án |
| `TrangThai` | `ENUM` | `DRAFT` (nháp) / `READY` (sẵn sàng đưa vào đề) |
| `NguoiTao` | `FK → Users(Id)` | Người tạo phiên bản |
| `NgayTao` | `DATETIME` | Thời điểm tạo phiên bản |

### 11. `PhuongAnTraLoi` — Các phương án trả lời của 1 phiên bản câu hỏi
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `Id` | `PK` | Mã tự tăng phương án |
| `PhienBanCauHoiId` | `FK → PhienBanCauHoi(Id)` | Thuộc phiên bản câu hỏi nào |
| `NoiDung` | `TEXT` | Nội dung đáp án |
| `ThuTuHienThi` | `UNIQUE(PhienBanCauHoiId, ThuTuHienThi)` | Thứ tự mặc định (A, B, C, D...) |
| `LaDapAnDung` | `TINYINT(1)` | `1` = đáp án đúng, `0` = đáp án sai |

---

## Nhóm 3: Ngân hàng đề / Mẫu đề *(gắn với `HocPhan`)*

### 12. `MauDeThi` — Mẫu đề dùng lại cho nhiều lớp/học kỳ
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `Id` | `PK` | Mã tự tăng mẫu đề |
| `HocPhanId` | `FK → HocPhan(Id)` | Thuộc học phần cố định |
| `TieuDe` | `NOT NULL` | Tên mẫu đề |
| `MoTa` | `TEXT, NULL` | Mô tả thêm |
| `CheDoTaoDe` | `ENUM` | `FIXED` (cố định) / `MATRIX` (ma trận ngẫu nhiên) / `HYBRID` (kết hợp) |
| `PhamViChiaSe` | `ENUM` | `PRIVATE` / `SHARED` |
| `TrangThai` | `ENUM` | `DRAFT` (nháp) / `READY` (sẵn sàng phát hành) |
| `NguoiTao` | `FK → Users(Id)` | Người tạo mẫu đề |
| `NgayTao` | `DATETIME` | Thời điểm tạo |
| `NgayLuuTru` | `DATETIME, NULL` | `NULL` = đang dùng; có giá trị = đã xóa mềm |

### 13. `CauHoiMauDe` — Câu hỏi gắn trực tiếp vào Mẫu đề
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `MauDeThiId` | `PK, FK → MauDeThi(Id)` | Thuộc mẫu đề nào |
| `CauHoiId` | `PK, FK → CauHoi(Id)` | Câu hỏi được gắn |
| `LoaiQuyTac` | `ENUM` | `FIXED` (cho đề cố định), `PINNED` (ghim bắt buộc), `EXCLUDED` (loại trừ) |
| `ThuTuHienThi` | `SMALLINT, NULL` | Thứ tự sắp xếp (dùng cho `FIXED` hoặc câu `PINNED`) |

### 14. `QuyTacMaTranDe` — Các dòng Ma trận rút câu ngẫu nhiên *(cho `MATRIX` & `HYBRID`)*
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `Id` | `PK` | Mã tự tăng dòng quy tắc |
| `MauDeThiId` | `FK → MauDeThi(Id)` | Thuộc mẫu đề nào |
| `ChuongId` | `FK → Chuong(Id), NULL` | Chương cần rút (`NULL` = rút mọi chương) |
| `DoKho` | `ENUM, NULL` | `EASY` / `MEDIUM` / `HARD` (`NULL` = mọi độ khó) |
| `SoLuongCau` | `SMALLINT` | Số lượng câu cần rút cho dòng quy tắc này |

---

## Nhóm 4: Kỳ thi theo Lớp học phần & Bài làm Sinh viên

### 15. `KyThi` — Kỳ thi / Ca thi tổ chức cho 1 Lớp học phần cụ thể
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `Id` | `PK` | Mã tự tăng kỳ thi |
| `MaKyThi` | `UNIQUE` | Mã định danh kỳ thi |
| `MaHocPhan` | `FK → LopHocPhan(MaHocPhan)` | Tổ chức cho lớp học phần nào |
| `MauDeThiId` | `FK → MauDeThi(Id)` | Lấy cấu trúc từ mẫu đề nào |
| `TieuDe` | `NOT NULL` | Tên kỳ thi |
| `MoTa` | `TEXT, NULL` | Ghi chú/hướng dẫn cho sinh viên |
| `PhamViRutDe` | `ENUM` | `PER_ATTEMPT` (mỗi lượt 1 đề riêng) / `SHARED` (cả lớp chung 1 bộ câu) |
| `TronCauHoi` | `TINYINT(1)` | `1` = trộn thứ tự câu hỏi khi phát đề |
| `TronDapAn` | `TINYINT(1)` | `1` = trộn thứ tự đáp án A/B/C/D |
| `ThoiGianMo` | `DATETIME, NULL` | Giờ bắt đầu mở nhận lượt thi |
| `ThoiGianDong` | `DATETIME, NULL` | Giờ ngừng nhận lượt thi mới |
| `ThoiLuongPhut` | `SMALLINT` | Thời gian làm bài tính theo phút |
| `SoLuotToiDa` | `SMALLINT` | Số lần thi tối đa của mỗi sinh viên |
| `MatKhauHash` | `VARCHAR, NULL` | Mật khẩu vào phòng thi (nếu có) |
| `ChinhSachXemDapAn` | `ENUM` | `SCORE_ONLY` / `AFTER_SUBMIT` / `AFTER_CLOSE` |
| `TrangThai` | `ENUM` | `DRAFT` / `PUBLISHED` / `CLOSED` / `ARCHIVED` |
| `NguoiTao` | `FK → Users(Id)` | Giáo viên/Admin tạo kỳ thi |
| `NgayTao` | `DATETIME` | Thời điểm tạo |

### 16. `BoCauHoiKyThi` — Bộ câu hỏi chốt chung cho cả lớp *(chỉ dùng khi `PhamViRutDe = 'SHARED'`)*
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `KyThiId` | `PK, FK → KyThi(Id)` | Kỳ thi sử dụng bộ đề chung |
| `CauHoiId` | `PK` | Câu hỏi đã rút khi phát hành kỳ thi |
| `PhienBanCauHoiId` | `FK kép → PhienBanCauHoi(CauHoiId, Id)` | Phiên bản câu hỏi tại thời điểm phát hành |
| `ThuTuHienThi` | `SMALLINT` | Thứ tự mặc định trong kỳ thi |

### 17. `LuotThi` — Lượt làm bài của Sinh viên
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `Id` | `PK` | Mã tự tăng lượt thi |
| `KyThiId` | `FK → KyThi(Id)` | Thuộc kỳ thi nào |
| `SinhVienId` | `FK → Users(Id), NOT NULL` | Sinh viên làm bài (phải thuộc `DanhSachSinhVien`) |
| `LanThiThu` | `UNIQUE(KyThiId, SinhVienId, LanThiThu)` | Số thứ tự lần thi (`1, 2...`) |
| `ThoiGianBatDau` | `DATETIME` | Giờ bấm bắt đầu làm bài |
| `HanNopBai` | `DATETIME` | Mốc hết giờ (`min(ThoiGianBatDau + ThoiLuongPhut, ThoiGianDong)`) |
| `ThoiGianNop` | `DATETIME, NULL` | Giờ nộp bài thực tế |
| `TrangThai` | `ENUM` | `IN_PROGRESS` (đang làm) / `SUBMITTED` (đã nộp) / `EXPIRED` (hết giờ) |
| `SoCauDung` | `SMALLINT, NULL` | Tổng số câu trả lời đúng |
| `DiemSo` | `DECIMAL(5,2), NULL` | Điểm số quy về thang 10 |
| `SlotDangLam` | `GENERATED, UNIQUE` | Cột sinh tự động (`1` khi `IN_PROGRESS`, `NULL` khi kết thúc) ngăn mở 2 lượt thi song song |

### 18. `CauHoiLuotThi` — Danh sách câu hỏi đã phát cứng cho từng lượt thi
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `LuotThiId` | `PK, FK → LuotThi(Id)` | Thuộc lượt thi nào |
| `CauHoiId` | `PK` | Câu hỏi được phát |
| `PhienBanCauHoiId` | `FK kép → PhienBanCauHoi(CauHoiId, Id)` | Chốt cứng phiên bản câu hỏi lúc bắt đầu thi |
| `ThuTuHienThi` | `UNIQUE(LuotThiId, ThuTuHienThi)` | Thứ tự câu hiển thị cho sinh viên (`1..N`) |
| `ThuTuDapAnJson` | `VARCHAR, NULL` | Danh sách `PhuongAnTraLoi.Id` đã trộn (nếu bật `TronDapAn`) |

### 19. `DapAnLuotThi` — Đáp án sinh viên đã chọn trong lượt thi
| Cột | Ràng buộc | Mô tả |
| :--- | :--- | :--- |
| `LuotThiId` | `PK` | Thuộc lượt thi nào |
| `CauHoiId` | `PK` | Câu hỏi đang trả lời |
| `PhienBanCauHoiId` | `FK kép → CauHoiLuotThi` | Đảm bảo đáp án khớp đúng phiên bản đã phát |
| `PhuongAnId` | `PK, FK kép → PhuongAnTraLoi(PhienBanCauHoiId, Id)` | Phương án sinh viên chọn |
| `ThoiGianLuu` | `DATETIME` | Thời điểm lưu đáp án |

---

## Ràng buộc toàn vẹn & Lưu ý thiết kế

* **Khóa ngoại kép bảo vệ dữ liệu thi**: `BoCauHoiKyThi`, `CauHoiLuotThi` và `DapAnLuotThi` đều dùng khóa ngoại kép gắn với `PhienBanCauHoi`, ngăn việc lưu nhầm đáp án của câu hỏi khác hoặc phiên bản khác.
* **Không mất lịch sử khi sửa/xóa**: Sửa câu hỏi đã từng thi sẽ tạo bản ghi mới trong `PhienBanCauHoi`; xóa câu hỏi/mẫu đề dùng xóa mềm (`NgayLuuTru`).
* **Giới hạn quyền Khách (`Guest`) ở tầng truy vấn**: Khi chưa đăng nhập, chỉ truy vấn thông tin tổng quan từ `LopHocPhan` kết hợp `HocPhan`, `KhoaHoc`, `HocKy`, `Khoa`, `Users` (tên giảng viên); không truy vấn `DanhSachSinhVien`, `KyThi` hay bất kỳ bảng đề/bài làm nào.
