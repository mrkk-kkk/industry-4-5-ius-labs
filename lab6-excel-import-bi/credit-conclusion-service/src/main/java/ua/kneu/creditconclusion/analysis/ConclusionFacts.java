package ua.kneu.creditconclusion.analysis;

import ua.kneu.creditconclusion.entity.FinancialIndicators;
import ua.kneu.creditconclusion.entity.PeriodType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Набір уже розрахованих фактів, з яких формується текст висновку.
 * Генератор тексту (шаблон або LLM) нічого не рахує сам, а лише описує ці факти.
 */
public record ConclusionFacts(
        String borrowerName,
        String legalForm,
        String edrpou,
        String kved,
        LocalDate periodEnd,
        PeriodType periodType,
        BigDecimal revenue,
        BigDecimal netProfit,
        FinancialIndicators indicators,
        int score,
        int riskClass,
        ReportingCheck reporting
) {
    public String fullName() {
        return (legalForm == null || legalForm.isBlank()) ? borrowerName : legalForm + " " + borrowerName;
    }
}
