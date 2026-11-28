package ua.kneu.creditconclusion.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import ua.kneu.creditconclusion.entity.PeriodType;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Тіло запиту POST / PUT для фінансової звітності. Суми в гривнях. */
public record StatementRequest(
        @NotNull Long borrowerId,
        @NotNull @PastOrPresent LocalDate periodEnd,
        @NotNull PeriodType periodType,
        @NotNull @PositiveOrZero BigDecimal revenue,
        @NotNull BigDecimal ebitda,
        @NotNull BigDecimal netProfit,
        @NotNull @Positive BigDecimal totalAssets,
        @NotNull @PositiveOrZero BigDecimal currentAssets,
        @NotNull @PositiveOrZero BigDecimal currentLiabilities,
        @NotNull @PositiveOrZero BigDecimal totalDebt,
        @NotNull BigDecimal equity
) {
}
