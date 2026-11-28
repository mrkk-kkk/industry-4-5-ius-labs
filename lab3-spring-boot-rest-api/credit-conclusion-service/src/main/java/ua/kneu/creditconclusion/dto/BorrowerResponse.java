package ua.kneu.creditconclusion.dto;

import ua.kneu.creditconclusion.entity.Borrower;

import java.time.LocalDateTime;

public record BorrowerResponse(
        Long id,
        String edrpou,
        String name,
        String legalForm,
        String kved,
        boolean resident,
        int statementCount,
        LocalDateTime createdAt
) {
    public static BorrowerResponse from(Borrower b) {
        return new BorrowerResponse(
                b.getId(), b.getEdrpou(), b.getName(), b.getLegalForm(), b.getKved(),
                b.isResident(), b.getStatements().size(), b.getCreatedAt());
    }
}
