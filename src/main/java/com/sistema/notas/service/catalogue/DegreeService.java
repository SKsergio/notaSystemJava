package com.sistema.notas.service.catalogue;

import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.catalogues.Degree.DegreeEditResponseDTO;
import com.sistema.notas.dto.catalogues.Degree.DegreeRequestDTO;
import com.sistema.notas.dto.catalogues.Degree.DegreeResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.catalogues.Degree;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DegreeService {
    DegreeResponseDTO save(DegreeRequestDTO degree);

    DegreeResponseDTO update(Integer id, DegreeRequestDTO degree);

    void delete(Integer id);

    PaginateResponse<DegreeResponseDTO> obtenerGradosPaginados(int page, int size, String search, Integer educationLevelId,
            LocalDate fromDate, LocalDate toDate);

    // educationLevelId opcional: sin el trae todos los grados
    List<CatalogueSimpleResponseDTO> obtenerGradosParaSelect(Integer educationLevelId);

    DegreeResponseDTO findById(Integer id);

    DegreeEditResponseDTO findEditById(Integer id);

    Optional<Degree> findByName(String name);

    Optional<Degree> findByCode(String code);
}
