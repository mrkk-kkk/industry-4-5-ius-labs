package ua.kneu.creditconclusion.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ua.kneu.creditconclusion.dto.ImportResult;
import ua.kneu.creditconclusion.service.ExcelImportService;

import java.io.IOException;

@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
public class ImportController {

    private final ExcelImportService excelImportService;

    /** Пакетне завантаження позичальників і звітності з Excel (.xlsx). */
    @PostMapping(path = "/excel", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportResult importExcel(@RequestParam("file") MultipartFile file,
                                    @RequestParam(name = "generateConclusions", defaultValue = "false") boolean generateConclusions)
            throws IOException {
        return excelImportService.importExcel(file, generateConclusions);
    }

    /** Завантаження шаблону template.xlsx. */
    @GetMapping("/template")
    public ResponseEntity<byte[]> template() throws IOException {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("template.xlsx").build().toString())
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelImportService.buildTemplate());
    }
}
