package ua.kneu.creditconclusion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Проєкт кредитного висновку: розраховані показники, оцінка, текст і статус перевірки аналітиком. */
@Entity
@Table(name = "credit_conclusion")
@Getter
@Setter
@NoArgsConstructor
public class CreditConclusion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "borrower_id", nullable = false)
    private Borrower borrower;

    /** Звітність, на основі якої сформовано висновок. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "statement_id", nullable = false)
    private FinancialStatement statement;

    @Embedded
    private FinancialIndicators indicators;

    @Column(name = "score_total", nullable = false)
    private int scoreTotal;

    /** Клас позичальника від 1 (найкращий) до 5. */
    @Column(name = "risk_class", nullable = false)
    private int riskClass;

    @Column(name = "missing_annual_statement", nullable = false)
    private boolean missingAnnualStatement;

    @Column(name = "overdue_days")
    private Integer overdueDays;

    @Column(name = "conclusion_text", nullable = false, columnDefinition = "text")
    private String text;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConclusionStatus status = ConclusionStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "text_source", nullable = false, length = 10)
    private TextSource source;

    @Column(name = "llm_model", length = 100)
    private String llmModel;

    @Column(name = "prompt_tokens")
    private Integer promptTokens;

    @Column(name = "completion_tokens")
    private Integer completionTokens;

    @Column(name = "analyst_name", length = 100)
    private String analystName;

    @Column(name = "analyst_comment", columnDefinition = "text")
    private String analystComment;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
