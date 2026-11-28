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
import ua.kneu.creditconclusion.dto.StatementRequest;
import ua.kneu.creditconclusion.dto.StatementResponse;
import ua.kneu.creditconclusion.service.StatementService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/statements")
@RequiredArgsConstructor
public class StatementController {

    private final StatementService statementService;

    /** GET /api/statements або /api/statements?borrowerId=1 */
    @GetMapping
    public List<StatementResponse> getAll(@RequestParam(required = false) Long borrowerId) {
        return statementService.findAll(borrowerId);
    }

    @GetMapping("/{id}")
    public StatementResponse getById(@PathVariable Long id) {
        return statementService.findById(id);
    }

    /** Надходження нової звітності (збір даних). */
    @PostMapping
    public ResponseEntity<StatementResponse> create(@Valid @RequestBody StatementRequest request) {
        StatementResponse created = statementService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public StatementResponse update(@PathVariable Long id, @Valid @RequestBody StatementRequest request) {
        return statementService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        statementService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
