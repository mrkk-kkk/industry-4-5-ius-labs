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
}
