# Thiết kế Hệ thống Website Thi Trắc Nghiệm Cho Sinh Viên (JSP-Servlet MVC)

Tài liệu này mô tả kiến trúc tổng thể cho hệ thống **Website Thi Trắc Nghiệm Trực Tuyến** theo mô hình **JSP-Servlet MVC + MySQL** (Cơ sở dữ liệu **`HeThongThiTracNghiem`**), được thiết kế sát với quy trình đào tạo đại học: phân cấp học vụ rõ ràng, phân quyền theo vai trò và tách biệt 4 tầng dữ liệu cho phép kết hợp cả **3 chế độ tạo đề** (**Đề cố định**, **Đề rút ngẫu nhiên theo ma trận**, và **Đề kết hợp**).

---

## 1. Tổng quan hệ thống & Phạm vi

Hệ thống được xây dựng trên **3 trụ cột kiến trúc** chính:

1. **Phân cấp học vụ chuẩn đại học**: Tổ chức theo luồng `Khóa học → Học kỳ → Khoa → Lớp học phần`, trong đó mỗi **Lớp học phần (`LopHocPhan`)** tham chiếu về một **Học phần cố định (`HocPhan`)** để dùng chung kho câu hỏi và kho đề qua nhiều năm học.
2. **Phân quyền rõ ràng theo 4 đối tượng (`Guest`, `Sinh viên`, `Giáo viên`, `Admin`)**:
   * **Admin**: Quản trị danh mục học vụ, mở lớp học phần, phân công giảng viên và quản lý toàn bộ tài khoản.
   * **Giáo viên (`TEACHER`)**: Phụ trách các lớp học phần được giao, tạo tài khoản sinh viên và thêm sinh viên vào lớp, biên soạn ngân hàng câu hỏi/đề thi, tổ chức kỳ thi và thống kê điểm.
   * **Sinh viên (`STUDENT`)**: Tham gia làm bài thi thuộc các lớp học phần của mình, xem kết quả và lịch sử thi.
   * **Khách (`GUEST` — chưa đăng nhập)**: Chỉ được xem danh sách và tìm kiếm/lọc các **Lớp học phần đang có** ở bên ngoài (thông tin tổng quan: `MaHocPhan`, `TenLopHocPhan`, học phần, khóa học, học kỳ, khoa, giảng viên); **không được** xem các kỳ thi đang diễn ra hay bất kỳ nội dung/dữ liệu nào bên trong lớp học phần.
3. **Kiến trúc 4 tầng xử lý đề thi**: Tách biệt hoàn toàn **Ngân hàng câu hỏi** (cấp Học phần) → **Ngân hàng đề / Mẫu đề** (hỗ trợ cả 3 chế độ `FIXED`, `MATRIX`, `HYBRID`) → **Kỳ thi / Ca thi** (cấp Lớp học phần) → **Bài làm của sinh viên** (chốt cứng bộ đề theo từng lượt thi).

---

## 2. Phân quyền & Chức năng theo Vai trò

### 2.1. Chi tiết chức năng từng vai trò

| Vai trò | Nhóm chức năng chính |
| :--- | :--- |
| **Admin** | • Quản lý danh mục **Khóa học** (`KhoaHoc`), **Học kỳ** (`HocKy`), **Khoa** (`Khoa`).<br>• Quản lý **Học phần cố định** (`HocPhan`, VD: `IT101 - Lập trình`).<br>• Mở **Lớp học phần** (`LopHocPhan`, mã `24.10`, `24.11`, `24.12`) và phân công **Giáo viên** giảng dạy.<br>• Quản lý toàn bộ tài khoản (`ADMIN`, `TEACHER`, `STUDENT`): tạo mới, cập nhật, khóa/mở khóa, đặt lại mật khẩu.<br>• Xem báo cáo tổng hợp toàn trường/khoa và quản trị ngân hàng câu hỏi dùng chung. |
| **Giáo viên (`TEACHER`)** | • Xem danh sách các **Lớp học phần** mình phụ trách.<br>• **Tạo tài khoản sinh viên** (đơn lẻ hoặc import danh sách) và **Add / Xóa sinh viên** khỏi `DanhSachSinhVien` của lớp học phần mình phụ trách.<br>• Quản lý **Chương** (`Chuong`) và **Ngân hàng câu hỏi** (`CauHoi`, `PhienBanCauHoi`) thuộc các học phần mình dạy (thêm, sửa, xóa mềm, import Excel `.xlsx`, tìm kiếm/lọc).<br>• Tạo và quản lý **Ngân hàng đề / Mẫu đề** (`MauDeThi`) theo cả 3 chế độ (`FIXED`, `MATRIX`, `HYBRID`), xem trước đề rút thử.<br>• Tạo **Kỳ thi** (`KyThi`) cho từng lớp học phần (lấy mẫu đề từ Ngân hàng đề hoặc tạo mới nhanh), cấu hình lịch mở/đóng, thời lượng, số lượt, trộn câu/đáp án, chính sách xem điểm.<br>• Theo dõi tiến độ làm bài, xem chi tiết bài làm, thống kê phổ điểm và xuất bảng điểm của lớp. |
| **Sinh viên (`STUDENT`)** | • Đăng nhập, xem hồ sơ cá nhân (`MaSoSinhVien`, `HoTen`, `Email`) và đổi mật khẩu.<br>• Xem danh sách **Lớp học phần** mà mình đã được giáo viên thêm vào.<br>• Xem danh sách **Kỳ thi** theo trạng thái (*Sắp mở · Đang mở · Đã kết thúc*), tiếp tục lượt thi đang làm dở.<br>• Làm bài thi trực tuyến với đồng hồ đếm ngược, bảng điều hướng câu hỏi, đánh dấu câu xem lại, tự động lưu đáp án.<br>• Xem điểm, xem lại bài làm/đáp án (nếu kỳ thi cho phép) và lịch sử tất cả các lượt thi. |
| **Khách (`GUEST` — chưa đăng nhập)** | • **Được xem bên ngoài**: Trang giới thiệu hệ thống, danh sách & bộ lọc các **Lớp học phần đang có** (`MaHocPhan`, `TenLopHocPhan`, học phần, khóa học, học kỳ, khoa, tên giảng viên phụ trách).<br>• **Không được xem bên trong**: Không được truy cập vào chi tiết bên trong lớp học phần, không thấy các kỳ thi đang diễn ra/sắp mở/đã đóng, không thấy danh sách sinh viên hay tài liệu/đề thi, và không được tham gia làm bài thi (bấm vào lớp sẽ chuyển hướng tới trang đăng nhập). |

