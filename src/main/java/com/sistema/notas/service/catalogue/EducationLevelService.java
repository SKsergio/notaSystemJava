package com.sistema.notas.service.catalogue;

import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.catalogues.EducationLevel.EducationLevelEditResponseDTO;
import com.sistema.notas.dto.catalogues.EducationLevel.EducationLevelRequestDTO;
import com.sistema.notas.dto.catalogues.EducationLevel.EducationLevelResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;

import java.time.LocalDate;
import java.util.List;

public interface EducationLevelService {
    EducationLevelResponseDTO save(EducationLevelRequestDTO request);

    EducationLevelResponseDTO update(Integer id, EducationLevelRequestDTO request);

    void delete(Integer id);

    PaginateResponse<EducationLevelResponseDTO> getPaginated(int page, int size, String search, Integer periodSchemeId,
                                                            LocalDate fromDate, LocalDate toDate);

    List<CatalogueSimpleResponseDTO> getSelect();

    EducationLevelResponseDTO findById(Integer id);

    EducationLevelEditResponseDTO findEditById(Integer id);
}
