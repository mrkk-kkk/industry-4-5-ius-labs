package ua.kneu.creditconclusion.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Запит на формування проєкту висновку.
 * statementId необов'язковий: якщо його немає, береться остання звітність позичальника.
 */
public record ConclusionCreateRequest(
        @NotNull Long borrowerId,
        Long statementId,
        @Size(max = 100) String analystName
) {
}
