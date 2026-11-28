package ua.kneu.creditconclusion.analysis;

import org.springframework.stereotype.Component;
import ua.kneu.creditconclusion.entity.FinancialIndicators;
import ua.kneu.creditconclusion.entity.FinancialStatement;
import ua.kneu.creditconclusion.entity.PeriodType;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Розрахунок фінансових показників зі звітності.
 * Проміжна звітність містить потоки наростаючим підсумком з початку року,
 * тому EBITDA та чистий результат для неї приводяться до річного вигляду (annualization).
 */
@Component
public class IndicatorCalculator {

    private static final int SCALE = 4;

    public FinancialIndicators calculate(FinancialStatement current, FinancialStatement previousYear) {
        BigDecimal annualEbitda = annualize(current.getEbitda(), current);
        BigDecimal annualNetProfit = annualize(current.getNetProfit(), current);

        BigDecimal currentRatio = divide(current.getCurrentAssets(), current.getCurrentLiabilities());
        BigDecimal debtToEbitda = annualEbitda.signum() > 0 ? divide(current.getTotalDebt(), annualEbitda) : null;
        BigDecimal equityRatio = divide(current.getEquity(), current.getTotalAssets());
        BigDecimal roa = divide(annualNetProfit, current.getTotalAssets());
        BigDecimal netMargin = divide(current.getNetProfit(), current.getRevenue());

        BigDecimal revenueGrowth = null;
        if (previousYear != null && previousYear.getRevenue().signum() > 0) {
            revenueGrowth = current.getRevenue()
                    .divide(previousYear.getRevenue(), SCALE, RoundingMode.HALF_UP)
                    .subtract(BigDecimal.ONE);
        }

        return new FinancialIndicators(currentRatio, debtToEbitda, equityRatio, roa, netMargin, revenueGrowth);
    }

    /** Для квартальної звітності множить показник на 12 і ділить на кількість місяців з початку року. */
    private BigDecimal annualize(BigDecimal value, FinancialStatement s) {
        if (s.getPeriodType() == PeriodType.ANNUAL) {
            return value;
        }
        int months = s.getPeriodEnd().getMonthValue();
        return value.multiply(BigDecimal.valueOf(12)).divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal divide(BigDecimal numerator, BigDecimal denominator) {
        if (denominator == null || denominator.signum() <= 0) {
            return null;
        }
        return numerator.divide(denominator, SCALE, RoundingMode.HALF_UP);
    }
}
