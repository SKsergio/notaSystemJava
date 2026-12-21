package com.sistema.notas.service.core;

import java.time.LocalDate;
import java.util.List;

import com.sistema.notas.dto.core.academicCycle.AcademicCycleEditResponseDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleFullResponseDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleRequestDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleResponseDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleSimpleResponseDTO;
import com.sistema.notas.dto.generics.DateRangeAvailableDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.enums.StatusEnum;

public interface AcademicCycleService {
    
    //funcion para devolver historial de notas por grado
    //funcion calcular promedio global del aula

    AcademicCycleResponseDTO save(AcademicCycleRequestDTO academicCycle);
    AcademicCycleResponseDTO update(Integer id, AcademicCycleRequestDTO academicCycle);
    void delete(Integer id);
    PaginateResponse<AcademicCycleResponseDTO> obtenerAcademicCyclesPaginados(int page, int size, String search ,LocalDate fromDate, LocalDate  toDate);
    List<AcademicCycleSimpleResponseDTO> listarToSelects();
    AcademicCycleFullResponseDTO obtenerOneAcademicCycle(Integer id);
    AcademicCycleEditResponseDTO obtenerOneAcademicCycleEdit(Integer id);
    AcademicCycleResponseDTO changeAcademicCycleStatus(Integer id, StatusEnum newStatus);
    DateRangeAvailableDTO getAvailableRangeDates(Integer id);
}
