package ua.kneu.creditconclusion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ua.kneu.creditconclusion.entity.ConclusionStatus;
import ua.kneu.creditconclusion.entity.CreditConclusion;

import java.util.List;

public interface CreditConclusionRepository extends JpaRepository<CreditConclusion, Long> {

    List<CreditConclusion> findAllByOrderByCreatedAtDesc();

    List<CreditConclusion> findByBorrowerIdOrderByCreatedAtDesc(Long borrowerId);

    List<CreditConclusion> findByStatusOrderByCreatedAtDesc(ConclusionStatus status);

    boolean existsByStatementId(Long statementId);

    boolean existsByBorrowerIdAndStatus(Long borrowerId, ConclusionStatus status);

    @Modifying
    @Query("delete from CreditConclusion c where c.borrower.id = :borrowerId")
    void deleteByBorrowerId(@Param("borrowerId") Long borrowerId);

    /** Аналітика: кількість висновків за статусами. */
    @Query("select c.status, count(c) from CreditConclusion c group by c.status")
    List<Object[]> countByStatus();

    /** Аналітика: розподіл позичальників за класом ризику в їхньому останньому висновку. */
    @Query("select c.riskClass, count(c) from CreditConclusion c "
            + "where c.createdAt = (select max(c2.createdAt) from CreditConclusion c2 where c2.borrower = c.borrower) "
            + "group by c.riskClass order by c.riskClass")
    List<Object[]> countLatestByRiskClass();

    /** Аналітика: кількість позичальників з ознакою відсутності звітності в останньому висновку. */
    @Query("select count(c) from CreditConclusion c "
            + "where c.missingAnnualStatement = true "
            + "and c.createdAt = (select max(c2.createdAt) from CreditConclusion c2 where c2.borrower = c.borrower)")
    long countLatestWithMissingStatement();
}
