package ua.kneu.creditconclusion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Розраховані показники, які зберігаються у висновку як знімок на момент формування.
 * Подальші зміни звітності не змінюють уже сформований висновок.
 * Значення null означає, що показник неможливо розрахувати (наприклад, знаменник нульовий).
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FinancialIndicators {

    /** Коефіцієнт поточної ліквідності: оборотні активи до поточних зобов'язань. */
    @Column(name = "current_ratio", precision = 12, scale = 4)
    private BigDecimal currentRatio;

    /** Фінансовий борг до річної EBITDA. */
    @Column(name = "debt_to_ebitda", precision = 12, scale = 4)
    private BigDecimal debtToEbitda;

    /** Коефіцієнт автономії: власний капітал до валюти балансу. */
    @Column(name = "equity_ratio", precision = 12, scale = 4)
    private BigDecimal equityRatio;

    /** Рентабельність активів: річний чистий результат до валюти балансу (частка, не відсоток). */
    @Column(name = "roa", precision = 12, scale = 4)
    private BigDecimal roa;

    /** Чиста рентабельність продажів (частка). */
    @Column(name = "net_margin", precision = 12, scale = 4)
    private BigDecimal netMargin;

    /** Зміна виручки відносно того самого періоду попереднього року (частка). */
    @Column(name = "revenue_growth", precision = 12, scale = 4)
    private BigDecimal revenueGrowth;
}
