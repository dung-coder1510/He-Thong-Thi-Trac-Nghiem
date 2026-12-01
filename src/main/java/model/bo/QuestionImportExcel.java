package model.bo;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbookType;

import model.bo.BankBO.InputException;

public final class QuestionImportExcel {

    public static final int MAX_ROWS = 2000;
    private static final int MAX_COLUMNS = 64;
    private static final int MAX_CHARACTERS = 3_000_000;

    static {
        ZipSecureFile.setMaxEntrySize(20L * 1024 * 1024);
        ZipSecureFile.setMaxFileCount(250);
    }

    public enum Field {
        SUBJECT("Mã môn", "ma mon", "ma mon hoc", "mon hoc", "subject", "subject code"),
        TOPIC("Chủ đề", "chu de", "topic"),
        DIFFICULTY("Độ khó", "do kho", "difficulty"),
        TYPE("Dạng câu", "dang cau", "dang cau hoi", "loai cau", "loai cau hoi", "question type"),
        QUESTION("Nội dung câu hỏi", "noi dung cau hoi", "noi dung", "cau hoi", "question"),
        A("A", "a", "phuong an a", "dap an a", "option a"),
        B("B", "b", "phuong an b", "dap an b", "option b"),
        C("C", "c", "phuong an c", "dap an c", "option c"),
        D("D", "d", "phuong an d", "dap an d", "option d"),
        E("E", "e", "phuong an e", "dap an e", "option e"),
        F("F", "f", "phuong an f", "dap an f", "option f"),
        ANSWER("Đáp án đúng", "dap an dung", "dap an", "cau tra loi dung", "correct answer", "correct answers"),
        REFERENCE("STT", "stt", "so thu tu", "no", "number");

        private final String label;
        private final Set<String> aliases;

        Field(String label, String... aliases) {
            this.label = label;
            this.aliases = Set.of(aliases);
        }

        public String getLabel() { return label; }
        public String getKey() { return name(); }
    }

    public record RawRow(int number, List<String> cells, Set<Integer> invalidColumns) {
        public int getNumber() { return number; }
        public List<String> getCells() { return cells; }
    }

    public record RawSheet(int index, String name, List<RawRow> rows) {
        public int getIndex() { return index; }
        public String getName() { return name; }
        public List<RawRow> getHeaders() { return rows; }

        public RawRow header(int number) throws InputException {
            return rows.stream().filter(row -> row.number() == number).findFirst()
                    .orElseThrow(() -> new InputException("Dòng tiêu đề không có dữ liệu trong trang tính này."));
        }
    }

    public record Header(RawSheet sheet, RawRow row, Map<Field, Integer> fields) {
    }

    public List<RawSheet> read(InputStream input) throws IOException, InputException {
        List<RawSheet> sheets = new ArrayList<>();
        DataFormatter formatter = new DataFormatter(Locale.ROOT);
        int totalRows = 0;
        int totalCharacters = 0;

        try (XSSFWorkbook workbook = new XSSFWorkbook(input)) {
            if (workbook.getWorkbookType() != XSSFWorkbookType.XLSX) {
                throw new InputException("Chọn một file Excel .xlsx.");
            }
            for (int index = 0; index < workbook.getNumberOfSheets(); index++) {
                Sheet sheet = workbook.getSheetAt(index);
                List<RawRow> rows = new ArrayList<>();
                for (Row row : sheet) {
                    List<String> cells = new ArrayList<>();
                    Set<Integer> errors = new HashSet<>();
                    int last = Math.min(row.getLastCellNum(), MAX_COLUMNS);
                    boolean populated = false;
                    for (int column = 0; column < last; column++) {
                        Cell cell = row.getCell(column);
                        String value = "";
                        if (cell != null) {
                            if (cell.getCellType() == CellType.FORMULA) {
                                errors.add(column);
                                value = "=" + cell.getCellFormula();
                            } else {
                                if (cell.getCellType() == CellType.ERROR) errors.add(column);
                                value = formatter.formatCellValue(cell);
                            }
                        }
                        if (!value.isBlank()) populated = true;
                        cells.add(value);
                        totalCharacters += value.length();
                        if (totalCharacters > MAX_CHARACTERS) {
                            throw new InputException("Nội dung file quá dài. Hãy tách thành nhiều file.");
                        }
                    }
                    for (Cell cell : row) {
                        if (cell.getColumnIndex() >= MAX_COLUMNS && cell.getCellType() != CellType.BLANK
                                && !formatter.formatCellValue(cell).isBlank()) {
                            throw new InputException("Bảng câu hỏi có dữ liệu ngoài 64 cột đầu.");
                        }
                    }
                    if (populated) {
                        if (++totalRows > MAX_ROWS + 20) {
                            throw new InputException("File có quá nhiều dòng. Hãy chia thành các file tối đa 2.000 câu.");
                        }
                        rows.add(new RawRow(row.getRowNum() + 1, cells, errors));
                    }
                }
                if (!rows.isEmpty()) sheets.add(new RawSheet(index, sheet.getSheetName(), rows));
            }
        }
        if (sheets.isEmpty()) throw new InputException("File chưa có trang tính chứa dữ liệu.");
        return sheets;
    }

