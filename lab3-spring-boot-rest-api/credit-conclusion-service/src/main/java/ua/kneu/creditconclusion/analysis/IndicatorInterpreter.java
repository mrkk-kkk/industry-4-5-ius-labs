package ua.kneu.creditconclusion.analysis;

import java.math.BigDecimal;

/**
 * Словесна інтерпретація показників за тими самими порогами, що й у RiskScoring.
 * Використовується і шаблоном, і промптом для LLM, щоб оцінки збігалися.
 */
public final class IndicatorInterpreter {

    private IndicatorInterpreter() {
    }

    public static String currentRatio(BigDecimal v) {
        if (v == null) return "не розраховується (відсутні поточні зобов'язання)";
        if (ge(v, "2.0")) return "високий рівень поточної ліквідності";
        if (ge(v, "1.5")) return "достатній рівень поточної ліквідності";
        if (ge(v, "1.0")) return "прийнятний рівень ліквідності з обмеженим запасом";
        return "недостатній рівень поточної ліквідності";
    }

    public static String debtToEbitda(BigDecimal v) {
        if (v == null) return "EBITDA нульова або від'ємна, борг не покривається операційним результатом";
        if (le(v, "2.0")) return "помірне боргове навантаження";
        if (le(v, "3.5")) return "підвищене боргове навантаження";
        if (le(v, "5.0")) return "високе боргове навантаження";
        return "надмірне боргове навантаження";
    }

    public static String equityRatio(BigDecimal v) {
        if (v == null) return "не розраховується";
        if (ge(v, "0.5")) return "висока фінансова незалежність";
        if (ge(v, "0.3")) return "достатня фінансова незалежність";
        if (ge(v, "0.15")) return "низька фінансова незалежність";
        return "критично низька фінансова незалежність";
    }

    public static String roa(BigDecimal v) {
        if (v == null) return "не розраховується";
        if (ge(v, "0.08")) return "висока ефективність використання активів";
        if (ge(v, "0.03")) return "помірна ефективність використання активів";
        if (v.signum() > 0) return "низька ефективність використання активів";
        return "збиткова діяльність";
    }

    public static String revenueGrowth(BigDecimal v) {
        if (v == null) return "динаміку не оцінено (немає звітності за аналогічний період попереднього року)";
        return v.signum() >= 0 ? "зростання виручки" : "скорочення виручки";
    }

    public static String riskClass(int cls) {
        return switch (cls) {
            case 1 -> "мінімальний кредитний ризик";
            case 2 -> "низький кредитний ризик";
            case 3 -> "помірний кредитний ризик";
            case 4 -> "підвищений кредитний ризик";
            default -> "високий кредитний ризик";
        };
    }

    private static boolean ge(BigDecimal v, String t) {
        return v.compareTo(new BigDecimal(t)) >= 0;
    }

    private static boolean le(BigDecimal v, String t) {
        return v.compareTo(new BigDecimal(t)) <= 0;
    }
}
