package com.sistema.notas.controller.catalogues;

import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.catalogues.CourseType.CourseTypeRequestDTO;
import com.sistema.notas.dto.catalogues.CourseType.CourseTypeResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.service.catalogue.CourseTypeService;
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
@RequestMapping("/api/catalogue/course-types")
public class CourseTypeController {

    private final CourseTypeService courseTypeService;

    @PostMapping
    public ResponseEntity<CourseTypeResponseDTO> createCourseType(@Validated @RequestBody CourseTypeRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseTypeService.save(request));
    }

    @GetMapping
    public ResponseEntity<PaginateResponse<CourseTypeResponseDTO>> getCourseTypes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(courseTypeService.getPaginated(page, size, search, fromDate, toDate));
    }

    @GetMapping("all")
    public ResponseEntity<List<CatalogueSimpleResponseDTO>> getAllCourseTypes() {
        return ResponseEntity.ok(courseTypeService.getSelect());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseTypeResponseDTO> getCourseType(@PathVariable Integer id) {
        return ResponseEntity.ok(courseTypeService.findById(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CourseTypeResponseDTO> updateCourseType(
            @PathVariable Integer id,
            @Validated @RequestBody CourseTypeRequestDTO request) {
        return ResponseEntity.ok(courseTypeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCourseType(@PathVariable Integer id) {
        courseTypeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
