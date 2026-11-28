package ua.kneu.creditconclusion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Фінансова звітність позичальника за період (ключові рядки форм № 1 і № 2, грн).
 * У коментарях вказано рядки НП(С)БО 1, з яких береться значення.
 */
@Entity
@Table(name = "financial_statement",
        uniqueConstraints = @UniqueConstraint(name = "uk_statement_period",
                columnNames = {"borrower_id", "period_type", "period_end"}))
@Getter
@Setter
@NoArgsConstructor
public class FinancialStatement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "borrower_id", nullable = false)
    private Borrower borrower;

    /** Звітна дата: 31.12 для річної, останній день кварталу для проміжної. */
    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Enumerated(EnumType.STRING)
    @Column(name = "period_type", nullable = false, length = 10)
    private PeriodType periodType;

    /** Ф2 р.2000: чистий дохід від реалізації. */
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal revenue;

    /** Ф2 р.2190 (операційний прибуток) плюс р.2515 (амортизація). */
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal ebitda;

    /** Ф2 р.2350 або мінус р.2355: чистий фінансовий результат. */
    @Column(name = "net_profit", nullable = false, precision = 18, scale = 2)
    private BigDecimal netProfit;

    /** Ф1 р.1300: валюта балансу. */
    @Column(name = "total_assets", nullable = false, precision = 18, scale = 2)
    private BigDecimal totalAssets;

    /** Ф1 р.1195: оборотні активи. */
    @Column(name = "current_assets", nullable = false, precision = 18, scale = 2)
    private BigDecimal currentAssets;

    /** Ф1 р.1695: поточні зобов'язання. */
    @Column(name = "current_liabilities", nullable = false, precision = 18, scale = 2)
    private BigDecimal currentLiabilities;

    /** Фінансовий борг: Ф1 р.1510 + р.1515 + р.1600 (кредити та позики). */
    @Column(name = "total_debt", nullable = false, precision = 18, scale = 2)
    private BigDecimal totalDebt;

    /** Ф1 р.1495: власний капітал. */
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal equity;
}
