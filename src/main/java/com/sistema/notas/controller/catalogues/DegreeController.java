package com.sistema.notas.controller.catalogues;

import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.catalogues.Degree.DegreeEditResponseDTO;
import com.sistema.notas.dto.catalogues.Degree.DegreeRequestDTO;
import com.sistema.notas.dto.catalogues.Degree.DegreeResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.service.catalogue.DegreeService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("api/catalogue/degrees")
@RequiredArgsConstructor
public class DegreeController {
    private final DegreeService degreeService;

    @PostMapping
    public ResponseEntity<DegreeResponseDTO> createDegree(@Validated @RequestBody DegreeRequestDTO degreeDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(degreeService.save(degreeDto));
    }

    // educationLevelId opcional: sin el trae todos los grados
    @GetMapping("all")
    public ResponseEntity<List<CatalogueSimpleResponseDTO>> getAllDegrees(@RequestParam(required = false) Integer educationLevelId) {
        return ResponseEntity.ok(degreeService.obtenerGradosParaSelect(educationLevelId));
    }

    @GetMapping
    public ResponseEntity<PaginateResponse<DegreeResponseDTO>> getDegrees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer educationLevelId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(
                degreeService.obtenerGradosPaginados(page, size, search, educationLevelId, fromDate, toDate));
    }

    @GetMapping("edit/{id}")
    public ResponseEntity<DegreeEditResponseDTO> getDegreeEdit(@PathVariable Integer id) {
        return ResponseEntity.ok(degreeService.findEditById(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DegreeResponseDTO> updateDegree(
            @Validated @RequestBody DegreeRequestDTO degreeDto,
            @PathVariable Integer id) {
        return ResponseEntity.ok(degreeService.update(id, degreeDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDegree(@PathVariable Integer id) {
        degreeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DegreeResponseDTO> getDegree(@PathVariable Integer id) {
        return ResponseEntity.ok(degreeService.findById(id));
    }
}