    public Header detect(List<RawSheet> sheets) {
        Header found = null;
        for (RawSheet sheet : sheets) {
            for (RawRow row : sheet.rows().subList(0, Math.min(sheet.rows().size(), 20))) {
                Map<Field, Integer> fields = suggest(row);
                if (!fields.keySet().containsAll(Set.of(Field.QUESTION, Field.A, Field.B, Field.ANSWER))) continue;
                if (found != null) return null;
                found = new Header(sheet, row, fields);
            }
        }
        return found;
    }

    public Map<Field, Integer> suggest(RawRow row) {
        Map<Field, Integer> results = new EnumMap<>(Field.class);
        Set<Field> ambiguous = new HashSet<>();
        for (int column = 0; column < row.cells().size(); column++) {
            if (row.invalidColumns().contains(column)) continue;
            String actual = key(row.cells().get(column));
            for (Field field : Field.values()) {
                if (field.aliases.contains(actual) && results.putIfAbsent(field, column) != null) {
                    ambiguous.add(field);
                }
            }
        }
        ambiguous.forEach(results::remove);
        return results;
    }

    static String key(String value) {
        String normalized = Normalizer.normalize(value.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}+", "").replace('đ', 'd').replaceAll("[^a-z0-9]+", " ").strip();
    }

    public void template(OutputStream output) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("CauHoi");
            Row header = sheet.createRow(0);
            Field[] fields = Field.values();
            CellStyle text = workbook.createCellStyle();
            text.setDataFormat(workbook.createDataFormat().getFormat("@"));
            CellStyle heading = workbook.createCellStyle();
            Font bold = workbook.createFont();
            bold.setBold(true);
            heading.setFont(bold);
            for (int column = 0; column < fields.length; column++) {
                Cell title = header.createCell(column);
                title.setCellValue(fields[column].getLabel());
                title.setCellStyle(heading);
                sheet.setDefaultColumnStyle(column, text);
                int width = fields[column] == Field.QUESTION ? 55 : fields[column] == Field.REFERENCE ? 9 : 23;
                sheet.setColumnWidth(column, width * 256);
            }
            sheet.createFreezePane(0, 1);
            dropdown(sheet, Field.DIFFICULTY.ordinal(), "Dễ", "Trung bình", "Khó");
            dropdown(sheet, Field.TYPE.ordinal(), "Một đáp án đúng", "Nhiều đáp án đúng");
            workbook.write(output);
        }
    }

    private static void dropdown(Sheet sheet, int column, String... values) {
        DataValidationHelper helper = sheet.getDataValidationHelper();
        DataValidation validation = helper.createValidation(helper.createExplicitListConstraint(values),
                new CellRangeAddressList(1, MAX_ROWS, column, column));
        validation.setShowErrorBox(true);
        sheet.addValidationData(validation);
    }
}
