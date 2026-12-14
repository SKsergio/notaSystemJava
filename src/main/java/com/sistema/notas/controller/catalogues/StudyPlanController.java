package com.sistema.notas.controller.catalogues;

import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanEditResponseDTO;
import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanRequestDTO;
import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanResponseDTO;
import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.service.catalogue.StudyPlanService;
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
@RequestMapping("/api/catalogue/study-plans")
public class StudyPlanController {

    private final StudyPlanService studyPlanService;

    @PostMapping
    public ResponseEntity<StudyPlanResponseDTO> createStudyPlan(@Validated @RequestBody StudyPlanRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studyPlanService.save(request));
    }

    @GetMapping
    public ResponseEntity<PaginateResponse<StudyPlanResponseDTO>> getStudyPlans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer educationLevelId,
            @RequestParam(required = false) Boolean onlyCurrent,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(
                studyPlanService.getPaginated(page, size, search, educationLevelId, onlyCurrent, fromDate, toDate));
    }

    // educationLevelId opcional: sin el trae todos los planes
    @GetMapping("all")
    public ResponseEntity<List<StudyPlanSimpleResponseDTO>> getAllStudyPlans(@RequestParam(required = false) Integer educationLevelId) {
        return ResponseEntity.ok(studyPlanService.getSelect(educationLevelId));
    }

    @GetMapping("edit/{id}")
    public ResponseEntity<StudyPlanEditResponseDTO> getStudyPlanEdit(@PathVariable Integer id) {
        return ResponseEntity.ok(studyPlanService.findEditById(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudyPlanResponseDTO> getStudyPlan(@PathVariable Integer id) {
        return ResponseEntity.ok(studyPlanService.findById(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<StudyPlanResponseDTO> updateStudyPlan(
            @PathVariable Integer id,
            @Validated @RequestBody StudyPlanRequestDTO request) {
        return ResponseEntity.ok(studyPlanService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudyPlan(@PathVariable Integer id) {
        studyPlanService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
