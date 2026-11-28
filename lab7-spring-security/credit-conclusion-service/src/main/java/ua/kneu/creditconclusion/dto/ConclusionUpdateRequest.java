package ua.kneu.creditconclusion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ua.kneu.creditconclusion.entity.ConclusionStatus;

/** Редагування висновку аналітиком: виправлений текст, статус, коментар. */
public record ConclusionUpdateRequest(
        @NotBlank String text,
        @NotNull ConclusionStatus status,
        @Size(max = 100) String analystName,
        @Size(max = 2000) String analystComment
) {
}
