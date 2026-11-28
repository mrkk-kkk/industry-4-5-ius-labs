package ua.kneu.creditconclusion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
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

    /** Перевірка дубля під час імпорту. */
    boolean existsByBorrowerIdAndPeriodTypeAndPeriodEnd(Long borrowerId, PeriodType type, LocalDate periodEnd);

    /** Аналітика: кількість звітностей за роками звітної дати. */
    @Query("select extract(year from s.periodEnd), count(s) from FinancialStatement s "
            + "group by extract(year from s.periodEnd) order by extract(year from s.periodEnd)")
    List<Object[]> countByYear();
}
