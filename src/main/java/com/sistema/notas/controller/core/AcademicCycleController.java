package com.sistema.notas.controller.core;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sistema.notas.dto.core.academicCycle.AcademicCycleEditResponseDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleFullResponseDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleRequestDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleResponseDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleSimpleResponseDTO;
import com.sistema.notas.dto.core.academicCycle.GenerateStructureRequestDTO;
import com.sistema.notas.dto.core.academicCycle.GenerateStructureResponseDTO;
import com.sistema.notas.dto.generics.DateRangeAvailableDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.dto.generics.StatusUpdateRequestDTO;
import com.sistema.notas.service.core.AcademicCycleService;
import com.sistema.notas.service.core.AcademicStructureService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequiredArgsConstructor
@RequestMapping("api/core/academic-cycles")
public class AcademicCycleController {
    private final AcademicCycleService academicCycleService;
    private final AcademicStructureService academicStructureService;

    @PostMapping()
    public ResponseEntity<AcademicCycleResponseDTO> createAcademicCycles(@Valid @RequestBody AcademicCycleRequestDTO entity) {
        return ResponseEntity.status(HttpStatus.OK).body(academicCycleService.save(entity));
    }

    @GetMapping("all")
    public ResponseEntity<List<AcademicCycleSimpleResponseDTO>> getAllAcademicCycles() {
        return ResponseEntity.status(HttpStatus.OK).body(academicCycleService.listarToSelects());
    }

    @GetMapping
    public ResponseEntity<PaginateResponse<AcademicCycleResponseDTO>> getAcademicCycles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,

            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(
                academicCycleService.obtenerAcademicCyclesPaginados(page, size, search, fromDate, toDate ));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<AcademicCycleResponseDTO> updateAcademicCycle(
            @Validated @RequestBody AcademicCycleRequestDTO academicCycleDto,
            @PathVariable Integer id) {
        return ResponseEntity.status(HttpStatus.OK).body(academicCycleService.update(id, academicCycleDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDegree(@PathVariable Integer id) {
        academicCycleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // cambiar para usar el mapping
    @GetMapping("/{id}")
    public ResponseEntity<AcademicCycleFullResponseDTO> getAcademicCycle(@PathVariable Integer id) {
        AcademicCycleFullResponseDTO responseDTO = academicCycleService.obtenerOneAcademicCycle(id);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }

    //OBTENER rango de fechas
    @GetMapping("/range-dates/{id}")
    public ResponseEntity<DateRangeAvailableDTO> getAvailableRangeDates(@PathVariable Integer id) {
        DateRangeAvailableDTO responseDTO = academicCycleService.getAvailableRangeDates(id);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }

    @GetMapping("edit/{id}")
    public ResponseEntity<AcademicCycleEditResponseDTO> getAcademicCycleEdit(@PathVariable Integer id) {
        AcademicCycleEditResponseDTO responseDTO = academicCycleService.obtenerOneAcademicCycleEdit(id);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }

    @PatchMapping("status/{id}")
    public ResponseEntity<AcademicCycleResponseDTO> updateAcademicCycleStatus(
            @PathVariable Integer id,
            @Valid @RequestBody StatusUpdateRequestDTO statusUpdateDto
            ){
        return ResponseEntity.ok(academicCycleService.changeAcademicCycleStatus(id, statusUpdateDto.newStatus()));
    }

    // Crea los cursos del ciclo y sus periodos a partir del plan de estudios
    @PostMapping("/{id}/generate-structure")
    public ResponseEntity<GenerateStructureResponseDTO> generateStructure(
            @PathVariable Integer id,
            @Valid @RequestBody(required = false) GenerateStructureRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(academicStructureService.generateForCycle(id, request));
    }
}
