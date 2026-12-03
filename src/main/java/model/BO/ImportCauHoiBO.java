package model.BO;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import model.BEAN.Chuong;
import model.BEAN.PhienBanCauHoi;
import model.BEAN.PhuongAnTraLoi;
import model.DAO.CauHoiDAO;
import model.DAO.ChuongDAO;

public class ImportCauHoiBO {

    public static class ImportResult {
        private int importedCount;
        private final List<String> errors = new ArrayList<>();

        public int getImportedCount() { return importedCount; }
        public void setImportedCount(int importedCount) { this.importedCount = importedCount; }
        public List<String> getErrors() { return errors; }
    }

    private final ChuongDAO chuongDAO = new ChuongDAO();
    private final CauHoiDAO cauHoiDAO = new CauHoiDAO();

    public void taoFileMau(OutputStream out) throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("CauHoi");
            Row header = sheet.createRow(0);
            String[] cols = {
                "NoiDung", "TenChuong", "DoKho (EASY/MEDIUM/HARD)",
                "LoaiCauHoi (SINGLE_CHOICE/MULTIPLE_CHOICE)",
                "DapAnA", "DapAnB", "DapAnC", "DapAnD",
                "DapAnDung (VD: A hoặc A,C)"
            };
            for (int i = 0; i < cols.length; i++) {
                header.createCell(i).setCellValue(cols[i]);
            }

            Row sample = sheet.createRow(1);
            sample.createCell(0).setCellValue("Ngôn ngữ lập trình Java chạy trên máy ảo nào?");
            sample.createCell(1).setCellValue("Chương 1: Biến và Kiểu dữ liệu");
            sample.createCell(2).setCellValue("EASY");
            sample.createCell(3).setCellValue("SINGLE_CHOICE");
            sample.createCell(4).setCellValue("CLR");
            sample.createCell(5).setCellValue("JVM");
            sample.createCell(6).setCellValue("V8");
            sample.createCell(7).setCellValue("CPython");
            sample.createCell(8).setCellValue("B");

            for (int i = 0; i < cols.length; i++) {
                sheet.autoSizeColumn(i);
            }
            wb.write(out);
        }
    }

    public ImportResult nhapTuExcel(InputStream in, long hocPhanId, Long defaultChuongId, long userId)
            throws IOException, SQLException {
        ImportResult result = new ImportResult();
        Map<String, Long> chuongMap = new HashMap<>();
        for (Chuong c : chuongDAO.findByHocPhan(hocPhanId, true)) {
            chuongMap.put(c.getTenChuong().trim().toLowerCase(Locale.ROOT), c.getId());
        }

        DataFormatter fmt = new DataFormatter();
        try (XSSFWorkbook wb = new XSSFWorkbook(in)) {
            Sheet sheet = wb.getNumberOfSheets() > 0 ? wb.getSheetAt(0) : null;
            if (sheet == null) {
                throw new IllegalArgumentException("File Excel không có trang tính nào.");
            }

            int lastRow = sheet.getLastRowNum();
            for (int r = 1; r <= lastRow; r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                String noiDung = cell(fmt, row, 0);
                if (noiDung.isEmpty()) continue;

                String tenChuong = cell(fmt, row, 1);
                String doKho = normalizeDifficulty(cell(fmt, row, 2));
                String loai = normalizeType(cell(fmt, row, 3));
                String[] opts = {
                    cell(fmt, row, 4), cell(fmt, row, 5), cell(fmt, row, 6), cell(fmt, row, 7)
                };
                String dapAnDung = cell(fmt, row, 8).toUpperCase(Locale.ROOT);

                Long chuongId = defaultChuongId;
                if (!tenChuong.isEmpty()) {
                    Long mapped = chuongMap.get(tenChuong.toLowerCase(Locale.ROOT));
                    if (mapped != null) chuongId = mapped;
                }

                Set<Integer> correctIdx = parseCorrectLetters(dapAnDung);
                List<PhuongAnTraLoi> optionList = new ArrayList<>();
                int correctCount = 0;
                for (int i = 0; i < opts.length; i++) {
                    if (opts[i].isEmpty()) continue;
                    boolean ok = correctIdx.contains(i + 1);
                    PhuongAnTraLoi pa = new PhuongAnTraLoi();
                    pa.setNoiDung(opts[i]);
                    pa.setThuTuHienThi(optionList.size() + 1);
                    pa.setLaDapAnDung(ok);
                    optionList.add(pa);
                    if (ok) correctCount++;
                }

                if (optionList.size() < 2) {
                    result.getErrors().add("Dòng " + (r + 1) + ": cần ít nhất 2 đáp án.");
                    continue;
                }
                if ("SINGLE_CHOICE".equals(loai) && correctCount != 1) {
                    result.getErrors().add("Dòng " + (r + 1) + ": SINGLE_CHOICE phải có đúng 1 đáp án đúng.");
                    continue;
                }
                if ("MULTIPLE_CHOICE".equals(loai) && correctCount < 2) {
                    result.getErrors().add("Dòng " + (r + 1) + ": MULTIPLE_CHOICE phải có ít nhất 2 đáp án đúng.");
                    continue;
                }

                PhienBanCauHoi pb = new PhienBanCauHoi();
                pb.setChuongId(chuongId);
                pb.setDoKho(doKho);
                pb.setLoaiCauHoi(loai);
                pb.setNoiDung(noiDung);
                pb.setTrangThai("READY");

                cauHoiDAO.createQuestion(hocPhanId, "SHARED", userId, pb, optionList);
                result.setImportedCount(result.getImportedCount() + 1);
            }
        }
        return result;
    }

    private static String cell(DataFormatter fmt, Row row, int col) {
        return row.getCell(col) == null ? "" : fmt.formatCellValue(row.getCell(col)).trim();
    }

    private static String normalizeDifficulty(String raw) {
        String upper = raw.toUpperCase(Locale.ROOT);
        if (upper.contains("EASY") || upper.contains("DỄ") || upper.contains("DE")) return "EASY";
        if (upper.contains("HARD") || upper.contains("KHÓ") || upper.contains("KHO")) return "HARD";
        return "MEDIUM";
    }

    private static String normalizeType(String raw) {
        String upper = raw.toUpperCase(Locale.ROOT);
        return upper.contains("MULTI") || upper.contains("NHIỀU") ? "MULTIPLE_CHOICE" : "SINGLE_CHOICE";
    }

    private static Set<Integer> parseCorrectLetters(String raw) {
        Set<Integer> set = new HashSet<>();
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch >= 'A' && ch <= 'D') {
                set.add((ch - 'A') + 1);
            }
        }
        return set;
    }
}
