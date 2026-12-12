package com.sistema.notas.controller.catalogues;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.sistema.notas.dto.catalogues.CatalogueRequestDto;
import com.sistema.notas.dto.catalogues.CatalogueResponseDTO;
import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.service.catalogue.PeriodSchemeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/catalogue/period-schemes")
@RequiredArgsConstructor
public class PeriodSchemeController {
    private final PeriodSchemeService periodSchemeService;

    @PostMapping
    public ResponseEntity<CatalogueResponseDTO> createPeriodScheme(@Validated @RequestBody CatalogueRequestDto periodSchemeDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(periodSchemeService.save(periodSchemeDto));
    }

    @GetMapping("all")
    public ResponseEntity<List<CatalogueSimpleResponseDTO>> getAllPeriodSchemes() {
        return ResponseEntity.ok(periodSchemeService.getPeriodSchemeSelect());
    }

    @GetMapping
    public ResponseEntity<PaginateResponse<CatalogueResponseDTO>> getPeriodSchemes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(
                periodSchemeService.getPaginatedPeriodSchemes(page, size, search, fromDate, toDate));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CatalogueResponseDTO> updatePeriodScheme(
            @Validated @RequestBody CatalogueRequestDto periodSchemeDto,
            @PathVariable Integer id) {
        return ResponseEntity.ok(periodSchemeService.update(id, periodSchemeDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePeriodScheme(@PathVariable Integer id) {
        periodSchemeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CatalogueResponseDTO> getPeriodScheme(@PathVariable Integer id) {
        return ResponseEntity.ok(periodSchemeService.findById(id));
    }
}