### 2.2. Ma trận CRUD (đối chiếu tiêu chí đồ án JSP-Servlet MVC)

| Phân hệ dữ liệu | Xem (Read) | Thêm (Create) | Cập nhật (Update) | Xóa (Delete) | Tìm kiếm / Lọc |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Tài khoản người dùng (`Users`)** | Admin, GV (SV lớp mình) | Admin, GV (tạo SV) | Admin, Cá nhân | Khóa/Xóa mềm (Admin) | Theo `HoTen`, `Username`, `MaSoSinhVien`, `VaiTro` |
| **Khóa / Học kỳ / Khoa / Học phần** | Guest, Admin, GV | Admin | Admin | Xóa mềm (`DangHoatDong = 0`) | Theo mã, tên, trạng thái |
| **Lớp học phần & DSSV** | Guest (chỉ xem danh sách lớp bên ngoài), Admin, GV, SV (lớp của mình) | Admin (mở lớp), GV (add SV) | Admin, GV | GV gỡ SV khỏi `DanhSachSinhVien` | Theo `MaHocPhan`, học kỳ, khoa |
| **Ngân hàng câu hỏi (`CauHoi`)** | Admin, GV | Admin, GV (tay + Excel) | Tạo `PhienBanCauHoi` mới | Xóa mềm (`NgayLuuTru`) | Theo học phần, chương, độ khó, từ khóa |
| **Ngân hàng đề (`MauDeThi`)** | Admin, GV | Admin, GV (3 chế độ) | Sửa cấu hình / tạo bản mới | Xóa mềm (`NgayLuuTru`) | Theo học phần, `CheDoTaoDe`, tiêu đề |
| **Kỳ thi & Bài làm (`KyThi`, `LuotThi`)** | GV (lớp mình), SV (lớp mình) — *Guest không có quyền* | GV (tạo kỳ thi), SV (bắt đầu thi) | GV (sửa lịch/đóng), SV (lưu đáp án) | Xóa nháp / Lưu trữ | Theo `MaHocPhan`, tên kỳ thi, trạng thái |

---

## 3. Mô hình Phân cấp Học vụ

### 3.1. Sơ đồ phân cấp

```mermaid
flowchart TD
    Cohort["Khóa học - KhoaHoc: Khóa 2024"] --> Semester["Học kỳ - HocKy: Học kỳ 1"]
    Semester --> Faculty["Khoa - Khoa: Khoa CNTT"]
    Subject["Học phần cố định - HocPhan: IT101 - Lập trình"] --> Class1["LopHocPhan: 24.10 - Lập trình K26 HK1"]
    Subject --> Class2["LopHocPhan: 24.11 - Lập trình K26 HK1"]
    Subject --> Class3["LopHocPhan: 24.12 - Lập trình K26 HK1"]
    Faculty --> Class1
    Faculty --> Class2
    Faculty --> Class3
    Class1 --> Enroll1["DanhSachSinhVien lớp 24.10"]
    Class2 --> Enroll2["DanhSachSinhVien lớp 24.11"]
    Class3 --> Enroll3["DanhSachSinhVien lớp 24.12"]
```

### 3.2. Tách bạch "Học phần cố định (`HocPhan`)" và "Lớp học phần (`LopHocPhan`)"

Đây là điểm cốt lõi để dữ liệu không bị trùng lặp hoặc vỡ khóa ngoại giữa các học kỳ:

* **Học phần cố định (`HocPhan`)**: Đại diện cho môn học trừu tượng tồn tại lâu dài qua nhiều khóa/năm học.
  * Khóa chính: `Id` (và mã định danh duy nhất `MaMonHoc`, ví dụ `IT101` — *Lập trình*, `SoTinChi`).
  * Toàn bộ **Chương (`Chuong`)**, **Ngân hàng câu hỏi (`CauHoi`)** và **Ngân hàng đề (`MauDeThi`)** đều gắn với `HocPhan.Id`. Nhờ đó, câu hỏi và mẫu đề soạn cho môn *Lập trình* ở Khóa 2024 có thể tái sử dụng lại cho Khóa 2025, 2026.
* **Lớp học phần (`LopHocPhan`)**: Đại diện cho một lớp cụ thể mở trong một `(KhoaHoc, HocKy, Khoa)` cho một `HocPhan`.
  * Khóa chính: **`MaHocPhan`** (ví dụ: `24.10`, `24.11`, `24.12`).
  * Tên hiển thị: **`TenLopHocPhan`** (ví dụ: `Lập trình K26 Học kỳ 1`).
  * Thuộc tính liên kết: `HocPhanId`, `KhoaHocId`, `HocKyId`, `KhoaId`, `GiaoVienId`.
  * Danh sách sinh viên (`DanhSachSinhVien`) và các **Kỳ thi (`KyThi`)** đều gắn trực tiếp vào `LopHocPhan.MaHocPhan`.

---

## 4. Kiến trúc 4 tầng: Ngân hàng câu hỏi, Ngân hàng đề & Kỳ thi

### 4.1. Sơ đồ luồng dữ liệu 4 tầng

