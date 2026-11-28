package ua.kneu.creditconclusion.analysis;

import org.springframework.stereotype.Component;
import ua.kneu.creditconclusion.entity.FinancialIndicators;

import java.math.BigDecimal;

/**
 * Спрощена навчальна бальна модель (не є методикою НБУ чи банку).
 * Чотири показники дають від 0 до 3 балів кожен, разом від 0 до 12.
 * Клас: 10 і більше балів дає клас 1, від 8 клас 2, від 6 клас 3, від 3 клас 4, менше 3 клас 5.
 * Відсутність обов'язкової річної звітності погіршує клас на один рівень.
 */
@Component
public class RiskScoring {

    public static final int MAX_SCORE = 12;

    public int score(FinancialIndicators i) {
        return currentRatioPoints(i.getCurrentRatio())
                + debtToEbitdaPoints(i.getDebtToEbitda())
                + equityRatioPoints(i.getEquityRatio())
                + roaPoints(i.getRoa());
    }

    public int riskClass(int score, boolean missingAnnualStatement) {
        int cls;
        if (score >= 10) cls = 1;
        else if (score >= 8) cls = 2;
        else if (score >= 6) cls = 3;
        else if (score >= 3) cls = 4;
        else cls = 5;
        return missingAnnualStatement ? Math.min(cls + 1, 5) : cls;
    }

    int currentRatioPoints(BigDecimal v) {
        if (v == null) return 0;
        if (ge(v, "2.0")) return 3;
        if (ge(v, "1.5")) return 2;
        if (ge(v, "1.0")) return 1;
        return 0;
    }

    /** null означає, що EBITDA нульова або від'ємна: борг не покривається, 0 балів. */
    int debtToEbitdaPoints(BigDecimal v) {
        if (v == null) return 0;
        if (le(v, "2.0")) return 3;
        if (le(v, "3.5")) return 2;
        if (le(v, "5.0")) return 1;
        return 0;
    }

    int equityRatioPoints(BigDecimal v) {
        if (v == null) return 0;
        if (ge(v, "0.5")) return 3;
        if (ge(v, "0.3")) return 2;
        if (ge(v, "0.15")) return 1;
        return 0;
    }

    int roaPoints(BigDecimal v) {
        if (v == null) return 0;
        if (ge(v, "0.08")) return 3;
        if (ge(v, "0.03")) return 2;
        if (v.signum() > 0) return 1;
        return 0;
    }

    private static boolean ge(BigDecimal v, String threshold) {
        return v.compareTo(new BigDecimal(threshold)) >= 0;
    }

    private static boolean le(BigDecimal v, String threshold) {
        return v.compareTo(new BigDecimal(threshold)) <= 0;
    }
}
