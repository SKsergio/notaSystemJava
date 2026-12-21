package com.sistema.notas.controller.core;

import java.time.LocalDate;
import java.util.List;

import com.sistema.notas.dto.core.course.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sistema.notas.dto.generics.DateRangeAvailableDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.dto.generics.StatusUpdateRequestDTO;
import com.sistema.notas.service.core.CourseService;
import org.springframework.web.bind.annotation.RequestBody;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/core/courses")
public class CourseController {
    private final CourseService courseService;

    @PostMapping()
    public ResponseEntity<CourseResponseDTO> createCourse(@Valid @RequestBody CourseRequestDTO courseDto) {
        return ResponseEntity.status(HttpStatus.OK).body(courseService.save(courseDto));
    }

    @GetMapping("all")
    public ResponseEntity<List<CourseSimpleResponseDTO>> getAllCourses() {
        return ResponseEntity.status(HttpStatus.OK).body(courseService.listarToSelects());
    }

    @GetMapping
    public ResponseEntity<PaginateResponse<CourseResponseDTO>> getCourses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,

            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(
                courseService.obtenerCoursePaginados(page, size, search, fromDate, toDate ));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CourseResponseDTO> UpdateCourses(
            @Validated @RequestBody CourseRequestDTO courseDto,
            @PathVariable Integer id) {
        return ResponseEntity.status(HttpStatus.OK).body(courseService.update(id, courseDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDegree(@PathVariable Integer id) {
        courseService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseFullResponseDTO> getOneCourse(@PathVariable Integer id) {
        CourseFullResponseDTO responseDTO = courseService.obtenerOneCourse(id);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }

    @GetMapping("/edit/{id}")
    public ResponseEntity<CourseEditResponseDTO> getOneEditCourse(@PathVariable Integer id) {
        CourseEditResponseDTO responseDTO = courseService.obtenerOneCourseEdit(id);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }

    @GetMapping("/range-dates/{id}")
    public ResponseEntity<DateRangeAvailableDTO> getAvailableRangeDates(@PathVariable Integer id) {
        return ResponseEntity.ok(courseService.getAvailableRangeDates(id));
    }

    @PatchMapping("status/{id}")
    public ResponseEntity<CourseResponseDTO> changeStatus(
            @PathVariable Integer id,
             @Valid @RequestBody StatusUpdateRequestDTO statusUpdateDto) {

        return ResponseEntity.ok(courseService.changeCourseStatus(id, statusUpdateDto.newStatus()));
    }

    @GetMapping("/{courseId}/periods/{periodId}/percentage")
    public ResponseEntity<AvailablePercentageResponseDTO> getPercentage(
            @PathVariable Integer courseId,
            @PathVariable Integer periodId) {
        AvailablePercentageResponseDTO responseDTO = courseService.obtenerAvailablePercentage(courseId, periodId);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);
    }
}