```mermaid
flowchart TD
    T1["Tầng 1: Ngân hàng câu hỏi - CauHoi gắn HocPhan IT101"]
    T2["Tầng 2: Ngân hàng đề - MauDeThi gắn HocPhan IT101"]
    M1["Chế độ 1: Đề cố định - FIXED"]
    M2["Chế độ 2: Ma trận ngẫu nhiên - MATRIX"]
    M3["Chế độ 3: Kết hợp Ghim và Ma trận - HYBRID"]
    T3A["Tầng 3: KyThi lớp 24.10 - Lịch thi và Bảng điểm riêng"]
    T3B["Tầng 3: KyThi lớp 24.11 - Lịch thi và Bảng điểm riêng"]
    T4A["Tầng 4: LuotThi SV A - Lưu cứng vào CauHoiLuotThi"]
    T4B["Tầng 4: LuotThi SV B - Lưu cứng vào CauHoiLuotThi"]

    T1 --> T2
    T2 --> M1
    T2 --> M2
    T2 --> M3
    M1 --> T3A
    M2 --> T3A
    M3 --> T3A
    M3 --> T3B
    T3A --> T4A
    T3A --> T4B
```

### 4.2. Tầng 1 — Ngân hàng câu hỏi (gắn với `HocPhan`)

* Mỗi câu hỏi (`CauHoi`) thuộc về một **Học phần cố định (`HocPhanId`)**, còn nội dung chi tiết gắn với một **Chương (`ChuongId`)**.
* Có các thuộc tính lọc phục vụ rút đề theo ma trận:
  * **Độ khó (`DoKho`)**: `EASY` (Dễ), `MEDIUM` (Trung bình), `HARD` (Khó).
  * **Loại câu hỏi (`LoaiCauHoi`)**: `SINGLE_CHOICE` (1 đáp án đúng) hoặc `MULTIPLE_CHOICE` (nhiều đáp án đúng).
  * **Phạm vi chia sẻ (`PhamViChiaSe`)**: `PRIVATE` (chỉ giáo viên tạo dùng) hoặc `SHARED` (các giáo viên dạy cùng học phần có thể dùng chung).
* Hỗ trợ **phiên bản câu hỏi (`PhienBanCauHoi`)**: mỗi lần sửa nội dung hoặc đáp án sẽ tạo `SoPhienBan` mới để không làm sai lệch kết quả các bài thi đã diễn ra trước đó.

### 4.3. Tầng 2 — Ngân hàng đề / Mẫu đề (`MauDeThi`) với 3 chế độ

Mẫu đề cũng gắn với **Học phần cố định (`HocPhanId`)** và cho phép giáo viên chọn 1 trong 3 chế độ thông qua cột `CheDoTaoDe`:

#### Chế độ 1: Đề cố định (`FIXED`)
* **Cách hoạt động**: Giáo viên chủ động chọn đích danh từng câu hỏi từ Ngân hàng câu hỏi đưa vào mẫu đề (lưu trong `CauHoiMauDe` với `LoaiQuyTac = 'FIXED'` và thứ tự `ThuTuHienThi`).
* **Đặc điểm**: Mọi kỳ thi dùng mẫu đề này đều sử dụng đúng tập câu hỏi đã chọn (khi phát cho sinh viên vẫn có thể bật trộn thứ tự câu và trộn đáp án).
* **Phù hợp khi**: Cần đề chuẩn hóa đồng nhất 100% nội dung giữa các lớp hoặc câu hỏi có thứ tự phụ thuộc nhau.

#### Chế độ 2: Đề rút ngẫu nhiên theo ma trận (`MATRIX`)
* **Cách hoạt động**: Giáo viên không chọn câu cụ thể mà khai báo **Ma trận đề** trong bảng `QuyTacMaTranDe (MauDeThiId, ChuongId, DoKho, SoLuongCau)`.
  * Ví dụ ma trận cho môn *Lập trình* (20 câu):
    * Chương 1 (*Biến & Kiểu dữ liệu*): `5 Dễ` + `3 Trung bình`
    * Chương 2 (*Vòng lặp & Mảng*): `4 Trung bình` + `3 Khó`
    * Chương 3 (*Hàm & Con trỏ*): `3 Trung bình` + `2 Khó`
  * Có thể để `ChuongId = NULL` hoặc `DoKho = NULL` nếu muốn rút ngẫu nhiên không phân biệt chương hoặc độ khó ở một dòng quy tắc.
* **Đặc điểm**: Đảm bảo mọi đề phát ra có **cùng cấu trúc kiến thức và độ khó**, nhưng bộ câu hỏi cụ thể của từng sinh viên (hoặc từng lớp) là khác nhau.

#### Chế độ 3: Đề kết hợp (`HYBRID`)
* **Cách hoạt động**: Kết hợp sức mạnh của cả **Đề cố định** và **Ma trận ngẫu nhiên** trong cùng một mẫu đề bằng 2 bảng phối hợp:
  1. Bảng `CauHoiMauDe`:
     * Các câu có `LoaiQuyTac = 'PINNED'` (**Câu ghim bắt buộc**): luôn có mặt trong mọi đề sinh ra (ví dụ: 5 câu trọng tâm mà giáo viên muốn sinh viên nào cũng phải trả lời).
     * Các câu có `LoaiQuyTac = 'EXCLUDED'` (**Câu loại trừ**): bị loại khỏi nguồn rút ngẫu nhiên của mẫu đề này (ví dụ: câu đã từng cho thi thử trên lớp trước đó).
  2. Bảng `QuyTacMaTranDe`:
     * Khai báo số lượng câu cần rút thêm theo từng cặp `(ChuongId, DoKho)`.
     * Khi sinh đề, hệ thống lấy toàn bộ câu `PINNED`, sau đó rút ngẫu nhiên đủ số câu theo từng dòng ma trận từ phần ngân hàng còn lại (đã loại bỏ câu `PINNED`, câu `EXCLUDED` và câu đã xóa mềm).
* **Ví dụ thực tế**: Đề giữa kỳ *Lập trình* gồm **30 câu**:
  * Giáo viên **ghim cố định 5 câu** bài tập đọc code bắt buộc (`PINNED`).
  * Giáo viên **loại trừ 3 câu** vừa chữa mẫu hôm qua (`EXCLUDED`).
  * Cấu hình **Ma trận rút thêm 25 câu** từ các chương còn lại (`10 Dễ + 10 TB + 5 Khó`).
  * Kết quả: Sinh viên nào cũng làm 30 câu đúng chuẩn ma trận, trong đó 5 câu trọng tâm ai cũng gặp và 25 câu còn lại được rút ngẫu nhiên khác nhau.

