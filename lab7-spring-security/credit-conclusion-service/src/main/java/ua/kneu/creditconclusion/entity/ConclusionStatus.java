package ua.kneu.creditconclusion.entity;

/** Життєвий цикл проєкту висновку: система формує чернетку, аналітик перевіряє та затверджує. */
public enum ConclusionStatus {
    DRAFT,
    UNDER_REVIEW,
    APPROVED,
    REJECTED
}
