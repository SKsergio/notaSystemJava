package com.sistema.notas.service.catalogue;

import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanEditResponseDTO;
import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanRequestDTO;
import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanResponseDTO;
import com.sistema.notas.dto.catalogues.StudyPlan.StudyPlanSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;

import java.time.LocalDate;
import java.util.List;

public interface StudyPlanService {
    StudyPlanResponseDTO save(StudyPlanRequestDTO request);

    StudyPlanResponseDTO update(Integer id, StudyPlanRequestDTO request);

    void delete(Integer id);

    PaginateResponse<StudyPlanResponseDTO> getPaginated(int page, int size, String search, Integer educationLevelId,
                                                       Boolean onlyCurrent, LocalDate fromDate, LocalDate toDate);

    List<StudyPlanSimpleResponseDTO> getSelect(Integer educationLevelId);

    StudyPlanResponseDTO findById(Integer id);

    StudyPlanEditResponseDTO findEditById(Integer id);
}