#### Bảng so sánh 3 chế độ

| Tiêu chí | Đề cố định (`FIXED`) | Ma trận ngẫu nhiên (`MATRIX`) | Kết hợp (`HYBRID`) |
| :--- | :--- | :--- | :--- |
| **Cách chọn câu** | Chọn tay 100% từng câu | Rút 100% theo quy tắc Chương × Độ khó | Câu ghim bắt buộc + Rút theo Ma trận + Loại trừ |
| **Bảng lưu cấu hình** | `CauHoiMauDe` (`FIXED`) | `QuyTacMaTranDe` | `CauHoiMauDe` (`PINNED`/`EXCLUDED`) + `QuyTacMaTranDe` |
| **Kiểm soát câu trọng tâm** | Tuyệt đối | Không đảm bảo câu cụ thể | Đảm bảo ở nhóm `PINNED` |
| **Chống quay cóp giữa các SV** | Trung bình (chỉ trộn vị trí) | Cao (mỗi SV 1 bộ câu khác nhau) | Rất cao (vừa có câu chốt, vừa khác bộ rút) |

### 4.4. Tầng 3 — Kỳ thi / Ca thi theo Lớp học phần (`KyThi`)

Khi tổ chức thi cho một lớp học phần (ví dụ `24.10`), giáo viên có **2 luồng thao tác**:
* **Luồng A (Lấy từ Ngân hàng đề)**: Chọn 1 `MauDeThi` sẵn có thuộc đúng học phần của lớp `24.10` → thiết lập lịch thi và phát hành.
* **Luồng B (Tạo đề mới trực tiếp)**: Tạo mới một `MauDeThi` ngay trong quy trình tạo kỳ thi (hệ thống lưu mẫu đề vào Ngân hàng đề để tái sử dụng cho lớp `24.11`, `24.12` hoặc các khóa sau).

Mỗi bản ghi Kỳ thi (`KyThi`) gắn với **1 Lớp học phần (`MaHocPhan`)** và chứa các cấu hình vận hành riêng của ca thi đó:
* **Thời gian & Lượt thi**: `ThoiGianMo`, `ThoiGianDong`, `ThoiLuongPhut`, `SoLuotToiDa`, `MatKhauHash` (tùy chọn mật khẩu phòng thi).
* **Phạm vi sinh đề (`PhamViRutDe`)**:
  * `PER_ATTEMPT`: Mỗi lượt thi của sinh viên rút một bộ đề mới theo mẫu (phù hợp với `MATRIX` / `HYBRID`).
  * `SHARED`: Rút 1 bộ đề chung duy nhất khi phát hành kỳ thi lưu vào `BoCauHoiKyThi` để cả lớp thi cùng 1 bộ câu hỏi (chỉ xáo thứ tự câu/đáp án).
* **Tùy chọn trộn**: `TronCauHoi` (trộn thứ tự câu hỏi) và `TronDapAn` (trộn thứ tự phương án A/B/C/D).
* **Chính sách công bố (`ChinhSachXemDapAn`)**: `SCORE_ONLY` (chỉ xem điểm), `AFTER_SUBMIT` (xem đáp án ngay sau khi nộp), hoặc `AFTER_CLOSE` (chỉ cho xem đáp án sau khi kỳ thi kết thúc hoàn toàn).
* **Trạng thái vòng đời**: `DRAFT` (Nháp) → `PUBLISHED` (Đang phát hành) → `CLOSED` (Ngừng nhận lượt mới) → `ARCHIVED` (Lưu trữ).

### 4.5. Tầng 4 — Bài làm của sinh viên (`LuotThi`)

* Ngay tại thời điểm sinh viên bấm **"Bắt đầu làm bài"**, hệ thống thực hiện trong 1 transaction:
  1. Kiểm tra điều kiện hợp lệ (sinh viên thuộc `DanhSachSinhVien` của lớp `MaHocPhan`, kỳ thi đang `PUBLISHED`, trong khung giờ `ThoiGianMo..ThoiGianDong`, còn lượt thi, đúng mật khẩu nếu có).
  2. Chạy thuật toán sinh bộ câu hỏi cho lượt thi đó và ghi cứng vào `CauHoiLuotThi` (kèm `PhienBanCauHoiId`, `ThuTuHienThi` và `ThuTuDapAnJson` nếu trộn đáp án).
  3. Thiết lập `ThoiGianBatDau` và `HanNopBai = min(ThoiGianBatDau + ThoiLuongPhut, ThoiGianDong)`.
* Nhờ lưu cứng ở `CauHoiLuotThi`, mọi thao tác tải lại trang (F5), chuyển câu, mất mạng tạm thời hay đăng nhập lại trên thiết bị khác đều giữ nguyên đúng đề và các đáp án đã auto-save trong `DapAnLuotThi`.

---

## 5. Thuật toán sinh đề & Kiểm tra hợp lệ cho cả 3 chế độ

### 5.1. Kiểm tra điều kiện trước khi Lưu mẫu đề / Phát hành kỳ thi

Mọi mẫu đề đều phải vượt qua bước kiểm tra tính khả thi trước khi chuyển sang `READY` hoặc gắn vào kỳ thi `PUBLISHED`:

