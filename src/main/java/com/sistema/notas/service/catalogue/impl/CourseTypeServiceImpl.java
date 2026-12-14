package com.sistema.notas.service.catalogue.impl;

import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.catalogues.CourseType.CourseTypeRequestDTO;
import com.sistema.notas.dto.catalogues.CourseType.CourseTypeResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.catalogues.CourseType;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.catalogues.CourseTypeMapper;
import com.sistema.notas.respository.catalogues.CourseTypeRepository;
import com.sistema.notas.respository.core.CoursesRespository;
import com.sistema.notas.respository.core.StudyPlanSubjectRepository;
import com.sistema.notas.service.catalogue.CourseTypeService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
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

@Service
@RequiredArgsConstructor
public class CourseTypeServiceImpl implements CourseTypeService {

    private final CourseTypeRepository courseTypeRepository;
    private final CourseTypeMapper courseTypeMapper;
    private final PageMapper pageMapper;
    private final StudyPlanSubjectRepository studyPlanSubjectRepository;
    private final CoursesRespository coursesRespository;

    @Override
    @Transactional
    public CourseTypeResponseDTO save(CourseTypeRequestDTO request) {
        if (courseTypeRepository.existsByCode(request.code())) {
            throw new BadRequestException("Ya existe un tipo de curso con el codigo.");
        }

        CourseType saved = courseTypeRepository.save(courseTypeMapper.toEntity(request));
        return courseTypeMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public CourseTypeResponseDTO update(Integer id, CourseTypeRequestDTO request) {
        CourseType courseTypeFind = findOrThrow(id);

        if (courseTypeRepository.existsByCodeAndIdNot(request.code(), id)) {
            throw new BadRequestException("Ya existe un tipo de curso con el codigo.");
        }

        courseTypeMapper.updateEntityFromDTO(request, courseTypeFind);
        CourseType updated = courseTypeRepository.save(courseTypeFind);
        return courseTypeMapper.toResponseDTO(updated);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        CourseType courseTypeFind = findOrThrow(id);

        if (studyPlanSubjectRepository.existsByCourseTypeId(id)) {
            throw new BadRequestException("No se puede eliminar el tipo de curso porque está asignado a materias de Planes de Estudio.");
        }

        if (coursesRespository.existsByCourseTypeId(id)) {
            throw new BadRequestException("No se puede eliminar el tipo de curso porque está asignado a cursos.");
        }

        courseTypeRepository.delete(courseTypeFind);
    }

    @Override
    public PaginateResponse<CourseTypeResponseDTO> getPaginated(int page, int size, String search,
                                                               LocalDate fromDate, LocalDate toDate) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<CourseType> filtros = Specification
                .where(CatalogoSpecification.<CourseType>searchContains(search))
                .and(CatalogoSpecification.<CourseType>createdBetween(fromDate, toDate));

        Page<CourseType> result = courseTypeRepository.findAll(filtros, pageable);

        return pageMapper.toPaginateResponse(
                result,
                courseTypeMapper::toResponseDTO
        );
    }

    @Override
    public List<CatalogueSimpleResponseDTO> getSelect() {
        return courseTypeRepository.findAll().stream()
                .map(ct -> new CatalogueSimpleResponseDTO(ct.getId(), ct.getName()))
                .toList();
    }

    @Override
    public CourseTypeResponseDTO findById(Integer id) {
        return courseTypeMapper.toResponseDTO(findOrThrow(id));
    }

    private CourseType findOrThrow(Integer id) {
        return courseTypeRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("El tipo de curso con el id: " + id + " no existe")
        );
    }
}
