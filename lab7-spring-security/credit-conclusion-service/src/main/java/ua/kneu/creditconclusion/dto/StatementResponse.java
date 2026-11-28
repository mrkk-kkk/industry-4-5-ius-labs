package ua.kneu.creditconclusion.dto;

import ua.kneu.creditconclusion.entity.FinancialStatement;
import ua.kneu.creditconclusion.entity.PeriodType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StatementResponse(
        Long id,
        Long borrowerId,
        String borrowerName,
        LocalDate periodEnd,
        PeriodType periodType,
        BigDecimal revenue,
        BigDecimal ebitda,
        BigDecimal netProfit,
        BigDecimal totalAssets,
        BigDecimal currentAssets,
        BigDecimal currentLiabilities,
        BigDecimal totalDebt,
        BigDecimal equity
) {
    public static StatementResponse from(FinancialStatement s) {
        return new StatementResponse(
                s.getId(), s.getBorrower().getId(), s.getBorrower().getName(),
                s.getPeriodEnd(), s.getPeriodType(),
                s.getRevenue(), s.getEbitda(), s.getNetProfit(), s.getTotalAssets(),
                s.getCurrentAssets(), s.getCurrentLiabilities(), s.getTotalDebt(), s.getEquity());
    }
}
