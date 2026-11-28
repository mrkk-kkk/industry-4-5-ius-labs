package ua.kneu.creditconclusion.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.kneu.creditconclusion.dto.BorrowerRequest;
import ua.kneu.creditconclusion.dto.BorrowerResponse;
import ua.kneu.creditconclusion.entity.Borrower;
import ua.kneu.creditconclusion.entity.ConclusionStatus;
import ua.kneu.creditconclusion.exception.NotFoundException;
import ua.kneu.creditconclusion.repository.BorrowerRepository;
import ua.kneu.creditconclusion.repository.CreditConclusionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BorrowerService {

    private final BorrowerRepository borrowerRepository;
    private final CreditConclusionRepository conclusionRepository;

    /** Усі позичальники або пошук за частиною назви чи ЄДРПОУ (?q=). */
    public List<BorrowerResponse> findAll(String query) {
        List<Borrower> list = (query == null || query.isBlank())
                ? borrowerRepository.findAll(Sort.by("name"))
                : borrowerRepository.findByNameContainingIgnoreCaseOrEdrpouContainingOrderByName(query, query);
        return list.stream().map(BorrowerResponse::from).toList();
    }

    public BorrowerResponse findById(Long id) {
        return BorrowerResponse.from(getEntity(id));
    }

    @Transactional
    public BorrowerResponse create(BorrowerRequest request) {
        Borrower borrower = new Borrower();
        apply(borrower, request);
        return BorrowerResponse.from(borrowerRepository.saveAndFlush(borrower));
    }

    @Transactional
    public BorrowerResponse update(Long id, BorrowerRequest request) {
        Borrower borrower = getEntity(id);
        apply(borrower, request);
        return BorrowerResponse.from(borrowerRepository.saveAndFlush(borrower));
    }

    /** Видаляє позичальника разом зі звітністю та висновками, якщо немає затверджених висновків. */
    @Transactional
    public void delete(Long id) {
        Borrower borrower = getEntity(id);
        if (conclusionRepository.existsByBorrowerIdAndStatus(id, ConclusionStatus.APPROVED)) {
            throw new IllegalStateException("У позичальника є затверджені висновки, видалення заборонено");
        }
        conclusionRepository.deleteByBorrowerId(id);
        borrowerRepository.delete(borrower);
    }

    public Borrower getEntity(Long id) {
        return borrowerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Позичальника", id));
    }

    private void apply(Borrower borrower, BorrowerRequest request) {
        borrower.setEdrpou(request.edrpou());
        borrower.setName(request.name());
        borrower.setLegalForm(request.legalForm());
        borrower.setKved(request.kved());
        if (request.resident() != null) {
            borrower.setResident(request.resident());
        }
    }
}