```text
Hàm validateMauDe(mauDe):
  1. Lấy danh sách câu hỏi hợp lệ trong Ngân hàng của HocPhanId:
     (NgayLuuTru IS NULL, TrangThai = 'READY', và thuộc quyền sử dụng của GV tạo đề)

  2. Nếu CheDoTaoDe == 'FIXED':
     - Lấy các câu LoaiQuyTac = 'FIXED' trong CauHoiMauDe.
     - Kiểm tra số lượng >= 1 và tất cả câu hỏi đều tồn tại, chưa bị xóa mềm, thuộc đúng HocPhanId.

  3. Nếu CheDoTaoDe == 'MATRIX':
     - Lấy danh sách các dòng quy tắc trong QuyTacMaTranDe.
     - Tổng SoLuongCau của tất cả các dòng phải >= 1.
     - Với từng dòng (ChuongId, DoKho, SoLuongCan):
       Đếm số câu hợp lệ trong ngân hàng khớp (ChuongId, DoKho) mà chưa bị dùng ở dòng hẹp hơn.
       Nếu availableCount < SoLuongCan -> Báo lỗi thiếu câu hỏi ở ô ma trận tương ứng.

  4. Nếu CheDoTaoDe == 'HYBRID':
     - Kiểm tra không có CauHoiId nào vừa là PINNED vừa là EXCLUDED.
     - Lấy tập PINNED (bắt buộc phải hợp lệ và thuộc đúng HocPhanId).
     - Lấy tập EXCLUDED.
     - Với từng dòng quy tắc (ChuongId, DoKho, SoLuongCan) trong QuyTacMaTranDe:
       Đếm số câu hợp lệ khớp (ChuongId, DoKho) KHÔNG nằm trong PINNED và KHÔNG nằm trong EXCLUDED.
       Nếu availableCount < SoLuongCan -> Báo lỗi thiếu câu hỏi ở ô ma trận tương ứng.
     - Tổng số câu của đề = |PINNED| + SUM(SoLuongCan) >= 1.
```

> **Lưu ý khi ma trận có cả dòng cụ thể và dòng tổng quát**: Ví dụ dòng 1 yêu cầu *Chương 1 - Khó: 3 câu*, dòng 2 yêu cầu *Chương 1 - Mọi độ khó: 5 câu*. Khi rút đề, luôn xử lý các dòng **cụ thể nhất trước** (`ChuongId IS NOT NULL AND DoKho IS NOT NULL` → chỉ `ChuongId` hoặc chỉ `DoKho` → cả hai `NULL`) và loại các câu đã rút ra khỏi tập ứng viên trước khi rút cho dòng tiếp theo để **không bao giờ rút trùng câu hỏi** trong một đề.

### 5.2. Thuật toán rút câu hỏi khi phát đề

```text
Hàm rutCauHoiChoLuotThi(kyThi, mauDe):
  selected = []

  Nếu mauDe.CheDoTaoDe == 'FIXED':
    selected = lấy các câu FIXED của mauDe theo ThuTuHienThi (kèm latest READY PhienBanCauHoiId)

  Nếu mauDe.CheDoTaoDe == 'MATRIX':
    usedIds = {}
    Sắp xếp rules theo độ ưu tiên giảm dần:
      (ChuongId != null) + (DoKho != null) DESC
    Với mỗi rule in rules:
      candidates = truy vấn ngẫu nhiên `rule.SoLuongCau` câu hợp lệ thuộc HocPhanId
                   khớp rule.ChuongId (nếu khác null)
                   khớp rule.DoKho (nếu khác null)
                   và Id NOT IN usedIds
      Nếu candidates.size() < rule.SoLuongCau -> Ném lỗi không đủ câu hỏi
      selected.addAll(candidates)
      usedIds.addAll(candidates.ids)

  Nếu mauDe.CheDoTaoDe == 'HYBRID':
    pinned = lấy các câu PINNED của mauDe
    excluded = lấy các câu EXCLUDED của mauDe
    selected.addAll(pinned)
    usedIds = union(pinned.ids, excluded.ids)
    Sắp xếp rules theo độ ưu tiên giảm dần như MATRIX
    Với mỗi rule in rules:
      candidates = truy vấn ngẫu nhiên `rule.SoLuongCau` câu hợp lệ thuộc HocPhanId
                   khớp rule.ChuongId (nếu khác null)
                   khớp rule.DoKho (nếu khác null)
                   và Id NOT IN usedIds
      Nếu candidates.size() < rule.SoLuongCau -> Ném lỗi không đủ câu hỏi
      selected.addAll(candidates)
      usedIds.addAll(candidates.ids)

  Nếu kyThi.TronCauHoi == true:
    Collections.shuffle(selected)

  Nếu kyThi.TronDapAn == true:
    Với mỗi câu q in selected:
      Trộn ngẫu nhiên danh sách PhuongAnTraLoi.Id của q và lưu thứ tự vào CauHoiLuotThi

  Ghi danh sách selected với ThuTuHienThi = 1..selected.size() vào CauHoiLuotThi
```

### 5.3. Công thức chấm điểm tự động (thang điểm 10)

* Mỗi câu hỏi trong `CauHoiLuotThi` được tính là **đúng (1 điểm câu)** khi và chỉ khi:
  * Tập `PhuongAnId` sinh viên đã chọn trong `DapAnLuotThi` **khớp chính xác 100%** với tập các phương án có `LaDapAnDung = 1` của `PhienBanCauHoiId` đó (chọn đúng hết phương án đúng và không chọn nhầm phương án sai).
* Điểm tổng kết của lượt làm bài:

$$\text{Điểm} = \text{ROUND}\left(\frac{\text{Số câu đúng}}{\text{Tổng số câu trong LuotThi}} \times 10,\ 2\right)$$

---

## 6. Thiết kế Cơ sở dữ liệu **`HeThongThiTracNghiem`** (ERD & Mô tả bảng)

### 6.1. Sơ đồ thực thể liên kết (ERD)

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

### 6.2. Chi tiết các bảng dữ liệu

#### Nhóm 1: Người dùng & Học vụ

