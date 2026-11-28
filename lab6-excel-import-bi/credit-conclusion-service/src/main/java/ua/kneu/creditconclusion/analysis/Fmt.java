package ua.kneu.creditconclusion.analysis;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Форматування чисел і дат в українському записі (кома як десятковий роздільник). */
public final class Fmt {

    private static final DecimalFormatSymbols UK;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    static {
        UK = DecimalFormatSymbols.getInstance(Locale.forLanguageTag("uk-UA"));
        UK.setGroupingSeparator(' ');
        UK.setDecimalSeparator(',');
    }

    private Fmt() {
    }

    public static String money(BigDecimal v) {
        return new DecimalFormat("#,##0.00", UK).format(v) + " грн";
    }

    public static String ratio(BigDecimal v) {
        return v == null ? "н/д" : new DecimalFormat("0.00", UK).format(v.setScale(2, RoundingMode.HALF_UP));
    }

    /** Частку перетворює на відсотки: 0,0965 стає «9,65 %». */
    public static String percent(BigDecimal v) {
        if (v == null) return "н/д";
        return new DecimalFormat("0.00", UK).format(v.movePointRight(2).setScale(2, RoundingMode.HALF_UP)) + " %";
    }

    public static String date(LocalDate d) {
        return d.format(DATE);
    }
}
