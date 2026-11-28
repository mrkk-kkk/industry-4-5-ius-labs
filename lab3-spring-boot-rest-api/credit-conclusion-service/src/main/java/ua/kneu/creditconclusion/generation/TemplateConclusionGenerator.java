package ua.kneu.creditconclusion.generation;

import org.springframework.stereotype.Component;
import ua.kneu.creditconclusion.analysis.ConclusionFacts;
import ua.kneu.creditconclusion.analysis.Fmt;
import ua.kneu.creditconclusion.analysis.RiskScoring;
import ua.kneu.creditconclusion.entity.FinancialIndicators;
import ua.kneu.creditconclusion.entity.PeriodType;
import ua.kneu.creditconclusion.entity.TextSource;

import static ua.kneu.creditconclusion.analysis.IndicatorInterpreter.currentRatio;
import static ua.kneu.creditconclusion.analysis.IndicatorInterpreter.debtToEbitda;
import static ua.kneu.creditconclusion.analysis.IndicatorInterpreter.equityRatio;
import static ua.kneu.creditconclusion.analysis.IndicatorInterpreter.revenueGrowth;
import static ua.kneu.creditconclusion.analysis.IndicatorInterpreter.riskClass;
import static ua.kneu.creditconclusion.analysis.IndicatorInterpreter.roa;

/** Детермінований генератор: працює без LLM і є резервним варіантом, якщо модель недоступна. */
@Component
public class TemplateConclusionGenerator implements ConclusionTextGenerator {

    @Override
    public GeneratedText generate(ConclusionFacts f) {
        FinancialIndicators i = f.indicators();
        String period = f.periodType() == PeriodType.ANNUAL ? "річною" : "проміжною";

        StringBuilder sb = new StringBuilder();
        sb.append("Позичальник ").append(f.fullName())
                .append(" (код ЄДРПОУ ").append(f.edrpou());
        if (f.kved() != null && !f.kved().isBlank()) {
            sb.append(", КВЕД ").append(f.kved());
        }
        sb.append(") за ").append(period).append(" фінансовою звітністю станом на ")
                .append(Fmt.date(f.periodEnd())).append(" отримав чистий дохід ")
                .append(Fmt.money(f.revenue())).append(" та чистий фінансовий результат ")
                .append(Fmt.money(f.netProfit())).append(".");
        if (i.getRevenueGrowth() != null) {
            sb.append(" Порівняно з аналогічним періодом попереднього року спостерігається ")
                    .append(revenueGrowth(i.getRevenueGrowth())).append(" на ")
                    .append(Fmt.percent(i.getRevenueGrowth().abs())).append(".");
        }
        sb.append("\n\n");

        sb.append("Коефіцієнт поточної ліквідності становить ").append(Fmt.ratio(i.getCurrentRatio()))
                .append(" (").append(currentRatio(i.getCurrentRatio())).append("). ");
        if (i.getDebtToEbitda() != null) {
            sb.append("Співвідношення фінансового боргу до EBITDA становить ")
                    .append(Fmt.ratio(i.getDebtToEbitda()))
                    .append(" (").append(debtToEbitda(i.getDebtToEbitda())).append("). ");
        } else {
            sb.append(capitalize(debtToEbitda(null))).append(". ");
        }
        sb.append("Коефіцієнт автономії становить ").append(Fmt.ratio(i.getEquityRatio()))
                .append(" (").append(equityRatio(i.getEquityRatio())).append("). ");
        sb.append("Рентабельність активів становить ").append(Fmt.percent(i.getRoa()))
                .append(" (").append(roa(i.getRoa())).append(").");
        sb.append("\n\n");

        sb.append("За результатами бальної оцінки позичальник отримав ").append(f.score())
                .append(" з ").append(RiskScoring.MAX_SCORE).append(" балів, йому присвоєно клас ")
                .append(f.riskClass()).append(" (").append(riskClass(f.riskClass())).append(").");
        if (f.reporting().missing()) {
            sb.append(" Встановлено ознаку «Відсутність фінансової звітності»: річну звітність за ")
                    .append(f.reporting().requiredYear()).append(" рік не подано, прострочення становить ")
                    .append(f.reporting().overdueDays()).append(" дн., що враховано при визначенні класу.");
        }
        sb.append("\n\nПроєкт висновку сформовано автоматично та потребує перевірки кредитним аналітиком.");

        return new GeneratedText(sb.toString(), TextSource.TEMPLATE, null, null, null);
    }

    private static String capitalize(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
