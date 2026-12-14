package com.sistema.notas.service.core.impl;

import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectEditResponseDTO;
import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectRequestDTO;
import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectResponseDTO;
import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.catalogues.CourseType;
import com.sistema.notas.entity.catalogues.Degree;
import com.sistema.notas.entity.catalogues.PeriodScheme;
import com.sistema.notas.entity.catalogues.StudyPlan;
import com.sistema.notas.entity.catalogues.Subject;
import com.sistema.notas.entity.core.StudyPlanSubject;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.core.StudyPlanSubjectMapper;
import com.sistema.notas.respository.catalogues.CourseTypeRepository;
import com.sistema.notas.respository.catalogues.DegreeRespository;
import com.sistema.notas.respository.catalogues.PeriodSchemeRepository;
import com.sistema.notas.respository.catalogues.StudyPlanRepository;
import com.sistema.notas.respository.catalogues.SubjectRepository;
import com.sistema.notas.respository.core.CoursesRespository;
import com.sistema.notas.respository.core.StudyPlanSubjectRepository;
import com.sistema.notas.service.core.StudyPlanSubjectService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
import com.sistema.notas.specifications.core.studyPlan.StudyPlanSubjectSpecification;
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
public class StudyPlanSubjectServiceImpl implements StudyPlanSubjectService {

    // malla ordenada: por grado y luego por el orden de la materia
    private static final Sort CURRICULUM_SORT = Sort.by("degree.id").ascending().and(Sort.by("sortOrder").ascending());

    private final StudyPlanSubjectRepository studyPlanSubjectRepository;
    private final StudyPlanSubjectMapper studyPlanSubjectMapper;
    private final PageMapper pageMapper;

    //relaciones
    private final StudyPlanRepository studyPlanRepository;
    private final DegreeRespository degreeRespository;
    private final SubjectRepository subjectRepository;
    private final CourseTypeRepository courseTypeRepository;
    private final PeriodSchemeRepository periodSchemeRepository;
    private final CoursesRespository coursesRespository;

    @Override
    @Transactional
    public StudyPlanSubjectResponseDTO save(StudyPlanSubjectRequestDTO request) {
        if (studyPlanSubjectRepository.existsByStudyPlanIdAndDegreeIdAndSubjectId(
                request.studyPlanId(), request.degreeId(), request.subjectId())) {
            throw new BadRequestException("La materia ya está registrada en ese plan de estudios para ese grado.");
        }

        StudyPlanSubject entity = studyPlanSubjectMapper.toEntity(request);
        setRelations(entity, request);

        StudyPlanSubject saved = studyPlanSubjectRepository.save(entity);
        return studyPlanSubjectMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public StudyPlanSubjectResponseDTO update(Integer id, StudyPlanSubjectRequestDTO request) {
        StudyPlanSubject planSubjectFind = findOrThrow(id);

        if (studyPlanSubjectRepository.existsByStudyPlanIdAndDegreeIdAndSubjectIdAndIdNot(
                request.studyPlanId(), request.degreeId(), request.subjectId(), id)) {
            throw new BadRequestException("La materia ya está registrada en ese plan de estudios para ese grado.");
        }

        studyPlanSubjectMapper.updateEntityFromDTO(request, planSubjectFind);
        setRelations(planSubjectFind, request);

        StudyPlanSubject updated = studyPlanSubjectRepository.save(planSubjectFind);
        return studyPlanSubjectMapper.toResponseDTO(updated);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        StudyPlanSubject planSubjectFind = findOrThrow(id);

        if (coursesRespository.existsByStudyPlanSubjectId(id)) {
            throw new BadRequestException("No se puede eliminar la materia del plan porque hay cursos que la usan.");
        }

        studyPlanSubjectRepository.delete(planSubjectFind);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginateResponse<StudyPlanSubjectResponseDTO> getPaginated(int page, int size, String search, Integer studyPlanId,
                                                                     Integer degreeId, LocalDate fromDate, LocalDate toDate) {
        Pageable pageable = PageRequest.of(page, size, CURRICULUM_SORT);

        Specification<StudyPlanSubject> filtros = Specification
                .where(StudyPlanSubjectSpecification.search(search))
                .and(StudyPlanSubjectSpecification.byStudyPlan(studyPlanId))
                .and(StudyPlanSubjectSpecification.byDegree(degreeId))
                .and(CatalogoSpecification.<StudyPlanSubject>createdBetween(fromDate, toDate));

        Page<StudyPlanSubject> result = studyPlanSubjectRepository.findAll(filtros, pageable);

        return pageMapper.toPaginateResponse(
                result,
                studyPlanSubjectMapper::toResponseDTO
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudyPlanSubjectSimpleResponseDTO> getSelect(Integer studyPlanId, Integer degreeId) {
        List<StudyPlanSubject> subjects = degreeId != null
                ? studyPlanSubjectRepository.findByStudyPlanIdAndDegreeId(studyPlanId, degreeId, CURRICULUM_SORT)
                : studyPlanSubjectRepository.findByStudyPlanId(studyPlanId, CURRICULUM_SORT);

        return subjects.stream()
                .map(studyPlanSubjectMapper::toSimpleResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StudyPlanSubjectResponseDTO findById(Integer id) {
        return studyPlanSubjectMapper.toResponseDTO(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public StudyPlanSubjectEditResponseDTO findEditById(Integer id) {
        return studyPlanSubjectMapper.toEditResponseDTO(findOrThrow(id));
    }

    private StudyPlanSubject findOrThrow(Integer id) {
        return studyPlanSubjectRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("La materia del plan de estudios con el id: " + id + " no existe")
        );
    }

    private void setRelations(StudyPlanSubject entity, StudyPlanSubjectRequestDTO request) {
        StudyPlan studyPlan = studyPlanRepository.findById(request.studyPlanId()).orElseThrow(
                () -> new ResourceNotFoundException("No existe el plan de estudios con ID: " + request.studyPlanId()));

        Degree degree = degreeRespository.findById(request.degreeId()).orElseThrow(
                () -> new ResourceNotFoundException("No existe el grado con ID: " + request.degreeId()));

        requireSameEducationLevel(studyPlan, degree);

        Subject subject = subjectRepository.findById(request.subjectId()).orElseThrow(
                () -> new ResourceNotFoundException("No existe la materia con ID: " + request.subjectId()));

        CourseType courseType = courseTypeRepository.findById(request.courseTypeId()).orElseThrow(
                () -> new ResourceNotFoundException("No existe el tipo de curso con ID: " + request.courseTypeId()));

        entity.setStudyPlan(studyPlan);
        entity.setDegree(degree);
        entity.setSubject(subject);
        entity.setCourseType(courseType);
        entity.setPeriodScheme(findPeriodSchemeOrNull(request.periodSchemeId()));
    }

    private void requireSameEducationLevel(StudyPlan studyPlan, Degree degree) {
        if (degree.getEducationLevel() == null) {
            throw new BadRequestException("El grado '" + degree.getName() + "' no tiene nivel educativo asignado.");
        }
        if (!degree.getEducationLevel().getId().equals(studyPlan.getEducationLevel().getId())) {
            throw new BadRequestException("El grado '" + degree.getName() + "' no pertenece al nivel educativo del plan de estudios '"
                    + studyPlan.getName() + "'.");
        }
    }

    private PeriodScheme findPeriodSchemeOrNull(Integer periodSchemeId) {
        if (periodSchemeId == null) {
            return null;
        }
        return periodSchemeRepository.findById(periodSchemeId).orElseThrow(
                () -> new ResourceNotFoundException("No existe un esquema de periodos con ID: " + periodSchemeId)
        );
    }
}
