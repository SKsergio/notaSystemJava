package com.sistema.notas.service.core.impl;

import java.time.LocalDate;
import java.util.List;

import com.sistema.notas.entity.enums.EnrollmentStatus;
import com.sistema.notas.respository.catalogues.PeriodRespository;
import com.sistema.notas.respository.core.*;
import org.springframework.transaction.annotation.Transactional;
import com.sistema.notas.entity.enums.StatusEnum;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.sistema.notas.dto.core.gradeDetail.GradeDetailEditResponseDTO;
import com.sistema.notas.dto.core.gradeDetail.GradeDetailFullResponseDTO;
import com.sistema.notas.dto.core.gradeDetail.GradeDetailRequestDTO;
import com.sistema.notas.dto.core.gradeDetail.GradeDetailResponseDTO;
import com.sistema.notas.dto.core.gradeDetail.GradeDetailSimpleResponseDTO;
import com.sistema.notas.dto.generics.DateRangeAvailableDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.catalogues.Degree;
import com.sistema.notas.entity.catalogues.Section;
import com.sistema.notas.entity.core.GradeDetail;
import com.sistema.notas.entity.core.Teacher;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.core.GradeDetailMapper;
import com.sistema.notas.respository.catalogues.DegreeRespository;
import com.sistema.notas.respository.catalogues.SectionRespository;
import com.sistema.notas.service.core.GradeDetailService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
import com.sistema.notas.specifications.core.degree.GradeDetailSpecification;
import com.sistema.notas.utils.AcademicClosureValidator;
import com.sistema.notas.utils.DateRangeValidator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GradeDetailServiceImpl implements GradeDetailService {

    private final GradeDetailRepository gradeDetailRepository;
    private final GradeDetailMapper gradeDetailMapper;
    private final PageMapper pageMapper;
    // realciones
    private final DegreeRespository degreeRespository;
    private final SectionRespository sectionRespository;
    private final TeacherRepository teacherRepository;
    private final EvaluationsRepository evaluationsRepository;
    private final CoursesRespository coursesRespository;
    private final DegreeEnrollmentRepository  degreeEnrollmentRepository;
    private final PeriodRespository periodRespository;
    private final AcademicClosureValidator academicClosureValidator;

    @Override
    public GradeDetailResponseDTO save(GradeDetailRequestDTO gradeDetail) {

        DateRangeValidator.requireValidOrder(gradeDetail.startDate(), gradeDetail.endDate());

        if (gradeDetailRepository.existsOverlappingGradeDetail(gradeDetail.degreeId(), gradeDetail.sectionId(),
                gradeDetail.startDate(), gradeDetail.endDate())) {
            throw new BadRequestException("Ya existe un detalle de grado para ese grado y seccion que se traslapa con ese rango de fechas.");
        }

        Degree degree = degreeRespository.findById(gradeDetail.degreeId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe el grado con ID: " + gradeDetail.degreeId()));

        Section section = sectionRespository.findById(gradeDetail.sectionId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe la sección con ID: " + gradeDetail.sectionId()));

        Teacher tutor = teacherRepository.findById(gradeDetail.tutorId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe el maestro con ID: " + gradeDetail.tutorId()));

        GradeDetail entity = gradeDetailMapper.toEntity(gradeDetail);

        entity.setDegree(degree);
        entity.setTutor(tutor);
        entity.setSection(section);

        GradeDetail saved = gradeDetailRepository.save(entity);
        return gradeDetailMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public GradeDetailResponseDTO update(Integer id, GradeDetailRequestDTO gradeDetail) {
        GradeDetail gradeDetailFind = gradeDetailRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun detalle de grado con el id: " + id));

        DateRangeValidator.requireValidOrder(gradeDetail.startDate(), gradeDetail.endDate());

        // validacion inversa: cursos con fechas propias y periodos deben seguir dentro del nuevo rango
        // (los cursos que heredan fechas se ajustan solos; sus periodos se cubren con la 2da consulta)
        DateRangeValidator.requireNoChildrenOutside(
                coursesRespository.countOutsideRangeByGradeDetail(id, gradeDetail.startDate(), gradeDetail.endDate()),
                "cursos", gradeDetail.startDate(), gradeDetail.endDate());
        DateRangeValidator.requireNoChildrenOutside(
                periodRespository.countOutsideRangeByGradeDetail(id, gradeDetail.startDate(), gradeDetail.endDate()),
                "periodos", gradeDetail.startDate(), gradeDetail.endDate());

        if (gradeDetailRepository.existsOverlappingGradeDetailForUpdate(
                gradeDetail.degreeId(),
                gradeDetail.sectionId(),
                gradeDetail.startDate(),
                gradeDetail.endDate(),
                id)) {
            throw new BadRequestException("Ya existe un detalle de grado para ese grado y seccion que se traslapa con ese rango de fechas.");
        }

        Degree degree = degreeRespository.findById(gradeDetail.degreeId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe el grado con ID: " + gradeDetail.degreeId()));

        Section section = sectionRespository.findById(gradeDetail.sectionId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe la sección con ID: " + gradeDetail.sectionId()));

        Teacher tutor = teacherRepository.findById(gradeDetail.tutorId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No existe el maestro con ID: " + gradeDetail.tutorId()));

        gradeDetailFind.setDegree(degree);
        gradeDetailFind.setSection(section);
        gradeDetailFind.setTutor(tutor);

        gradeDetailMapper.updateEntityFromDTO(gradeDetail, gradeDetailFind);
        return gradeDetailMapper.toResponse(gradeDetailFind);
    }

    @Override
    public void delete(Integer id) {
        GradeDetail gradeDetailFind = gradeDetailRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun detalle de grado con el id: " + id));

        if (gradeDetailFind.getStatus() == StatusEnum.CLOSED) {
            throw new BadRequestException("No se puede eliminar un ciclo cerrado.");
        }

        if (coursesRespository.existsByGradeDetailId(id)) {
            throw new BadRequestException("No se puede eliminar el ciclo porque tiene cursos registrados. Elimínelos primero.");
        }

        if (degreeEnrollmentRepository.existsByGradeDetailId(id)) {
            throw new BadRequestException("No se puede eliminar el ciclo porque tiene estudiantes matriculados. Retírelos primero.");
        }

        gradeDetailRepository.delete(gradeDetailFind);
    }

    @Override
    public PaginateResponse<GradeDetailResponseDTO> obtenerGradaDetailPaginados(int page, int size, String search,
            LocalDate fromDate, LocalDate toDate) {
        Pageable pageable = PageRequest.of(page, size);

        Specification<GradeDetail> filtros = Specification
                .where(GradeDetailSpecification.search(search))
                .and(CatalogoSpecification.<GradeDetail>createdBetween(fromDate, toDate));

        Page<GradeDetail> gradesDetail = gradeDetailRepository.findAll(filtros, pageable);

        return pageMapper.toPaginateResponse(
                gradesDetail,
                gradeDetailMapper::toResponse);
    }

    @Override
    public List<GradeDetailSimpleResponseDTO> listarToSelects() {
        List<GradeDetail> gradeDetails = gradeDetailRepository.findAll();

        return gradeDetails.stream()
                .map(gdt -> new GradeDetailSimpleResponseDTO(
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
    public GradeDetailFullResponseDTO obtenerOneGradeDetail(Integer id) {
        GradeDetail gradeDetailFind = gradeDetailRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun detalle de grado con el id: " + id));

        Integer totalStudents = degreeEnrollmentRepository.countByGradeDetailIdAndStatus(id, EnrollmentStatus.ACTIVE);
        Integer ability = gradeDetailFind.getAbility() != null ? gradeDetailFind.getAbility() : 0;
        Integer availableSlots = Math.max(0, ability - totalStudents);

        return gradeDetailMapper.toFullResponseDTO(gradeDetailFind, totalStudents, availableSlots);
    }

    @Override
    public GradeDetailEditResponseDTO obtenerOneGradeDetailEdit(Integer id) {
         GradeDetail gradeDetailFind = gradeDetailRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun detalle de grado con el id: " + id));

        return gradeDetailMapper.toEditResponseDTO(gradeDetailFind);
    }

    @Transactional
    @Override
    public GradeDetailResponseDTO changeGradeDetailStatus(Integer id, StatusEnum status) {

        GradeDetail gradeFind = gradeDetailRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun detalle de grado con el id: " + id));

        if (gradeFind.getStatus().equals(status)) {
            return gradeDetailMapper.toResponse(gradeFind);
        }

        //completar grados
        if (status.equals(StatusEnum.CLOSED)) {
            // cerrar el ciclo cierra todos sus cursos en cascada: cada uno debe estar completo
            academicClosureValidator.requireGradeDetailReadyToClose(id);
            degreeEnrollmentRepository.finalizeEnrollmentsByGradeDetail(id, EnrollmentStatus.ACTIVE, EnrollmentStatus.COMPLETED);
        }

        evaluationsRepository.updateEvaluationStatusByGradeDetailId(id, status);//cerrar evaluaciones
        coursesRespository.updateCourseStatusByGradeDetailId(id, status);//cerrar cursos
        periodRespository.updatePeriodStatusByGradeDetailId(id, status);//cerrar periodos
        gradeFind.setStatus(status);
        gradeDetailRepository.save(gradeFind);

        return gradeDetailMapper.toResponse(gradeFind);
    }

    @Override
    public DateRangeAvailableDTO getAvailableRangeDates(Integer id) {
        GradeDetail gradeDetailFind = gradeDetailRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ningun detalle de grado con el id: " + id));

        return gradeDetailMapper.toDateRangeAvailableDTO(gradeDetailFind);
    }

}
