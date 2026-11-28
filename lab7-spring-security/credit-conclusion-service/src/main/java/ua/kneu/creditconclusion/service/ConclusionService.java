package ua.kneu.creditconclusion.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.kneu.creditconclusion.analysis.ConclusionFacts;
import ua.kneu.creditconclusion.analysis.IndicatorCalculator;
import ua.kneu.creditconclusion.analysis.ReportingCheck;
import ua.kneu.creditconclusion.analysis.ReportingDeadlineChecker;
import ua.kneu.creditconclusion.analysis.RiskScoring;
import ua.kneu.creditconclusion.dto.ConclusionCreateRequest;
import ua.kneu.creditconclusion.dto.ConclusionResponse;
import ua.kneu.creditconclusion.dto.ConclusionUpdateRequest;
import ua.kneu.creditconclusion.entity.Borrower;
import ua.kneu.creditconclusion.entity.ConclusionStatus;
import ua.kneu.creditconclusion.entity.CreditConclusion;
import ua.kneu.creditconclusion.entity.FinancialIndicators;
import ua.kneu.creditconclusion.entity.FinancialStatement;
import ua.kneu.creditconclusion.exception.NotFoundException;
import ua.kneu.creditconclusion.generation.GeneratedText;
import ua.kneu.creditconclusion.generation.LlmConclusionGenerator;
import ua.kneu.creditconclusion.generation.TemplateConclusionGenerator;
import ua.kneu.creditconclusion.repository.CreditConclusionRepository;
import ua.kneu.creditconclusion.repository.FinancialStatementRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Формування проєктів кредитних висновків.
 * Послідовність: вибір звітності, розрахунок показників, бальна оцінка, контроль подання звітності,
 * генерація тексту (LLM або шаблон) і збереження чернетки для перевірки аналітиком.
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class ConclusionService {

    private final CreditConclusionRepository conclusionRepository;
    private final FinancialStatementRepository statementRepository;
    private final BorrowerService borrowerService;
    private final StatementService statementService;
    private final IndicatorCalculator calculator;
    private final RiskScoring scoring;
    private final ReportingDeadlineChecker reportingChecker;
    private final TemplateConclusionGenerator templateGenerator;
    private final LlmConclusionGenerator llmGenerator; // null, якщо app.llm.enabled=false

    public ConclusionService(CreditConclusionRepository conclusionRepository,
                             FinancialStatementRepository statementRepository,
                             BorrowerService borrowerService,
                             StatementService statementService,
                             IndicatorCalculator calculator,
                             RiskScoring scoring,
                             ReportingDeadlineChecker reportingChecker,
                             TemplateConclusionGenerator templateGenerator,
                             ObjectProvider<LlmConclusionGenerator> llmGenerator) {
        this.conclusionRepository = conclusionRepository;
        this.statementRepository = statementRepository;
        this.borrowerService = borrowerService;
        this.statementService = statementService;
        this.calculator = calculator;
        this.scoring = scoring;
        this.reportingChecker = reportingChecker;
        this.templateGenerator = templateGenerator;
        this.llmGenerator = llmGenerator.getIfAvailable();
    }

    /** Усі висновки, або висновки позичальника (?borrowerId=), або за статусом (?status=). */
    public List<ConclusionResponse> findAll(Long borrowerId, ConclusionStatus status) {
        List<CreditConclusion> list;
        if (borrowerId != null) {
            borrowerService.getEntity(borrowerId);
            list = conclusionRepository.findByBorrowerIdOrderByCreatedAtDesc(borrowerId);
        } else if (status != null) {
            list = conclusionRepository.findByStatusOrderByCreatedAtDesc(status);
        } else {
            list = conclusionRepository.findAllByOrderByCreatedAtDesc();
        }
        return list.stream().map(ConclusionResponse::from).toList();
    }

    public ConclusionResponse findById(Long id) {
        return ConclusionResponse.from(getEntity(id));
    }

    @Transactional
    public ConclusionResponse create(ConclusionCreateRequest request) {
        Borrower borrower = borrowerService.getEntity(request.borrowerId());
        FinancialStatement statement = selectStatement(borrower, request.statementId());
        FinancialStatement previousYear = statementRepository.findByBorrowerIdAndPeriodTypeAndPeriodEnd(
                borrower.getId(), statement.getPeriodType(), statement.getPeriodEnd().minusYears(1)).orElse(null);

        FinancialIndicators indicators = calculator.calculate(statement, previousYear);
        ReportingCheck reporting = reportingChecker.check(borrower, LocalDate.now());
        int score = scoring.score(indicators);
        int riskClass = scoring.riskClass(score, reporting.missing());

        ConclusionFacts facts = new ConclusionFacts(
                borrower.getName(), borrower.getLegalForm(), borrower.getEdrpou(), borrower.getKved(),
                statement.getPeriodEnd(), statement.getPeriodType(),
                statement.getRevenue(), statement.getNetProfit(),
                indicators, score, riskClass, reporting);
        GeneratedText generated = generateText(facts);

        CreditConclusion c = new CreditConclusion();
        c.setBorrower(borrower);
        c.setStatement(statement);
        c.setIndicators(indicators);
        c.setScoreTotal(score);
        c.setRiskClass(riskClass);
        c.setMissingAnnualStatement(reporting.missing());
        c.setOverdueDays(reporting.overdueDays());
        c.setText(generated.text());
        c.setSource(generated.source());
        c.setLlmModel(generated.model());
        c.setPromptTokens(generated.promptTokens());
        c.setCompletionTokens(generated.completionTokens());
        c.setAnalystName(request.analystName());
        c.setStatus(ConclusionStatus.DRAFT);
        return ConclusionResponse.from(conclusionRepository.save(c));
    }

    /** Аналітик редагує текст і змінює статус. Затверджений висновок змінювати не можна. */
    @Transactional
    public ConclusionResponse update(Long id, ConclusionUpdateRequest request) {
        CreditConclusion c = getEntity(id);
        if (c.getStatus() == ConclusionStatus.APPROVED) {
            throw new IllegalStateException("Затверджений висновок не редагується");
        }
        c.setText(request.text());
        c.setStatus(request.status());
        if (request.analystName() != null) {
            c.setAnalystName(request.analystName());
        }
        c.setAnalystComment(request.analystComment());
        return ConclusionResponse.from(conclusionRepository.saveAndFlush(c));
    }

    @Transactional
    public void delete(Long id) {
        CreditConclusion c = getEntity(id);
        if (c.getStatus() == ConclusionStatus.APPROVED) {
            throw new IllegalStateException("Затверджений висновок не видаляється");
        }
        conclusionRepository.delete(c);
    }

    private CreditConclusion getEntity(Long id) {
        return conclusionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Висновок", id));
    }

    private FinancialStatement selectStatement(Borrower borrower, Long statementId) {
        if (statementId == null) {
            return statementRepository.findFirstByBorrowerIdOrderByPeriodEndDescPeriodTypeAsc(borrower.getId())
                    .orElseThrow(() -> new IllegalStateException(
                            "У позичальника немає фінансової звітності, висновок сформувати неможливо"));
        }
        FinancialStatement statement = statementService.getEntity(statementId);
        if (!statement.getBorrower().getId().equals(borrower.getId())) {
            throw new IllegalArgumentException("Звітність id=" + statementId + " належить іншому позичальнику");
        }
        return statement;
    }

    /** Спершу LLM; якщо її вимкнено або сталася помилка, текст формує шаблон. */
    private GeneratedText generateText(ConclusionFacts facts) {
        if (llmGenerator != null) {
            try {
                return llmGenerator.generate(facts);
            } catch (Exception e) {
                log.warn("LLM недоступна, використано шаблон: {}", e.getMessage());
            }
        }
        return templateGenerator.generate(facts);
    }
}
