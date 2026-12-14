package com.sistema.notas.service.catalogue;

import com.sistema.notas.dto.catalogues.Period.GeneratePeriodsRequestDTO;
import com.sistema.notas.dto.catalogues.Period.GeneratePeriodsResponseDTO;
import com.sistema.notas.dto.catalogues.Period.PeriodByCycleSubjectResponseDTO;
import com.sistema.notas.dto.catalogues.Period.PeriodRequestDTO;
import com.sistema.notas.dto.catalogues.Period.PeriodResponseDTO;
import com.sistema.notas.dto.catalogues.Period.PeriodResponseEditDto;
import com.sistema.notas.dto.catalogues.Period.PeriodSimpleResponseDto;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.enums.StatusEnum;

import java.time.LocalDate;
import java.util.List;

public interface PeriodService {
    PeriodResponseDTO save(PeriodRequestDTO period);

    PeriodResponseDTO update(Integer id, PeriodRequestDTO period);

    void delete(Integer id);

    PaginateResponse<PeriodResponseDTO> obtenerPeriodsPaginados(int page, int size, String search, Integer courseId,
                                                               LocalDate fromDate, LocalDate toDate);

    List<PeriodSimpleResponseDto> listartoSelects(Integer courseId);

    GeneratePeriodsResponseDTO generateForCycle(GeneratePeriodsRequestDTO request);
    List<PeriodSimpleResponseDto> periodsByGrades(Integer academicCycleId);
    List<PeriodByCycleSubjectResponseDTO> periodsByCycleAndSubject(Integer academicCycleId, Integer subjectId);

    PeriodResponseDTO obtenerPeriod(Integer id);
    PeriodResponseEditDto obtenerPeriodEdit(Integer id);

    PeriodResponseDTO changePeriodStatus(Integer id, StatusEnum newState);
}
