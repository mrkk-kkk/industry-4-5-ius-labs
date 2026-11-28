package ua.kneu.creditconclusion.analysis;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ua.kneu.creditconclusion.entity.Borrower;
import ua.kneu.creditconclusion.entity.PeriodType;
import ua.kneu.creditconclusion.repository.FinancialStatementRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Автоматичний контроль наявності річної звітності.
 * Звітність за рік N очікується до 31 липня року N+1. Якщо після цього строку
 * минуло щонайменше grace-days днів, а звітності за рік N (або пізнішої) немає,
 * ставиться ознака «Відсутність фінансової звітності».
 * Для нерезидентів перевірка не виконується.
 */
@Component
public class ReportingDeadlineChecker {

    private final FinancialStatementRepository statementRepository;
    private final int graceDays;

    public ReportingDeadlineChecker(FinancialStatementRepository statementRepository,
                                    @Value("${app.reporting.grace-days:93}") int graceDays) {
        this.statementRepository = statementRepository;
        this.graceDays = graceDays;
    }

    public ReportingCheck check(Borrower borrower, LocalDate asOf) {
        if (!borrower.isResident()) {
            return new ReportingCheck(false, null, null);
        }

        int year = asOf.getYear() - 1;
        if (asOf.isBefore(deadline(year).plusDays(graceDays))) {
            year--;
        }

        boolean present = statementRepository.existsByBorrowerIdAndPeriodTypeAndPeriodEndGreaterThanEqual(
                borrower.getId(), PeriodType.ANNUAL, LocalDate.of(year, 12, 31));
        if (present) {
            return new ReportingCheck(false, null, year);
        }
        int overdue = (int) ChronoUnit.DAYS.between(deadline(year), asOf);
        return new ReportingCheck(true, overdue, year);
    }

    private static LocalDate deadline(int reportingYear) {
        return LocalDate.of(reportingYear + 1, 7, 31);
    }
}
