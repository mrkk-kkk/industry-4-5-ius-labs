package ua.kneu.creditconclusion.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ua.kneu.creditconclusion.dto.BorrowerRequest;
import ua.kneu.creditconclusion.dto.BorrowerResponse;
import ua.kneu.creditconclusion.dto.ConclusionResponse;
import ua.kneu.creditconclusion.dto.StatementResponse;
import ua.kneu.creditconclusion.service.BorrowerService;
import ua.kneu.creditconclusion.service.ConclusionService;
import ua.kneu.creditconclusion.service.StatementService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/borrowers")
@RequiredArgsConstructor
public class BorrowerController {

    private final BorrowerService borrowerService;
    private final StatementService statementService;
    private final ConclusionService conclusionService;

    /** GET /api/borrowers або /api/borrowers?q=агро */
    @GetMapping
    public List<BorrowerResponse> getAll(@RequestParam(required = false) String q) {
        return borrowerService.findAll(q);
    }

    @GetMapping("/{id}")
    public BorrowerResponse getById(@PathVariable Long id) {
        return borrowerService.findById(id);
    }

    @GetMapping("/{id}/statements")
    public List<StatementResponse> getStatements(@PathVariable Long id) {
        return statementService.findAll(id);
    }

    @GetMapping("/{id}/conclusions")
    public List<ConclusionResponse> getConclusions(@PathVariable Long id) {
        return conclusionService.findAll(id, null);
    }

    @PostMapping
    public ResponseEntity<BorrowerResponse> create(@Valid @RequestBody BorrowerRequest request) {
        BorrowerResponse created = borrowerService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public BorrowerResponse update(@PathVariable Long id, @Valid @RequestBody BorrowerRequest request) {
        return borrowerService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        borrowerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
