package com.sistema.notas.controller.catalogues;

import com.sistema.notas.dto.catalogues.*;
import com.sistema.notas.dto.catalogues.Period.GeneratePeriodsRequestDTO;
import com.sistema.notas.dto.catalogues.Period.GeneratePeriodsResponseDTO;
import com.sistema.notas.dto.catalogues.Period.PeriodByCycleSubjectResponseDTO;
import com.sistema.notas.dto.catalogues.Period.PeriodRequestDTO;
import com.sistema.notas.dto.catalogues.Period.PeriodResponseDTO;
import com.sistema.notas.dto.catalogues.Period.PeriodResponseEditDto;
import com.sistema.notas.dto.catalogues.Period.PeriodSimpleResponseDto;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.dto.generics.StatusUpdateRequestDTO;
import com.sistema.notas.service.catalogue.PeriodService;

import jakarta.validation.Valid;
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
@RequestMapping("/api/catalogue/periods")
public class PeriodController {

    private final PeriodService periodService;

    @PostMapping
    public ResponseEntity<PeriodResponseDTO> createPerid(@Validated @RequestBody PeriodRequestDTO period){
        return ResponseEntity.status(HttpStatus.CREATED).body(periodService.save(period));
    }

    @GetMapping
    public ResponseEntity<PaginateResponse<PeriodResponseDTO>> getPeriods(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer courseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate){
        return ResponseEntity.ok(
                periodService.obtenerPeriodsPaginados(page, size, search, courseId, fromDate, toDate));
    }

    // courseId opcional: sin el trae los periodos de todos los cursos
    @GetMapping("all")
    public ResponseEntity<List<PeriodSimpleResponseDto>> getAllPeriods(@RequestParam(required = false) Integer courseId) {
        return ResponseEntity.status(HttpStatus.OK).body(periodService.listartoSelects(courseId));
    }

    @PostMapping("generate-by-cycle")
    public ResponseEntity<GeneratePeriodsResponseDTO> generateForCycle(
            @Valid @RequestBody GeneratePeriodsRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(periodService.generateForCycle(request));
    }

    @GetMapping("allByGrade/{academicCycleId}")
    public ResponseEntity<List<PeriodSimpleResponseDto>> getAllPeriodsByGrade(
            @PathVariable Integer academicCycleId
    ) {
        return ResponseEntity.ok(periodService.periodsByGrades(academicCycleId));
    }

    @GetMapping("by-cycle-subject")
    public ResponseEntity<List<PeriodByCycleSubjectResponseDTO>> getPeriodsByCycleAndSubject(
            @RequestParam Integer academicCycleId,
            @RequestParam Integer subjectId) {
        return ResponseEntity.ok(periodService.periodsByCycleAndSubject(academicCycleId, subjectId));
    }

    @GetMapping("edit/{id}")
    public ResponseEntity<PeriodResponseEditDto> getAcademicCycleEdit(@PathVariable Integer id) {
        PeriodResponseEditDto responseDTO = periodService.obtenerPeriodEdit(id);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PeriodResponseDTO> updatePeriods(
            @PathVariable Integer id,
            @Validated @RequestBody PeriodRequestDTO requestDTO){
        return ResponseEntity.status(HttpStatus.OK).body(periodService.update(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePeriods(@PathVariable Integer id) {
        periodService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // cambiar para usar el mapping
    @GetMapping("/{id}")
    public ResponseEntity<PeriodResponseDTO> getPeriods(@PathVariable Integer id) {
        PeriodResponseDTO responseDTO = periodService.obtenerPeriod(id);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }

    @PatchMapping("/status/{id}")
    public ResponseEntity<PeriodResponseDTO> changeStatus(
            @PathVariable Integer id,
            @Valid @RequestBody StatusUpdateRequestDTO statusUpdateDto) {

        return ResponseEntity.ok(periodService.changePeriodStatus(id, statusUpdateDto.newStatus()));
    }
}
