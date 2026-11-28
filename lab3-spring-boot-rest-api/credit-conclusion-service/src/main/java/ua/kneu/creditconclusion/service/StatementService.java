package ua.kneu.creditconclusion.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.kneu.creditconclusion.dto.StatementRequest;
import ua.kneu.creditconclusion.dto.StatementResponse;
import ua.kneu.creditconclusion.entity.Borrower;
import ua.kneu.creditconclusion.entity.FinancialStatement;
import ua.kneu.creditconclusion.entity.PeriodType;
import ua.kneu.creditconclusion.exception.NotFoundException;
import ua.kneu.creditconclusion.repository.CreditConclusionRepository;
import ua.kneu.creditconclusion.repository.FinancialStatementRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatementService {

    private static final Set<Integer> QUARTER_END_MONTHS = Set.of(3, 6, 9);

    private final FinancialStatementRepository statementRepository;
    private final CreditConclusionRepository conclusionRepository;
    private final BorrowerService borrowerService;

    /** Уся звітність або звітність конкретного позичальника (?borrowerId=). */
    public List<StatementResponse> findAll(Long borrowerId) {
        List<FinancialStatement> list;
        if (borrowerId == null) {
            list = statementRepository.findAllByOrderByPeriodEndDesc();
        } else {
            borrowerService.getEntity(borrowerId);
            list = statementRepository.findByBorrowerIdOrderByPeriodEndDesc(borrowerId);
        }
        return list.stream().map(StatementResponse::from).toList();
    }

    public StatementResponse findById(Long id) {
        return StatementResponse.from(getEntity(id));
    }

    @Transactional
    public StatementResponse create(StatementRequest request) {
        FinancialStatement statement = new FinancialStatement();
        apply(statement, request);
        statement.getBorrower().getStatements().add(statement);
        return StatementResponse.from(statementRepository.saveAndFlush(statement));
    }

    @Transactional
    public StatementResponse update(Long id, StatementRequest request) {
        FinancialStatement statement = getEntity(id);
        Borrower oldBorrower = statement.getBorrower();
        apply(statement, request);
        if (oldBorrower != statement.getBorrower()) {
            oldBorrower.getStatements().remove(statement);
            statement.getBorrower().getStatements().add(statement);
        }
        return StatementResponse.from(statementRepository.saveAndFlush(statement));
    }

    @Transactional
    public void delete(Long id) {
        FinancialStatement statement = getEntity(id);
        if (conclusionRepository.existsByStatementId(id)) {
            throw new IllegalStateException("На цю звітність посилаються кредитні висновки, спершу видаліть їх");
        }
        statement.getBorrower().getStatements().remove(statement);
        statementRepository.delete(statement);
    }

    public FinancialStatement getEntity(Long id) {
        return statementRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Звітність", id));
    }

    private void apply(FinancialStatement s, StatementRequest r) {
        validatePeriod(r.periodType(), r.periodEnd());
        s.setBorrower(borrowerService.getEntity(r.borrowerId()));
        s.setPeriodEnd(r.periodEnd());
        s.setPeriodType(r.periodType());
        s.setRevenue(r.revenue());
        s.setEbitda(r.ebitda());
        s.setNetProfit(r.netProfit());
        s.setTotalAssets(r.totalAssets());
        s.setCurrentAssets(r.currentAssets());
        s.setCurrentLiabilities(r.currentLiabilities());
        s.setTotalDebt(r.totalDebt());
        s.setEquity(r.equity());
    }

    /** Річна звітність складається на 31.12, проміжна на кінець I, II або III кварталу. */
    private static void validatePeriod(PeriodType type, LocalDate end) {
        boolean lastDayOfMonth = end.getDayOfMonth() == end.lengthOfMonth();
        if (type == PeriodType.ANNUAL && !(end.getMonthValue() == 12 && end.getDayOfMonth() == 31)) {
            throw new IllegalArgumentException("Річна звітність має звітну дату 31.12");
        }
        if (type == PeriodType.QUARTERLY && !(QUARTER_END_MONTHS.contains(end.getMonthValue()) && lastDayOfMonth)) {
            throw new IllegalArgumentException("Проміжна звітність має звітну дату 31.03, 30.06 або 30.09");
        }
    }
}
