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
import ua.kneu.creditconclusion.dto.ConclusionCreateRequest;
import ua.kneu.creditconclusion.dto.ConclusionResponse;
import ua.kneu.creditconclusion.dto.ConclusionUpdateRequest;
import ua.kneu.creditconclusion.entity.ConclusionStatus;
import ua.kneu.creditconclusion.service.ConclusionService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/conclusions")
@RequiredArgsConstructor
public class ConclusionController {

    private final ConclusionService conclusionService;

    /** GET /api/conclusions, ?borrowerId=1 або ?status=DRAFT */
    @GetMapping
    public List<ConclusionResponse> getAll(@RequestParam(required = false) Long borrowerId,
                                           @RequestParam(required = false) ConclusionStatus status) {
        return conclusionService.findAll(borrowerId, status);
    }

    @GetMapping("/{id}")
    public ConclusionResponse getById(@PathVariable Long id) {
        return conclusionService.findById(id);
    }

    /** Автоматичне формування проєкту висновку за звітністю позичальника. */
    @PostMapping
    public ResponseEntity<ConclusionResponse> create(@Valid @RequestBody ConclusionCreateRequest request) {
        ConclusionResponse created = conclusionService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    /** Перевірка аналітиком: редагування тексту, зміна статусу. */
    @PutMapping("/{id}")
    public ConclusionResponse update(@PathVariable Long id, @Valid @RequestBody ConclusionUpdateRequest request) {
        return conclusionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        conclusionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
