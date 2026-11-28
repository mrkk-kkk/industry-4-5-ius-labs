package ua.kneu.creditconclusion.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.kneu.creditconclusion.analysis.IndicatorInterpreter;
import ua.kneu.creditconclusion.dto.AnalyticsSummary;
import ua.kneu.creditconclusion.dto.AnalyticsSummary.Item;
import ua.kneu.creditconclusion.entity.ConclusionStatus;
import ua.kneu.creditconclusion.repository.BorrowerRepository;
import ua.kneu.creditconclusion.repository.CreditConclusionRepository;
import ua.kneu.creditconclusion.repository.FinancialStatementRepository;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Агреговані дані для графіків. Усі підрахунки виконує PostgreSQL (group by). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsService {

    private static final Map<ConclusionStatus, String> STATUS_LABELS = new EnumMap<>(Map.of(
            ConclusionStatus.DRAFT, "Чернетка",
            ConclusionStatus.UNDER_REVIEW, "На перевірці",
            ConclusionStatus.APPROVED, "Затверджено",
            ConclusionStatus.REJECTED, "Відхилено"));

    private final BorrowerRepository borrowerRepository;
    private final FinancialStatementRepository statementRepository;
    private final CreditConclusionRepository conclusionRepository;

    public AnalyticsSummary summary() {
        // класи 1..5 завжди присутні, навіть з нульовою кількістю
        long[] byClass = new long[6];
        for (Object[] r : conclusionRepository.countLatestByRiskClass()) {
            int cls = ((Number) r[0]).intValue();
            if (cls >= 1 && cls <= 5) {
                byClass[cls] = ((Number) r[1]).longValue();
            }
        }
        List<Item> riskClasses = new ArrayList<>();
        for (int cls = 1; cls <= 5; cls++) {
            riskClasses.add(new Item(String.valueOf(cls), "Клас " + cls + " (" + IndicatorInterpreter.riskClass(cls) + ")", byClass[cls]));
        }

        List<Item> byYear = statementRepository.countByYear().stream()
                .map(r -> new Item(String.valueOf(r[0]), String.valueOf(r[0]), ((Number) r[1]).longValue()))
                .toList();

        Map<ConclusionStatus, Long> statusCounts = new EnumMap<>(ConclusionStatus.class);
        for (Object[] r : conclusionRepository.countByStatus()) {
            statusCounts.put((ConclusionStatus) r[0], ((Number) r[1]).longValue());
        }
        List<Item> byStatus = new ArrayList<>();
        for (ConclusionStatus s : ConclusionStatus.values()) {
            byStatus.add(new Item(s.name(), STATUS_LABELS.get(s), statusCounts.getOrDefault(s, 0L)));
        }

        return new AnalyticsSummary(
                borrowerRepository.count(),
                statementRepository.count(),
                conclusionRepository.count(),
                conclusionRepository.countLatestWithMissingStatement(),
                riskClasses, byYear, byStatus);
    }
}
