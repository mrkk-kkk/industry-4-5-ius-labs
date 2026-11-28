package ua.kneu.creditconclusion.dto;

import java.util.List;

/**
 * Підсумок імпорту Excel-файлу.
 *
 * @param fileName             назва завантаженого файлу
 * @param rowsRead             кількість рядків даних (без заголовка)
 * @param borrowersCreated     нові позичальники
 * @param statementsCreated    збережена фінансова звітність
 * @param conclusionsGenerated автоматично сформовані висновки
 * @param skipped              пропущені рядки
 * @param errors               причини пропуску рядків
 */
public record ImportResult(
        String fileName,
        int rowsRead,
        int borrowersCreated,
        int statementsCreated,
        int conclusionsGenerated,
        int skipped,
        List<String> errors
) {
}
