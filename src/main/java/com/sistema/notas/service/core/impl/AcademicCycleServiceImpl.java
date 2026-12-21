package com.sistema.notas.service.core.impl;

import com.sistema.notas.utils.DefaultSort;

import java.time.LocalDate;
import java.util.List;

import com.sistema.notas.entity.enums.EnrollmentStatus;
import com.sistema.notas.respository.catalogues.PeriodRespository;
import com.sistema.notas.respository.core.*;
import org.springframework.transaction.annotation.Transactional;
import com.sistema.notas.entity.enums.StatusEnum;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.sistema.notas.dto.core.academicCycle.AcademicCycleEditResponseDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleFullResponseDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleRequestDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleResponseDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleSimpleResponseDTO;
import com.sistema.notas.dto.generics.DateRangeAvailableDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.catalogues.Degree;
import com.sistema.notas.entity.catalogues.EducationLevel;
import com.sistema.notas.entity.catalogues.Section;
import com.sistema.notas.entity.catalogues.StudyPlan;
import com.sistema.notas.entity.core.AcademicCycle;
import com.sistema.notas.entity.core.Teacher;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.core.AcademicCycleMapper;
import com.sistema.notas.respository.catalogues.DegreeRespository;
import com.sistema.notas.respository.catalogues.SectionRespository;
import com.sistema.notas.respository.catalogues.StudyPlanRepository;
import com.sistema.notas.service.core.AcademicCycleService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
import com.sistema.notas.specifications.core.degree.AcademicCycleSpecification;
import com.sistema.notas.utils.AcademicClosureValidator;
import com.sistema.notas.utils.DateRangeValidator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AcademicCycleServiceImpl implements AcademicCycleService {

    private final AcademicCycleRepository academicCycleRepository;
    private final AcademicCycleMapper academicCycleMapper;
    private final PageMapper pageMapper;
    // realciones
    private final DegreeRespository degreeRespository;
    private final SectionRespository sectionRespository;
    private final StudyPlanRepository studyPlanRepository;
    private final TeacherRepository teacherRepository;
    private final EvaluationsRepository evaluationsRepository;
    private final CoursesRespository coursesRespository;
    private final DegreeEnrollmentRepository  degreeEnrollmentRepository;
    private final PeriodRespository periodRespository;
    private final AcademicClosureValidator academicClosureValidator;

    @Override
    public AcademicCycleResponseDTO save(AcademicCycleRequestDTO academicCycle) {

        DateRangeValidator.requireValidOrder(academicCycle.startDate(), academicCycle.endDate());

        if (academicCycleRepository.existsOverlappingAcademicCycle(academicCycle.degreeId(), academicCycle.sectionId(),
                academicCycle.startDate(), academicCycle.endDate())) {
            throw new BadRequestException("Ya existe un ciclo académico para ese grado y seccion que se traslapa con ese rango de fechas.");
        }

        Degree degree = degreeRespository.findById(academicCycle.degreeId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe el grado con ID: " + academicCycle.degreeId()));

        Section section = sectionRespository.findById(academicCycle.sectionId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe la sección con ID: " + academicCycle.sectionId()));

        Teacher tutor = teacherRepository.findById(academicCycle.tutorId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe el maestro con ID: " + academicCycle.tutorId()));

        StudyPlan studyPlan = resolveStudyPlan(academicCycle.studyPlanId(), degree);

        AcademicCycle entity = academicCycleMapper.toEntity(academicCycle);

        entity.setDegree(degree);
        entity.setTutor(tutor);
        entity.setSection(section);
        entity.setStudyPlan(studyPlan);

        AcademicCycle saved = academicCycleRepository.save(entity);
        return academicCycleMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public AcademicCycleResponseDTO update(Integer id, AcademicCycleRequestDTO academicCycle) {
        AcademicCycle academicCycleFind = academicCycleRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun ciclo académico con el id: " + id));

        DateRangeValidator.requireValidOrder(academicCycle.startDate(), academicCycle.endDate());

        // validacion inversa: cursos con fechas propias y periodos deben seguir dentro del nuevo rango
        // (los cursos que heredan fechas se ajustan solos; sus periodos se cubren con la 2da consulta)
        DateRangeValidator.requireNoChildrenOutside(
                coursesRespository.countOutsideRangeByAcademicCycle(id, academicCycle.startDate(), academicCycle.endDate()),
                "cursos", academicCycle.startDate(), academicCycle.endDate());
        DateRangeValidator.requireNoChildrenOutside(
                periodRespository.countOutsideRangeByAcademicCycle(id, academicCycle.startDate(), academicCycle.endDate()),
                "periodos", academicCycle.startDate(), academicCycle.endDate());

        if (academicCycleRepository.existsOverlappingAcademicCycleForUpdate(
                academicCycle.degreeId(),
                academicCycle.sectionId(),
                academicCycle.startDate(),
                academicCycle.endDate(),
                id)) {
            throw new BadRequestException("Ya existe un ciclo académico para ese grado y seccion que se traslapa con ese rango de fechas.");
        }

        Degree degree = degreeRespository.findById(academicCycle.degreeId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe el grado con ID: " + academicCycle.degreeId()));

        Section section = sectionRespository.findById(academicCycle.sectionId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe la sección con ID: " + academicCycle.sectionId()));

        Teacher tutor = teacherRepository.findById(academicCycle.tutorId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe el maestro con ID: " + academicCycle.tutorId()));

        StudyPlan studyPlan = resolveStudyPlan(academicCycle.studyPlanId(), degree);

        academicCycleFind.setDegree(degree);
        academicCycleFind.setSection(section);
        academicCycleFind.setTutor(tutor);
        academicCycleFind.setStudyPlan(studyPlan);

        academicCycleMapper.updateEntityFromDTO(academicCycle, academicCycleFind);
        return academicCycleMapper.toResponse(academicCycleFind);
    }

    @Override
    public void delete(Integer id) {
        AcademicCycle academicCycleFind = academicCycleRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun ciclo académico con el id: " + id));

        if (academicCycleFind.getStatus() == StatusEnum.CLOSED) {
            throw new BadRequestException("No se puede eliminar un ciclo cerrado.");
        }

        if (coursesRespository.existsByAcademicCycleId(id)) {
            throw new BadRequestException("No se puede eliminar el ciclo porque tiene cursos registrados. Elimínelos primero.");
        }

        if (degreeEnrollmentRepository.existsByAcademicCycleId(id)) {
            throw new BadRequestException("No se puede eliminar el ciclo porque tiene estudiantes matriculados. Retírelos primero.");
        }

        academicCycleRepository.delete(academicCycleFind);
    }

    @Override
    public PaginateResponse<AcademicCycleResponseDTO> obtenerAcademicCyclesPaginados(int page, int size, String search,
            LocalDate fromDate, LocalDate toDate) {
        Pageable pageable = DefaultSort.page(page, size);

        Specification<AcademicCycle> filtros = Specification
                .where(AcademicCycleSpecification.search(search))
                .and(CatalogoSpecification.<AcademicCycle>createdBetween(fromDate, toDate));

        Page<AcademicCycle> academicCycles = academicCycleRepository.findAll(filtros, pageable);

        return pageMapper.toPaginateResponse(
                academicCycles,
                academicCycleMapper::toResponse);
    }

    @Override
    public List<AcademicCycleSimpleResponseDTO> listarToSelects() {
        List<AcademicCycle> academicCycles = academicCycleRepository.findAll(DefaultSort.CREATION_ASC);

        return academicCycles.stream()
                .map(gdt -> new AcademicCycleSimpleResponseDTO(
                        gdt.getId(),
                        gdt.getStatus(),
                        gdt.getFullName(),
                        gdt.getCode(),
                        gdt.getSection().getName(),
                        gdt.getDegree().getName(),
                        gdt.getTutor().getFirstName()))
                .toList();
    }

    @Override
    public AcademicCycleFullResponseDTO obtenerOneAcademicCycle(Integer id) {
        AcademicCycle academicCycleFind = academicCycleRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun ciclo académico con el id: " + id));

        Integer totalStudents = degreeEnrollmentRepository.countByAcademicCycleIdAndStatus(id, EnrollmentStatus.ACTIVE);
        Integer ability = academicCycleFind.getAbility() != null ? academicCycleFind.getAbility() : 0;
        Integer availableSlots = Math.max(0, ability - totalStudents);

        return academicCycleMapper.toFullResponseDTO(academicCycleFind, totalStudents, availableSlots);
    }

    @Override
    public AcademicCycleEditResponseDTO obtenerOneAcademicCycleEdit(Integer id) {
         AcademicCycle academicCycleFind = academicCycleRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun ciclo académico con el id: " + id));

        return academicCycleMapper.toEditResponseDTO(academicCycleFind);
    }

    @Transactional
    @Override
    public AcademicCycleResponseDTO changeAcademicCycleStatus(Integer id, StatusEnum status) {

        AcademicCycle gradeFind = academicCycleRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun ciclo académico con el id: " + id));

        if (gradeFind.getStatus().equals(status)) {
            return academicCycleMapper.toResponse(gradeFind);
        }

        //completar grados
        if (status.equals(StatusEnum.CLOSED)) {
            // cerrar el ciclo cierra todos sus cursos en cascada: cada uno debe estar completo
            academicClosureValidator.requireAcademicCycleReadyToClose(id);
            degreeEnrollmentRepository.finalizeEnrollmentsByAcademicCycle(id, EnrollmentStatus.ACTIVE, EnrollmentStatus.COMPLETED);
        }

        evaluationsRepository.updateEvaluationStatusByAcademicCycleId(id, status);//cerrar evaluaciones
        coursesRespository.updateCourseStatusByAcademicCycleId(id, status);//cerrar cursos
        periodRespository.updatePeriodStatusByAcademicCycleId(id, status);//cerrar periodos
        gradeFind.setStatus(status);
        academicCycleRepository.save(gradeFind);

        return academicCycleMapper.toResponse(gradeFind);
    }

    @Override
    public DateRangeAvailableDTO getAvailableRangeDates(Integer id) {
        AcademicCycle academicCycleFind = academicCycleRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun ciclo académico con el id: " + id));

        return academicCycleMapper.toDateRangeAvailableDTO(academicCycleFind);
    }

    // El plan es obligatorio si el nivel educativo del grado usa planes, y debe pertenecer a ese mismo nivel.
    // Si el nivel no usa planes, no se admite ninguno.
    private StudyPlan resolveStudyPlan(Integer studyPlanId, Degree degree) {
        EducationLevel level = degree.getEducationLevel();
        boolean levelUsesPlan = level != null && Boolean.TRUE.equals(level.getUsesStudyPlan());

        if (studyPlanId == null) {
            if (levelUsesPlan) {
                throw new BadRequestException("El plan de estudios es obligatorio para el nivel educativo '" + level.getName() + "'.");
            }
            return null;
        }

        if (level == null) {
            throw new BadRequestException("El grado '" + degree.getName() + "' no tiene nivel educativo asignado; no se le puede asociar un plan de estudios.");
        }
        if (!levelUsesPlan) {
            throw new BadRequestException("El nivel educativo '" + level.getName() + "' no utiliza plan de estudios.");
        }

        StudyPlan studyPlan = studyPlanRepository.findById(studyPlanId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el plan de estudios con ID: " + studyPlanId));

        if (!studyPlan.getEducationLevel().getId().equals(level.getId())) {
            throw new BadRequestException("El plan de estudios '" + studyPlan.getName() + "' no pertenece al nivel educativo del grado ('" + level.getName() + "').");
        }

        return studyPlan;
    }
}