| Bảng | Khóa chính | Khóa ngoại & Cột quan trọng |
| :--- | :--- | :--- |
| **`Users`** | `Id` | `Username` (UNIQUE), `PasswordHash`, `HoTen`, `MaSoSinhVien` (chỉ SV có), `Email`, `VaiTro` (`ADMIN`, `TEACHER`, `STUDENT`), `TrangThai` (`ACTIVE`, `LOCKED`), `NguoiTao` → `Users(Id)`, `NgayTao` |
| **`KhoaHoc`** | `Id` | `MaKhoaHoc` (UNIQUE, VD: `K2024`), `TenKhoaHoc` (`Khóa 2024`), `DangHoatDong` |
| **`HocKy`** | `Id` | `KhoaHocId` → `KhoaHoc(Id)`, `MaHocKy` (`HK1`, `HK2`), `TenHocKy` (`Học kỳ 1`), `NgayBatDau`, `NgayKetThuc`, `DangHoatDong` |
| **`Khoa`** | `Id` | `MaKhoa` (UNIQUE, VD: `CNTT`), `TenKhoa` (`Khoa Công nghệ Thông tin`), `DangHoatDong` |
| **`HocPhan`** | `Id` | `MaMonHoc` (UNIQUE, VD: `IT101`), `TenHocPhan` (`Lập trình`), `KhoaId` → `Khoa(Id)`, `SoTinChi`, `DangHoatDong` |
| **`LopHocPhan`** | **`MaHocPhan`** | **PK `MaHocPhan`** (`24.10`, `24.11`, `24.12`), `TenLopHocPhan` (`Lập trình K26 Học kỳ 1`), `HocPhanId` → `HocPhan(Id)`, `KhoaHocId` → `KhoaHoc(Id)`, `HocKyId` → `HocKy(Id)`, `KhoaId` → `Khoa(Id)`, `GiaoVienId` → `Users(Id)`, `TrangThai` (`OPEN`, `CLOSED`, `ARCHIVED`), `NgayTao` |
| **`DanhSachSinhVien`** | `(MaHocPhan, SinhVienId)` | `MaHocPhan` → `LopHocPhan(MaHocPhan)`, `SinhVienId` → `Users(Id)`, `NguoiThem` → `Users(Id)`, `NgayThamGia` |

#### Nhóm 2: Ngân hàng câu hỏi (gắn với `HocPhan`)

| Bảng | Khóa chính | Khóa ngoại & Cột quan trọng |
| :--- | :--- | :--- |
| **`Chuong`** | `Id` | `HocPhanId` → `HocPhan(Id)`, `TenChuong`, `ThuTuChuong`, `DangHoatDong` |
| **`CauHoi`** | `Id` | `HocPhanId` → `HocPhan(Id)`, `PhamViChiaSe` (`PRIVATE`, `SHARED`), `NguoiTao` → `Users(Id)`, `NgayTao`, `NgayLuuTru` (NULL = đang hoạt động) |
| **`PhienBanCauHoi`** | `Id` | `CauHoiId` → `CauHoi(Id)`, `SoPhienBan`, `ChuongId` → `Chuong(Id)`, `DoKho` (`EASY`, `MEDIUM`, `HARD`), `LoaiCauHoi` (`SINGLE_CHOICE`, `MULTIPLE_CHOICE`), `NoiDung`, `GiaiThich`, `TrangThai` (`DRAFT`, `READY`), `NguoiTao` → `Users(Id)`, `NgayTao` |
| **`PhuongAnTraLoi`** | `Id` | `PhienBanCauHoiId` → `PhienBanCauHoi(Id)`, `NoiDung`, `ThuTuHienThi`, `LaDapAnDung` |

#### Nhóm 3: Ngân hàng đề / Mẫu đề (gắn với `HocPhan`)

| Bảng | Khóa chính | Khóa ngoại & Cột quan trọng |
| :--- | :--- | :--- |
| **`MauDeThi`** | `Id` | `HocPhanId` → `HocPhan(Id)`, `TieuDe`, `MoTa`, `CheDoTaoDe` (`FIXED`, `MATRIX`, `HYBRID`), `PhamViChiaSe` (`PRIVATE`, `SHARED`), `TrangThai` (`DRAFT`, `READY`), `NguoiTao` → `Users(Id)`, `NgayTao`, `NgayLuuTru` |
| **`CauHoiMauDe`** | `(MauDeThiId, CauHoiId)` | `MauDeThiId` → `MauDeThi(Id)`, `CauHoiId` → `CauHoi(Id)`, `LoaiQuyTac` (`FIXED`, `PINNED`, `EXCLUDED`), `ThuTuHienThi` (dùng cho `FIXED` hoặc sắp đầu đề `PINNED`) |
| **`QuyTacMaTranDe`** | `Id` | `MauDeThiId` → `MauDeThi(Id)`, `ChuongId` → `Chuong(Id)` (NULL = mọi chương), `DoKho` (NULL = mọi độ khó), `SoLuongCau` |

#### Nhóm 4: Kỳ thi theo Lớp học phần & Bài làm Sinh viên

| Bảng | Khóa chính | Khóa ngoại & Cột quan trọng |
| :--- | :--- | :--- |
| **`KyThi`** | `Id` | `MaKyThi` (UNIQUE), `MaHocPhan` → `LopHocPhan(MaHocPhan)`, `MauDeThiId` → `MauDeThi(Id)`, `TieuDe`, `MoTa`, `PhamViRutDe` (`PER_ATTEMPT`, `SHARED`), `TronCauHoi`, `TronDapAn`, `ThoiGianMo`, `ThoiGianDong`, `ThoiLuongPhut`, `SoLuotToiDa`, `MatKhauHash` (NULL nếu không cần mật khẩu), `ChinhSachXemDapAn` (`SCORE_ONLY`, `AFTER_SUBMIT`, `AFTER_CLOSE`), `TrangThai` (`DRAFT`, `PUBLISHED`, `CLOSED`, `ARCHIVED`), `NguoiTao` → `Users(Id)`, `NgayTao` |
| **`BoCauHoiKyThi`** | `(KyThiId, CauHoiId)` | Dùng khi `PhamViRutDe = 'SHARED'`: chốt danh sách câu (`CauHoiId`, `PhienBanCauHoiId`, `ThuTuHienThi`) ngay lúc phát hành kỳ thi |
| **`LuotThi`** | `Id` | `KyThiId` → `KyThi(Id)`, `SinhVienId` → `Users(Id)` (`NOT NULL` — chỉ sinh viên thuộc lớp học phần mới được tham gia thi), `LanThiThu`, `ThoiGianBatDau`, `HanNopBai`, `ThoiGianNop`, `TrangThai` (`IN_PROGRESS`, `SUBMITTED`, `EXPIRED`), `SoCauDung`, `DiemSo`, `SlotDangLam` |
| **`CauHoiLuotThi`** | `(LuotThiId, CauHoiId)` | `LuotThiId` → `LuotThi(Id)`, `CauHoiId` → `CauHoi(Id)`, `PhienBanCauHoiId` → `PhienBanCauHoi(Id)`, `ThuTuHienThi`, `ThuTuDapAnJson` (thứ tự `PhuongAnTraLoi.Id` đã trộn cho SV) |
| **`DapAnLuotThi`** | `(LuotThiId, CauHoiId, PhuongAnId)` | `LuotThiId`, `CauHoiId`, `PhienBanCauHoiId` → `CauHoiLuotThi`, `PhuongAnId` → `PhuongAnTraLoi(Id)`, `ThoiGianLuu` |

