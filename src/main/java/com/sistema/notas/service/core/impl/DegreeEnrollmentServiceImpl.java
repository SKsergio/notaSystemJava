package com.sistema.notas.service.core.impl;

import com.sistema.notas.utils.DefaultSort;

import com.sistema.notas.dto.core.degreeEnrollment.BatchEnrollmentRequestDTO;
import com.sistema.notas.dto.core.degreeEnrollment.DegreeEnrollmentRequestDTO;
import com.sistema.notas.dto.core.degreeEnrollment.DegreeEnrollmentResponseDTO;
import com.sistema.notas.dto.core.degreeEnrollment.DegreeEnrollmentSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.core.DegreeEnrollment;
import com.sistema.notas.entity.core.AcademicCycle;
import com.sistema.notas.entity.core.Student;
import com.sistema.notas.entity.enums.EnrollmentStatus;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.core.DegreeEnrollmentMapper;
import com.sistema.notas.respository.core.DegreeEnrollmentRepository;
import com.sistema.notas.respository.core.AcademicCycleRepository;
import com.sistema.notas.respository.core.StudentRepository;
import com.sistema.notas.service.core.DegreeEnrollmentService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
import com.sistema.notas.specifications.core.degree.DegreeEnrollmentSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DegreeEnrollmentServiceImpl implements DegreeEnrollmentService {

    // inyectando dependencias
    private final DegreeEnrollmentRepository degreeEnrollmentRepository;
    private final DegreeEnrollmentMapper degreeEnrollmentMapper;
    private final PageMapper pageMapper;

    // relaciones
    private final StudentRepository studentRepository;
    private final AcademicCycleRepository academicCycleRepository;

    @Override
    public DegreeEnrollmentResponseDTO save(DegreeEnrollmentRequestDTO degreeEnrollmentDTO) {
        // validaciones
        Student student = studentRepository.findById(degreeEnrollmentDTO.studentId())
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "No existe ningun Alumno con el ID: " + degreeEnrollmentDTO.studentId()));

        AcademicCycle academicCycle = academicCycleRepository.findById(degreeEnrollmentDTO.academicCycleId())
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "No existe ningun grado con el ID: " + degreeEnrollmentDTO.academicCycleId()));

        Integer targetYear = academicCycle.getYear();

        if (degreeEnrollmentRepository.hasOverlappingEnrollment(student.getId(), academicCycle.getStartDate(), academicCycle.getEndDate())) {
            throw new BadRequestException(
                    "El estudiante ya está matriculado en un grado para el periodo " + targetYear);
        }

        if (degreeEnrollmentRepository.isEnrollmentDuplicated(degreeEnrollmentDTO.academicCycleId(),
                degreeEnrollmentDTO.studentId())) {
            throw new BadRequestException("Ya existe una matricula para este grado y para este estudiante");
        }

        DegreeEnrollment entity = degreeEnrollmentMapper.toEntity(degreeEnrollmentDTO);
        entity.setStudent(student);
        entity.setAcademicCycle(academicCycle);

        DegreeEnrollment degreeEnrollment = degreeEnrollmentRepository.save(entity);
        return degreeEnrollmentMapper.toResponseDTO(degreeEnrollment);
    }

    @Override
    public void delete(Integer id) {
        DegreeEnrollment enrollmentFind = degreeEnrollmentRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ninguna inscripcion con esta id"));

        degreeEnrollmentRepository.delete(enrollmentFind);
    }

    @Override
    public PaginateResponse<DegreeEnrollmentResponseDTO> obtenerEnrtollmentPaginados(int page, int size, String search,
            LocalDate fromDate, LocalDate toDate) {
        Pageable pagable = DefaultSort.page(page, size);

        Specification<DegreeEnrollment> filtros = Specification
                .where(DegreeEnrollmentSpecification.search(search))
                .and(CatalogoSpecification.<DegreeEnrollment>createdBetween(fromDate, toDate));

        Page<DegreeEnrollment> courses = degreeEnrollmentRepository.findAll(filtros, pagable);

        return pageMapper.toPaginateResponse(
                courses,
                degreeEnrollmentMapper::toResponseDTO);
    }

    @Override
    public List<DegreeEnrollmentSimpleResponseDTO> listarToSelects() {
        List<DegreeEnrollment> enrollments = degreeEnrollmentRepository.findAll(DefaultSort.CREATION_ASC);

        return enrollments.stream()
                .map(enr -> new DegreeEnrollmentSimpleResponseDTO(
                        enr.getId(),
                        enr.getStudent().getfullName(),
                        enr.getAcademicCycle().getFullName(),
                        enr.getStatus()))
                .toList();
    }

    @Override
    @Transactional
    public DegreeEnrollmentResponseDTO changeStatusEnrollment(Integer id, EnrollmentStatus status) {
        DegreeEnrollment enrollmentFind = degreeEnrollmentRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No existe ninguna inscripcion con esta id"));

        if (enrollmentFind.getStatus().equals(status)) {
            return degreeEnrollmentMapper.toResponseDTO(enrollmentFind);
        }

        enrollmentFind.setStatus(status);
        return degreeEnrollmentMapper.toResponseDTO(enrollmentFind);
    }

    @Transactional(readOnly = true)
    @Override
    public PaginateResponse<DegreeEnrollmentResponseDTO> getEnrollmentsByAcademicCycle(int page, int size,
            Integer academicCycleId) {
        Pageable pagable = DefaultSort.page(page, size);
        Page<DegreeEnrollment> enrollments = degreeEnrollmentRepository.findByAcademicCycleId(academicCycleId, pagable);

        return pageMapper.toPaginateResponse(
                enrollments,
                degreeEnrollmentMapper::toResponseDTO);
    }

    @Override
    public List<DegreeEnrollmentResponseDTO> enrollInBatch(BatchEnrollmentRequestDTO requestDTO) {
        AcademicCycle academicCycle = academicCycleRepository.findById(requestDTO.academicCycleId())
                .orElseThrow(() -> new ResourceNotFoundException("El grado academico no existe"));

        Integer currentEnrolled = degreeEnrollmentRepository.countByAcademicCycleIdAndStatus(academicCycle.getId(),
                EnrollmentStatus.ACTIVE);
        Integer ability = academicCycle.getAbility() != null ? academicCycle.getAbility() : 0;
        Integer availableSlots = Math.max(0, ability - currentEnrolled);

        if (requestDTO.studentIds().size() > availableSlots) {
            throw new BadRequestException("No hay cupos suficientes. Intentas matricular "
                    + requestDTO.studentIds().size() + " alumnos, pero solo quedan " + availableSlots + " cupos.");
        }

        List<Student> studentsToEnroll = studentRepository.findAllById(requestDTO.studentIds());

        // validando que todo realmente exista
        if (studentsToEnroll.size() != requestDTO.studentIds().size()) {
            throw new BadRequestException("Algunos ids proporcionados no existen");
        }

        List<Integer> duplicatedInGrade = degreeEnrollmentRepository.findDuplicatedStudentIdsInGrade(
                academicCycle.getId(), requestDTO.studentIds());

        if (!duplicatedInGrade.isEmpty()) {
            throw new BadRequestException(
                    "Los siguientes estudiantes ya están matriculados en esta sección: IDs " + duplicatedInGrade);
        }

        // 3B. Validar si ya están matriculados en el mismo AÑO (pero quizás en otra
        // sección)
        List<Integer> enrolledInYear = degreeEnrollmentRepository.findStudentIdsAlreadyEnrolledInPeriod(
                academicCycle.getStartDate(), academicCycle.getEndDate(), requestDTO.studentIds());

        if (!enrolledInYear.isEmpty()) {
            throw new BadRequestException("Los siguientes estudiantes ya tienen una matrícula activa para el año "
                    + academicCycle.getYear() + ": IDs " + enrolledInYear);
        }

        List<DegreeEnrollment> newEnrollments = studentsToEnroll.stream().map(student -> {
            DegreeEnrollment enrollment = new DegreeEnrollment();
            enrollment.setAcademicCycle(academicCycle);
            enrollment.setStudent(student);
            enrollment.setStatus(EnrollmentStatus.ACTIVE);
            return enrollment;
        }).toList();

        List<DegreeEnrollment> savedEnrollments = degreeEnrollmentRepository.saveAll(newEnrollments);

        return savedEnrollments.stream()
                .map(degreeEnrollmentMapper::toResponseDTO)
                .toList();

    }
}
