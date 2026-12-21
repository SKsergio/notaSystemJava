package com.sistema.notas.service.catalogue.impl;

import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.catalogues.Degree.DegreeEditResponseDTO;
import com.sistema.notas.dto.catalogues.Degree.DegreeRequestDTO;
import com.sistema.notas.dto.catalogues.Degree.DegreeResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.catalogues.Degree;
import com.sistema.notas.entity.catalogues.EducationLevel;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.catalogues.DegreeMapper;
import com.sistema.notas.respository.catalogues.DegreeRespository;
import com.sistema.notas.respository.catalogues.EducationLevelRepository;
import com.sistema.notas.respository.core.AcademicCycleRepository;
import com.sistema.notas.respository.core.StudyPlanSubjectRepository;
import com.sistema.notas.service.catalogue.DegreeService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
import com.sistema.notas.specifications.catalogue.DegreeSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DegreeServiceImpl implements DegreeService {

    private final DegreeRespository degreeRespository;
    private final PageMapper pageMapper;
    private final DegreeMapper degreeMapper;

    //relaciones
    private final AcademicCycleRepository academicCycleRepository;
    private final StudyPlanSubjectRepository studyPlanSubjectRepository;
    private final EducationLevelRepository educationLevelRepository;

    @Override
    @Transactional
    public DegreeResponseDTO save(DegreeRequestDTO request) {
        if (degreeRespository.existsByCode(request.code())) {
            throw new BadRequestException("Ya existe un Grado con ese codigo");
        }

        Degree entity = degreeMapper.toEntity(request);
        entity.setEducationLevel(findEducationLevel(request.educationLevelId()));

        Degree saved = degreeRespository.save(entity);
        return degreeMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginateResponse<DegreeResponseDTO> obtenerGradosPaginados(int page, int size, String search, Integer educationLevelId,
                                                                     LocalDate fromDate, LocalDate toDate) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<Degree> filtros = Specification
                .where(CatalogoSpecification.<Degree>searchContains(search))
                .and(DegreeSpecification.byEducationLevel(educationLevelId))
                .and(CatalogoSpecification.<Degree>createdBetween(fromDate, toDate));

        Page<Degree> result = degreeRespository.findAll(filtros, pageable);

        return pageMapper.toPaginateResponse(
                result,
                degreeMapper::toResponseDTO
        );
    }

    @Override
    @Transactional
    public DegreeResponseDTO update(Integer id, DegreeRequestDTO request) {
        Degree oldDegree = findOrThrow(id);

        if (degreeRespository.existsByCodeAndIdNot(request.code(), id)) {
            throw new BadRequestException("Ya existe un Grado con ese codigo");
        }

        degreeMapper.updateEntityFromDTO(request, oldDegree);

        // los grados existentes pueden venir sin nivel: se compara null-safe
        Integer currentLevelId = oldDegree.getEducationLevel() != null ? oldDegree.getEducationLevel().getId() : null;
        if (!Objects.equals(currentLevelId, request.educationLevelId())) {
            oldDegree.setEducationLevel(findEducationLevel(request.educationLevelId()));
        }

        Degree updated = degreeRespository.save(oldDegree);
        return degreeMapper.toResponseDTO(updated);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Degree oldDegree = findOrThrow(id);

        if (academicCycleRepository.existsByDegreeId(id)) {
            throw new BadRequestException("No se puede eliminar el Grado porque tiene Ciclos Académicos asignados y activos.");
        }

        if (studyPlanSubjectRepository.existsByDegreeId(id)) {
            throw new BadRequestException("No se puede eliminar el Grado porque tiene materias asignadas en Planes de Estudio.");
        }

        degreeRespository.delete(oldDegree);
    }

    @Override
    public List<CatalogueSimpleResponseDTO> obtenerGradosParaSelect(Integer educationLevelId) {
        List<Degree> degrees = educationLevelId != null
                ? degreeRespository.findByEducationLevelId(educationLevelId)
                : degreeRespository.findAll();

        return degrees.stream()
                .map(dg -> new CatalogueSimpleResponseDTO(dg.getId(), dg.getName()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DegreeResponseDTO findById(Integer id) {
        return degreeMapper.toResponseDTO(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public DegreeEditResponseDTO findEditById(Integer id) {
        return degreeMapper.toEditResponseDTO(findOrThrow(id));
    }

    @Override
    public Optional<Degree> findByName(String name) {
        return degreeRespository.findByName(name);
    }

    @Override
    public Optional<Degree> findByCode(String code) {
        return degreeRespository.findByCode(code);
    }

    private Degree findOrThrow(Integer id) {
        return degreeRespository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("El grado con el id: " + id + " no existe")
        );
    }

    private EducationLevel findEducationLevel(Integer educationLevelId) {
        return educationLevelRepository.findById(educationLevelId).orElseThrow(
                () -> new ResourceNotFoundException("No existe un nivel educativo con ID: " + educationLevelId)
        );
    }
}
