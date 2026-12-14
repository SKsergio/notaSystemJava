package com.sistema.notas.service.core;

import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectEditResponseDTO;
import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectRequestDTO;
import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectResponseDTO;
import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;

import java.time.LocalDate;
import java.util.List;

public interface StudyPlanSubjectService {
    StudyPlanSubjectResponseDTO save(StudyPlanSubjectRequestDTO request);

    StudyPlanSubjectResponseDTO update(Integer id, StudyPlanSubjectRequestDTO request);

    void delete(Integer id);

    PaginateResponse<StudyPlanSubjectResponseDTO> getPaginated(int page, int size, String search, Integer studyPlanId,
                                                              Integer degreeId, LocalDate fromDate, LocalDate toDate);

    List<StudyPlanSubjectSimpleResponseDTO> getSelect(Integer studyPlanId, Integer degreeId);

    StudyPlanSubjectResponseDTO findById(Integer id);

    StudyPlanSubjectEditResponseDTO findEditById(Integer id);
}
