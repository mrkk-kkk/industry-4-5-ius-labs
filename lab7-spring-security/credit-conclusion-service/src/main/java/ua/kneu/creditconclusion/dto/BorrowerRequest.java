package ua.kneu.creditconclusion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Тіло запиту POST / PUT для позичальника. */
public record BorrowerRequest(
        @NotBlank @Pattern(regexp = "\\d{8}|\\d{10}", message = "має містити 8 або 10 цифр") String edrpou,
        @NotBlank @Size(max = 200) String name,
        @Size(max = 20) String legalForm,
        @Size(max = 10) String kved,
        Boolean resident
) {
}
