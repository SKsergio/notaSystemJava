package com.sistema.notas.controller.catalogues;

import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemEditResponseDTO;
import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemRequestDTO;
import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemResponseDTO;
import com.sistema.notas.dto.catalogues.periodSchema.PeriodSchemeItemSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.service.catalogue.PeriodSchemeItemService;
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
@RequestMapping("/api/catalogue/period-scheme-items")
public class PeriodSchemeItemController {

    private final PeriodSchemeItemService periodSchemeItemService;

    @PostMapping
    public ResponseEntity<PeriodSchemeItemResponseDTO> createItem(@Validated @RequestBody PeriodSchemeItemRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(periodSchemeItemService.save(request));
    }

    @GetMapping
    public ResponseEntity<PaginateResponse<PeriodSchemeItemResponseDTO>> getItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer periodSchemeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(
                periodSchemeItemService.getPaginated(page, size, search, periodSchemeId, fromDate, toDate));
    }

    // periodSchemeId opcional: sin el trae los items de todos los esquemas, ordenados
    @GetMapping("all")
    public ResponseEntity<List<PeriodSchemeItemSimpleResponseDTO>> getAllItems(@RequestParam(required = false) Integer periodSchemeId) {
        return ResponseEntity.ok(periodSchemeItemService.getSelect(periodSchemeId));
    }

    @GetMapping("edit/{id}")
    public ResponseEntity<PeriodSchemeItemEditResponseDTO> getItemEdit(@PathVariable Integer id) {
        return ResponseEntity.ok(periodSchemeItemService.findEditById(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PeriodSchemeItemResponseDTO> getItem(@PathVariable Integer id) {
        return ResponseEntity.ok(periodSchemeItemService.findById(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PeriodSchemeItemResponseDTO> updateItem(
            @PathVariable Integer id,
            @Validated @RequestBody PeriodSchemeItemRequestDTO request) {
        return ResponseEntity.ok(periodSchemeItemService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteItem(@PathVariable Integer id) {
        periodSchemeItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
