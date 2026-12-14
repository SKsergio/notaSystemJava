package com.sistema.notas.controller.core;

import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectEditResponseDTO;
import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectRequestDTO;
import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectResponseDTO;
import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.service.core.StudyPlanSubjectService;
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
@RequestMapping("/api/core/study-plan-subjects")
public class StudyPlanSubjectController {

    private final StudyPlanSubjectService studyPlanSubjectService;

    @PostMapping
    public ResponseEntity<StudyPlanSubjectResponseDTO> createStudyPlanSubject(@Validated @RequestBody StudyPlanSubjectRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studyPlanSubjectService.save(request));
    }

    @GetMapping
    public ResponseEntity<PaginateResponse<StudyPlanSubjectResponseDTO>> getStudyPlanSubjects(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer studyPlanId,
            @RequestParam(required = false) Integer degreeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(
                studyPlanSubjectService.getPaginated(page, size, search, studyPlanId, degreeId, fromDate, toDate));
    }

    // materias de un plan; degreeId opcional para filtrar por grado
    @GetMapping("all")
    public ResponseEntity<List<StudyPlanSubjectSimpleResponseDTO>> getAllStudyPlanSubjects(
            @RequestParam Integer studyPlanId,
            @RequestParam(required = false) Integer degreeId) {
        return ResponseEntity.ok(studyPlanSubjectService.getSelect(studyPlanId, degreeId));
    }

    @GetMapping("edit/{id}")
    public ResponseEntity<StudyPlanSubjectEditResponseDTO> getStudyPlanSubjectEdit(@PathVariable Integer id) {
        return ResponseEntity.ok(studyPlanSubjectService.findEditById(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudyPlanSubjectResponseDTO> getStudyPlanSubject(@PathVariable Integer id) {
        return ResponseEntity.ok(studyPlanSubjectService.findById(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<StudyPlanSubjectResponseDTO> updateStudyPlanSubject(
            @PathVariable Integer id,
            @Validated @RequestBody StudyPlanSubjectRequestDTO request) {
        return ResponseEntity.ok(studyPlanSubjectService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudyPlanSubject(@PathVariable Integer id) {
        studyPlanSubjectService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
