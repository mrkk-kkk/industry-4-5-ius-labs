package ua.kneu.creditconclusion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.kneu.creditconclusion.entity.FinancialStatement;
import ua.kneu.creditconclusion.entity.PeriodType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FinancialStatementRepository extends JpaRepository<FinancialStatement, Long> {

    List<FinancialStatement> findAllByOrderByPeriodEndDesc();

    List<FinancialStatement> findByBorrowerIdOrderByPeriodEndDesc(Long borrowerId);

    /** Остання звітність позичальника (будь-якого типу). */
    Optional<FinancialStatement> findFirstByBorrowerIdOrderByPeriodEndDescPeriodTypeAsc(Long borrowerId);

    /** Звітність того ж типу рік тому: для розрахунку динаміки виручки. */
    Optional<FinancialStatement> findByBorrowerIdAndPeriodTypeAndPeriodEnd(Long borrowerId, PeriodType type, LocalDate periodEnd);

    /** Чи є річна звітність за потрібний рік або пізніше. */
    boolean existsByBorrowerIdAndPeriodTypeAndPeriodEndGreaterThanEqual(Long borrowerId, PeriodType type, LocalDate periodEnd);
}
