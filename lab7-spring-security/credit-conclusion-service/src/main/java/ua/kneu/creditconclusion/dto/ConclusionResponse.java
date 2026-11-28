package ua.kneu.creditconclusion.dto;

import ua.kneu.creditconclusion.analysis.RiskScoring;
import ua.kneu.creditconclusion.entity.ConclusionStatus;
import ua.kneu.creditconclusion.entity.CreditConclusion;
import ua.kneu.creditconclusion.entity.FinancialIndicators;
import ua.kneu.creditconclusion.entity.TextSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ConclusionResponse(
        Long id,
        Long borrowerId,
        String borrowerName,
        Long statementId,
        LocalDate statementPeriodEnd,
        Indicators indicators,
        int scoreTotal,
        int maxScore,
        int riskClass,
        boolean missingAnnualStatement,
        Integer overdueDays,
        String text,
        ConclusionStatus status,
        TextSource source,
        String llmModel,
        Integer promptTokens,
        Integer completionTokens,
        String analystName,
        String analystComment,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record Indicators(
            BigDecimal currentRatio,
            BigDecimal debtToEbitda,
            BigDecimal equityRatio,
            BigDecimal roa,
            BigDecimal netMargin,
            BigDecimal revenueGrowth
    ) {
        static Indicators from(FinancialIndicators i) {
            if (i == null) {
                return new Indicators(null, null, null, null, null, null);
            }
            return new Indicators(i.getCurrentRatio(), i.getDebtToEbitda(), i.getEquityRatio(),
                    i.getRoa(), i.getNetMargin(), i.getRevenueGrowth());
        }
    }

    public static ConclusionResponse from(CreditConclusion c) {
        return new ConclusionResponse(
                c.getId(),
                c.getBorrower().getId(),
                c.getBorrower().getName(),
                c.getStatement().getId(),
                c.getStatement().getPeriodEnd(),
                Indicators.from(c.getIndicators()),
                c.getScoreTotal(),
                RiskScoring.MAX_SCORE,
                c.getRiskClass(),
                c.isMissingAnnualStatement(),
                c.getOverdueDays(),
                c.getText(),
                c.getStatus(),
                c.getSource(),
                c.getLlmModel(),
                c.getPromptTokens(),
                c.getCompletionTokens(),
                c.getAnalystName(),
                c.getAnalystComment(),
                c.getCreatedAt(),
                c.getUpdatedAt()
        );
    }
}
