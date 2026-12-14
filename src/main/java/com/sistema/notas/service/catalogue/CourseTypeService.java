package com.sistema.notas.service.catalogue;

import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.catalogues.CourseType.CourseTypeRequestDTO;
import com.sistema.notas.dto.catalogues.CourseType.CourseTypeResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;

import java.time.LocalDate;
import java.util.List;

public interface CourseTypeService {
    CourseTypeResponseDTO save(CourseTypeRequestDTO request);

    CourseTypeResponseDTO update(Integer id, CourseTypeRequestDTO request);

    void delete(Integer id);

    PaginateResponse<CourseTypeResponseDTO> getPaginated(int page, int size, String search,
                                                        LocalDate fromDate, LocalDate toDate);

    List<CatalogueSimpleResponseDTO> getSelect();

    CourseTypeResponseDTO findById(Integer id);
}