---

## 7. Xử lý các bài toán "bẫy" thực tế & Toàn vẹn dữ liệu

1. **Sửa hoặc xóa câu hỏi khi đã có sinh viên thi**:
   * **Không `DELETE` vật lý** bất kỳ câu hỏi nào đã từng phát sinh `CauHoiLuotThi`; chỉ cập nhật `NgayLuuTru = NOW()` (xóa mềm) để ẩn khỏi các đề thi tương lai.
   * **Khi sửa câu hỏi**: Nếu câu hỏi chưa từng xuất hiện trong lượt thi nào, có thể cập nhật trực tiếp; nếu đã có bài thi tham chiếu đến, bắt buộc tạo một bản ghi mới trong `PhienBanCauHoi` (`SoPhienBan + 1`) cùng tập `PhuongAnTraLoi` mới. Các bài thi cũ vẫn tham chiếu `PhienBanCauHoiId` cũ nên điểm số và đáp án lịch sử không bị sai lệch.
2. **Sửa Mẫu đề khi đã có Kỳ thi `PUBLISHED` sử dụng mẫu đề đó**:
   * Nếu Kỳ thi dùng `PhamViRutDe = 'SHARED'`, danh sách câu hỏi đã được đóng băng vào `BoCauHoiKyThi` tại thời điểm phát hành.
   * Nếu Kỳ thi dùng `PhamViRutDe = 'PER_ATTEMPT'`, không cho phép sửa trực tiếp quy tắc của `MauDeThi` đang gắn với kỳ thi đang mở (hoặc tự động nhân bản ra một `MauDeThi` mới khi giáo viên chỉnh sửa) để đảm bảo các sinh viên thi cùng một kỳ thi có cấu trúc đề công bằng như nhau.
3. **Phân quyền giữa nhiều Giáo viên cùng dạy 1 Học phần**:
   * Giáo viên chỉ được sửa/xóa câu hỏi và mẫu đề do chính mình tạo (`NguoiTao = currentTeacherId`), trừ `ADMIN`.
   * Giáo viên chỉ nhìn thấy và sử dụng các câu hỏi/mẫu đề của người khác trong cùng `HocPhanId` khi trạng thái là `PhamViChiaSe = 'SHARED'`.
   * Giáo viên chỉ được tạo kỳ thi, add sinh viên và xem bảng điểm cho các `LopHocPhan` mà mình là `GiaoVienId` phụ trách.
4. **Bảo mật & Chống gian lận mức ứng dụng**:
   * Lưu mật khẩu bằng **PBKDF2-HMAC-SHA256** hoặc **BCrypt**; mọi request `POST` phải kiểm tra **CSRF token**; `RoleFilter` kiểm tra cả vai trò (`ADMIN`/`TEACHER`/`STUDENT`) lẫn quyền sở hữu lớp học phần trước khi truy cập dữ liệu.
   * **Giới hạn truy cập của Khách (`GUEST`)**: Chỉ cho phép `GUEST` truy cập các URL công khai bên ngoài (như `/`, `/classes` — xem/lọc danh sách `LopHocPhan` ở mức tổng quan). Mọi URL đi sâu vào chi tiết bên trong lớp học phần, danh sách kỳ thi đang mở, làm bài thi hoặc vùng `/student/*`, `/teacher/*`, `/admin/*` đều bị chặn và chuyển hướng về `/login`.
   * Đồng hồ đếm ngược tính theo `serverTime` và `HanNopBai`; có tác vụ nền (`ScheduledExecutorService`) định kỳ tự động chấm điểm và chuyển các bài quá hạn sang trạng thái `EXPIRED`.
   * Kiểm soát đồng thời (concurrency): ràng buộc mỗi sinh viên chỉ có tối đa 1 lượt `IN_PROGRESS` trên một kỳ thi và xử lý xung đột khi mở bài thi ở nhiều tab trình duyệt.

---

## 8. Cấu trúc mã nguồn chuẩn JSP-Servlet MVC

