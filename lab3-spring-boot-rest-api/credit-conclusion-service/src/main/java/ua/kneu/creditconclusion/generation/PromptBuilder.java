package ua.kneu.creditconclusion.generation;

import ua.kneu.creditconclusion.analysis.ConclusionFacts;
import ua.kneu.creditconclusion.analysis.Fmt;
import ua.kneu.creditconclusion.analysis.IndicatorInterpreter;
import ua.kneu.creditconclusion.analysis.RiskScoring;
import ua.kneu.creditconclusion.entity.FinancialIndicators;
import ua.kneu.creditconclusion.entity.PeriodType;

/**
 * Формує промпт для LLM. Модель отримує лише готові факти та їхню оцінку
 * і має їх описати, не виконуючи власних розрахунків.
 */
public final class PromptBuilder {

    public static final String SYSTEM = """
            Ти кредитний аналітик банку. Напиши проєкт розділу кредитного висновку щодо фінансового стану \
            юридичної особи українською мовою в офіційно-діловому стилі.
            Правила:
            1. Використовуй лише факти з повідомлення користувача. Не вигадуй нових даних.
            2. Не виконуй жодних розрахунків і не наводь чисел, яких немає у фактах. Числа переписуй без змін.
            3. Згадай кожен показник разом з його значенням і наданою оцінкою.
            4. Обсяг: 2-3 абзаци, без заголовків, списків і markdown.
            5. Останнім реченням вкажи, що проєкт висновку сформовано автоматично і він потребує перевірки кредитним аналітиком.
            """;

    private PromptBuilder() {
    }

    public static String user(ConclusionFacts f) {
        FinancialIndicators i = f.indicators();
        StringBuilder sb = new StringBuilder("Факти для висновку:\n");
        line(sb, "Позичальник", f.fullName());
        line(sb, "Код ЄДРПОУ", f.edrpou());
        if (f.kved() != null && !f.kved().isBlank()) {
            line(sb, "КВЕД", f.kved());
        }
        line(sb, "Звітність", (f.periodType() == PeriodType.ANNUAL ? "річна" : "проміжна")
                + " станом на " + Fmt.date(f.periodEnd()));
        line(sb, "Чистий дохід", Fmt.money(f.revenue()));
        line(sb, "Чистий фінансовий результат", Fmt.money(f.netProfit()));
        line(sb, "Динаміка виручки", i.getRevenueGrowth() == null
                ? IndicatorInterpreter.revenueGrowth(null)
                : IndicatorInterpreter.revenueGrowth(i.getRevenueGrowth()) + " на " + Fmt.percent(i.getRevenueGrowth().abs()));
        line(sb, "Коефіцієнт поточної ліквідності", Fmt.ratio(i.getCurrentRatio())
                + ", оцінка: " + IndicatorInterpreter.currentRatio(i.getCurrentRatio()));
        line(sb, "Фінансовий борг до EBITDA", Fmt.ratio(i.getDebtToEbitda())
                + ", оцінка: " + IndicatorInterpreter.debtToEbitda(i.getDebtToEbitda()));
        line(sb, "Коефіцієнт автономії", Fmt.ratio(i.getEquityRatio())
                + ", оцінка: " + IndicatorInterpreter.equityRatio(i.getEquityRatio()));
        line(sb, "Рентабельність активів", Fmt.percent(i.getRoa())
                + ", оцінка: " + IndicatorInterpreter.roa(i.getRoa()));
        line(sb, "Бальна оцінка", f.score() + " з " + RiskScoring.MAX_SCORE);
        line(sb, "Клас позичальника", f.riskClass() + " (" + IndicatorInterpreter.riskClass(f.riskClass()) + ")");
        if (f.reporting().missing()) {
            line(sb, "Ознака «Відсутність фінансової звітності»", "наявна: річну звітність за "
                    + f.reporting().requiredYear() + " рік не подано, прострочення "
                    + f.reporting().overdueDays() + " дн., клас погіршено на один рівень");
        } else {
            line(sb, "Ознака «Відсутність фінансової звітності»", "відсутня");
        }
        return sb.toString();
    }

    private static void line(StringBuilder sb, String label, String value) {
        sb.append("- ").append(label).append(": ").append(value).append('\n');
    }
}
