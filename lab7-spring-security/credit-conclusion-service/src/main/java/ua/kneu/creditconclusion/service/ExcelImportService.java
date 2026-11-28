package ua.kneu.creditconclusion.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import ua.kneu.creditconclusion.dto.ConclusionCreateRequest;
import ua.kneu.creditconclusion.dto.ImportResult;
import ua.kneu.creditconclusion.entity.Borrower;
import ua.kneu.creditconclusion.entity.FinancialStatement;
import ua.kneu.creditconclusion.entity.PeriodType;
import ua.kneu.creditconclusion.repository.BorrowerRepository;
import ua.kneu.creditconclusion.repository.FinancialStatementRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Пакетне завантаження позичальників і їхньої фінансової звітності з Excel (.xlsx).
 * Формат: перший аркуш, перший рядок є заголовком, далі один рядок на одну звітність.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExcelImportService {

    /** Колонки шаблону в порядку A..O. */
    public static final String[] HEADERS = {
            "ЄДРПОУ", "Назва", "Форма", "КВЕД", "Резидент (так/ні)",
            "Звітна дата", "Тип періоду (Річна/Проміжна)",
            "Чистий дохід", "EBITDA", "Чистий фін. результат", "Валюта балансу",
            "Оборотні активи", "Поточні зобов'язання", "Фінансовий борг", "Власний капітал"
    };

    private static final String ANALYST = "Імпорт Excel";
    private static final DateTimeFormatter UA_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DataFormatter FORMATTER = new DataFormatter(Locale.ROOT);

    private final BorrowerRepository borrowerRepository;
    private final FinancialStatementRepository statementRepository;
    private final ConclusionService conclusionService;
    private final TransactionTemplate transactionTemplate;

    /**
     * Дані з файлу зберігаються в одній транзакції (усе або нічого),
     * а кожен висновок формується в окремій, щоб помилка одного не скасувала імпорт.
     */
    public ImportResult importExcel(MultipartFile file, boolean generateConclusions) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Файл не вибрано або він порожній");
        }
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        if (!name.toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            throw new IllegalArgumentException("Підтримується лише формат Excel .xlsx");
        }

        Map<String, Borrower> borrowers = new LinkedHashMap<>();   // ЄДРПОУ і позичальник (новий або наявний)
        List<Borrower> newBorrowers = new ArrayList<>();
        List<FinancialStatement> statements = new ArrayList<>();
        Set<String> seenKeys = new HashSet<>();                    // дублі звітності всередині файлу
        List<String> errors = new ArrayList<>();
        int rowsRead = 0;

        // Відкриваємо потік даних файлу та читаємо книгу XSSFWorkbook
        try (InputStream in = file.getInputStream(); Workbook workbook = new XSSFWorkbook(in)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) {
                    continue; // пропускаємо заголовок
                }
                if (isEmpty(row)) {
                    continue;
                }
                rowsRead++;
                int excelRow = row.getRowNum() + 1;
                try {
                    String edrpou = edrpou(row.getCell(0));
                    if (!edrpou.matches("\\d{8}|\\d{10}")) {
                        throw new IllegalArgumentException("ЄДРПОУ має містити 8 або 10 цифр");
                    }

                    // позичальник: беремо вже прийнятого з файлу, наявного в БД або готуємо нового
                    Borrower borrower = borrowers.get(edrpou);
                    boolean isNew = false;
                    if (borrower == null) {
                        borrower = borrowerRepository.findByEdrpou(edrpou).orElse(null);
                        if (borrower == null) {
                            borrower = new Borrower();
                            borrower.setEdrpou(edrpou);
                            borrower.setName(required(text(row.getCell(1)), "Назва"));
                            borrower.setLegalForm(text(row.getCell(2)));
                            borrower.setKved(text(row.getCell(3)));
                            borrower.setResident(resident(text(row.getCell(4))));
                            isNew = true;
                        }
                    }

                    // фінансова звітність
                    LocalDate periodEnd = date(row.getCell(5));
                    PeriodType type = periodType(text(row.getCell(6)));
                    StatementService.validatePeriod(type, periodEnd);

                    String key = edrpou + "|" + type + "|" + periodEnd;
                    if (seenKeys.contains(key) || (borrower.getId() != null
                            && statementRepository.existsByBorrowerIdAndPeriodTypeAndPeriodEnd(borrower.getId(), type, periodEnd))) {
                        throw new IllegalArgumentException("звітність на " + periodEnd.format(UA_DATE) + " вже існує");
                    }

                    FinancialStatement s = new FinancialStatement();
                    s.setBorrower(borrower);
                    s.setPeriodEnd(periodEnd);
                    s.setPeriodType(type);
                    s.setRevenue(decimal(row.getCell(7), "Чистий дохід"));
                    s.setEbitda(decimal(row.getCell(8), "EBITDA"));
                    s.setNetProfit(decimal(row.getCell(9), "Чистий фін. результат"));
                    s.setTotalAssets(decimal(row.getCell(10), "Валюта балансу"));
                    s.setCurrentAssets(decimal(row.getCell(11), "Оборотні активи"));
                    s.setCurrentLiabilities(decimal(row.getCell(12), "Поточні зобов'язання"));
                    s.setTotalDebt(decimal(row.getCell(13), "Фінансовий борг"));
                    s.setEquity(decimal(row.getCell(14), "Власний капітал"));
                    if (s.getTotalAssets().signum() <= 0) {
                        throw new IllegalArgumentException("валюта балансу має бути більшою за 0");
                    }
                    statements.add(s);
                    seenKeys.add(key);

                    // позичальник потрапляє до збереження лише разом з коректною звітністю
                    if (!borrowers.containsKey(edrpou)) {
                        borrowers.put(edrpou, borrower);
                        if (isNew) {
                            newBorrowers.add(borrower);
                        }
                    }
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    errors.add("Рядок " + excelRow + ": " + e.getMessage());
                }
            }
        }

        // Масове збереження через Repository в одній транзакції
        transactionTemplate.executeWithoutResult(status -> {
            borrowerRepository.saveAll(newBorrowers);
            statementRepository.saveAll(statements);
        });

        // Автоматичне формування висновків для позичальників з файлу
        int generated = 0;
        if (generateConclusions) {
            Set<Long> withStatements = new HashSet<>();
            statements.forEach(s -> withStatements.add(s.getBorrower().getId()));
            for (Long borrowerId : withStatements) {
                try {
                    conclusionService.create(new ConclusionCreateRequest(borrowerId, null, ANALYST));
                    generated++;
                } catch (RuntimeException e) {
                    errors.add("Висновок для позичальника id=" + borrowerId + " не сформовано: " + e.getMessage());
                }
            }
        }

        log.info("Імпорт {}: рядків {}, нових позичальників {}, звітностей {}, висновків {}, помилок {}",
                name, rowsRead, newBorrowers.size(), statements.size(), generated, errors.size());
        return new ImportResult(name, rowsRead, newBorrowers.size(), statements.size(), generated,
                rowsRead - statements.size(), errors);
    }

    /** Порожній шаблон template.xlsx із заголовком і прикладом рядка. */
    public byte[] buildTemplate() throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Звітність");
            CellStyle head = wb.createCellStyle();
            Font bold = wb.createFont();
            bold.setBold(true);
            head.setFont(bold);
            head.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            head.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            head.setWrapText(true);

            Row h = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell c = h.createCell(i);
                c.setCellValue(HEADERS[i]);
                c.setCellStyle(head);
                sheet.setColumnWidth(i, (i == 1 ? 32 : 16) * 256);
            }
            Object[] example = {"99000010", "«Приклад Груп»", "ТОВ", "46.90", "так", "31.12.2025", "Річна",
                    50000000, 6000000, 2500000, 40000000, 18000000, 9000000, 10000000, 20000000};
            Row r = sheet.createRow(1);
            for (int i = 0; i < example.length; i++) {
                if (example[i] instanceof Number n) {
                    r.createCell(i).setCellValue(n.doubleValue());
                } else {
                    r.createCell(i).setCellValue((String) example[i]);
                }
            }
            sheet.createFreezePane(0, 1);
            wb.write(out);
            return out.toByteArray();
        }
    }

    // ---------- читання клітинок ----------

    private static boolean isEmpty(Row row) {
        for (int i = 0; i < HEADERS.length; i++) {
            if (!text(row.getCell(i)).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** Текстове значення будь-якої клітинки (числа без ".0"). */
    private static String text(Cell cell) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue().trim();
        }
        return FORMATTER.formatCellValue(cell).trim();
    }

    /** ЄДРПОУ: якщо збережено як число, повертаємо провідні нулі. */
    private static String edrpou(Cell cell) {
        if (cell != null && cell.getCellType() == CellType.NUMERIC) {
            long value = (long) cell.getNumericCellValue();
            String s = Long.toString(value);
            return s.length() < 8 ? String.format("%08d", value) : s;
        }
        return text(cell).replace(" ", "");
    }

    private static String required(String value, String column) {
        if (value.isEmpty()) {
            throw new IllegalArgumentException("не заповнено колонку «" + column + "»");
        }
        return value;
    }

    private static boolean resident(String value) {
        String v = value.toLowerCase(Locale.ROOT);
        return !(v.equals("ні") || v.equals("no") || v.equals("false") || v.equals("0"));
    }

    private static PeriodType periodType(String value) {
        String v = value.toLowerCase(Locale.ROOT);
        if (v.isEmpty() || v.startsWith("річ") || v.equals("annual")) {
            return PeriodType.ANNUAL;
        }
        if (v.startsWith("пром") || v.startsWith("квар") || v.equals("quarterly")) {
            return PeriodType.QUARTERLY;
        }
        throw new IllegalArgumentException("невідомий тип періоду «" + value + "»");
    }

    /** Дата: клітинка-дата Excel або текст у форматі дд.мм.рррр чи рррр-мм-дд. */
    private static LocalDate date(Cell cell) {
        if (cell != null && cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate();
        }
        String v = required(text(cell), "Звітна дата");
        return v.contains(".") ? LocalDate.parse(v, UA_DATE) : LocalDate.parse(v);
    }

    /** Сума: числова клітинка або текст з пробілами та комою як роздільником. */
    private static BigDecimal decimal(Cell cell, String column) {
        if (cell != null && cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue()).setScale(2, RoundingMode.HALF_UP);
        }
        String v = required(text(cell), column)
                .replace(" ", "").replace(" ", "").replace(",", ".");
        try {
            return new BigDecimal(v).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("колонка «" + column + "» містить не число: " + v);
        }
    }
}