```text
src/main/
├── java/
│   ├── config/
│   │   ├── DBContext.java                  # Kết nối JDBC tới DB HeThongThiTracNghiem
│   │   ├── EncodingListener.java           # Ép UTF-8 cho request/response
│   │   └── ExamHousekeepingListener.java   # Tác vụ nền tự chốt LuotThi hết giờ
│   │
│   ├── filter/
│   │   └── RoleFilter.java                 # Cho phép Guest chỉ xem /lop-hoc-phan bên ngoài;
│   │                                       # chặn mọi endpoint bên trong lớp/kỳ thi & check role
│   │
│   ├── model/
│   │   ├── BEAN/                           # 19 Bean khớp 1-1 với 19 bảng DB
│   │   │   ├── User.java                   # Users
│   │   │   ├── KhoaHoc.java
│   │   │   ├── HocKy.java
│   │   │   ├── Khoa.java
│   │   │   ├── HocPhan.java
│   │   │   ├── LopHocPhan.java
│   │   │   ├── DanhSachSinhVien.java
│   │   │   ├── Chuong.java
│   │   │   ├── CauHoi.java
│   │   │   ├── PhienBanCauHoi.java
│   │   │   ├── PhuongAnTraLoi.java
│   │   │   ├── MauDeThi.java
│   │   │   ├── CauHoiMauDe.java
│   │   │   ├── QuyTacMaTranDe.java
│   │   │   ├── KyThi.java
│   │   │   ├── BoCauHoiKyThi.java
│   │   │   ├── LuotThi.java
│   │   │   ├── CauHoiLuotThi.java
│   │   │   └── DapAnLuotThi.java
│   │   │
│   │   ├── DAO/                            # 9 DAO chỉ làm việc với SQL/JDBC
│   │   │   ├── UserDAO.java                # Users
│   │   │   ├── HocVuDAO.java               # KhoaHoc, HocKy, Khoa, HocPhan
│   │   │   ├── LopHocPhanDAO.java          # LopHocPhan, DanhSachSinhVien
│   │   │   ├── ChuongDAO.java              # Chuong
│   │   │   ├── CauHoiDAO.java              # CauHoi, PhienBanCauHoi, PhuongAnTraLoi
│   │   │   ├── MauDeThiDAO.java            # MauDeThi, CauHoiMauDe, QuyTacMaTranDe
│   │   │   ├── KyThiDAO.java               # KyThi, BoCauHoiKyThi
│   │   │   ├── LuotThiDAO.java             # LuotThi, CauHoiLuotThi, DapAnLuotThi
│   │   │   └── ThongKeDAO.java             # Thống kê điểm theo lớp / kỳ thi
│   │   │
│   │   └── BO/                             # 9 BO xử lý validate & nghiệp vụ
│   │       ├── AuthBO.java                 # Đăng nhập, băm mật khẩu (kèm PasswordHasher.java)
│   │       ├── UserBO.java                 # Quản lý tài khoản (Admin, GV tạo SV)
│   │       ├── HocVuBO.java                # Quản lý KhoaHoc, HocKy, Khoa, HocPhan
│   │       ├── LopHocPhanBO.java           # Quản lý LopHocPhan, DSSV, lọc công khai Guest
│   │       ├── CauHoiBO.java               # Quản lý Chuong & CauHoi (versioning + xóa mềm)
│   │       ├── ImportCauHoiBO.java         # Nhập câu hỏi từ Excel .xlsx
│   │       ├── MauDeThiBO.java             # Validate & rút đề 3 chế độ FIXED / MATRIX / HYBRID
│   │       ├── KyThiBO.java                # Tạo, phát hành, đóng KyThi
│   │       └── LuotThiBO.java              # Bắt đầu thi, trộn câu/đáp án, nộp bài, chấm điểm
│   │
│   └── controller/
│       ├── CongKhaiLopServlet.java         # Guest: xem & lọc LopHocPhan bên ngoài (/lop-hoc-phan)
│       ├── auth/
│       │   ├── LoginServlet.java           # /login
│       │   ├── LogoutServlet.java          # /logout
│       │   └── RegisterServlet.java        # /register
│       ├── admin/
│       │   ├── AdminHomeServlet.java       # /admin/home
│       │   ├── HocVuServlet.java           # /admin/hoc-vu
│       │   ├── AdminLopHocPhanServlet.java # /admin/lop-hoc-phan
│       │   └── AdminUserServlet.java       # /admin/users
│       ├── teacher/
│       │   ├── TeacherHomeServlet.java     # /teacher/home
│       │   ├── TeacherLopServlet.java      # /teacher/lop-hoc-phan
│       │   ├── ChuongServlet.java          # /teacher/chuong
│       │   ├── CauHoiServlet.java          # /teacher/cau-hoi
│       │   ├── ImportCauHoiServlet.java    # /teacher/cau-hoi/import
│       │   ├── MauDeThiServlet.java        # /teacher/mau-de-thi
│       │   └── KyThiServlet.java           # /teacher/ky-thi
│       └── student/
│           ├── StudentHomeServlet.java     # /student/home
│           ├── StudentLopServlet.java      # /student/lop-hoc-phan
│           ├── LamBaiThiServlet.java       # /student/lam-bai
│           └── KetQuaThiServlet.java       # /student/ket-qua
│
└── webapp/
    ├── assets/
    │   ├── css/
    │   └── js/
    └── WEB-INF/
        ├── web.xml                         # welcome-file trỏ tới CongKhaiLopServlet
        └── views/
            ├── shared/
            │   ├── Header.jspf
            │   ├── Sidebar.jspf
            │   └── Pagination.jspf
            ├── errors/
            │   ├── AccessDenied.jsp
            │   ├── NotFound.jsp
            │   └── ServerError.jsp
            ├── public/
            │   └── LopHocPhan.jsp          # Guest xem danh sách lớp bên ngoài
            ├── auth/
            │   ├── Login.jsp
            │   └── Register.jsp
            ├── admin/
            │   ├── AdminHome.jsp
            │   ├── HocVu.jsp
            │   ├── LopHocPhan.jsp
            │   └── Users.jsp
            ├── teacher/
            │   ├── TeacherHome.jsp
            │   ├── LopHocPhanChiTiet.jsp
            │   ├── Chuong.jsp
            │   ├── CauHoiList.jsp
            │   ├── CauHoiForm.jsp
            │   ├── ImportCauHoi.jsp
            │   ├── MauDeThiList.jsp
            │   ├── MauDeThiForm.jsp
            │   ├── MauDeThiPreview.jsp
            │   ├── KyThiList.jsp
            │   ├── KyThiForm.jsp
            │   └── KetQuaLop.jsp
            └── student/
                ├── StudentHome.jsp
                ├── LopCuaToi.jsp
                ├── KyThiLop.jsp
                ├── LamBaiThi.jsp
                ├── KetQuaThi.jsp
                └── LichSuThi.jsp
```
