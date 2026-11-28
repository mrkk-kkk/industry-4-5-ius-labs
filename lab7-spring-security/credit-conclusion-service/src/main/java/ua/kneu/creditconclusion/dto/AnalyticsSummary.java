package ua.kneu.creditconclusion.dto;

import java.util.List;

/** Агреговані дані для графіків на сторінці «Аналітика». */
public record AnalyticsSummary(
        long borrowers,
        long statements,
        long conclusions,
        long missingStatements,
        List<Item> riskClasses,
        List<Item> statementsByYear,
        List<Item> conclusionsByStatus
) {
    /** Один стовпчик або сектор графіка: ключ, підпис і кількість. */
    public record Item(String key, String label, long count) {
    }
}
