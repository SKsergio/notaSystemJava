package com.sistema.notas.controller.catalogues;

import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.catalogues.EducationLevel.EducationLevelEditResponseDTO;
import com.sistema.notas.dto.catalogues.EducationLevel.EducationLevelRequestDTO;
import com.sistema.notas.dto.catalogues.EducationLevel.EducationLevelResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.service.catalogue.EducationLevelService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/catalogue/education-levels")
public class EducationLevelController {

    private final EducationLevelService educationLevelService;

    @PostMapping
    public ResponseEntity<EducationLevelResponseDTO> createEducationLevel(@Validated @RequestBody EducationLevelRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(educationLevelService.save(request));
    }

    @GetMapping
    public ResponseEntity<PaginateResponse<EducationLevelResponseDTO>> getEducationLevels(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer periodSchemeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(
                educationLevelService.getPaginated(page, size, search, periodSchemeId, fromDate, toDate));
    }

    //para los selects
    @GetMapping("all")
    public ResponseEntity<List<CatalogueSimpleResponseDTO>> getAllEducationLevels() {
        return ResponseEntity.ok(educationLevelService.getSelect());
    }

    @GetMapping("edit/{id}")
    public ResponseEntity<EducationLevelEditResponseDTO> getEducationLevelEdit(@PathVariable Integer id) {
        return ResponseEntity.ok(educationLevelService.findEditById(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EducationLevelResponseDTO> getEducationLevel(@PathVariable Integer id) {
        return ResponseEntity.ok(educationLevelService.findById(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<EducationLevelResponseDTO> updateEducationLevel(
            @PathVariable Integer id,
            @Validated @RequestBody EducationLevelRequestDTO request) {
        return ResponseEntity.ok(educationLevelService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEducationLevel(@PathVariable Integer id) {
        educationLevelService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
