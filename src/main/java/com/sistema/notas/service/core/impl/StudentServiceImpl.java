package com.sistema.notas.service.core.impl;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import com.sistema.notas.entity.core.DegreeEnrollment;
import com.sistema.notas.entity.core.AcademicCycle;
import com.sistema.notas.entity.enums.EnrollmentStatus;
import com.sistema.notas.respository.core.DegreeEnrollmentRepository;
import com.sistema.notas.respository.core.PersonRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.sistema.notas.dto.core.student.StudentEditRequestDTO;
import com.sistema.notas.dto.core.student.StudentFullResponseDTO;
import com.sistema.notas.dto.core.student.StudentRequestDTO;
import com.sistema.notas.dto.core.student.StudentResponseDTO;
import com.sistema.notas.dto.core.student.StudentResponseEditDTO;
import com.sistema.notas.dto.core.student.StudentSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.core.Student;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.core.StudentMapper;
import com.sistema.notas.respository.core.StudentRepository;
import com.sistema.notas.service.core.StudentService;
import com.sistema.notas.service.fileStorage.FileStorageService;
import com.sistema.notas.service.security.UserProvisioningService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
import com.sistema.notas.specifications.core.people.StudentSpecification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    //inyección de dependencias
    private final UserProvisioningService userProvisioningService;
    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;
    private final PageMapper pageMapper;
    private final PersonRepository personRepository;
    private final FileStorageService fileStorageService;
    private final DegreeEnrollmentRepository degreeEnrollmentRepository;

    @Override
    public StudentResponseDTO save(StudentRequestDTO studentRequestDTO) {
        if (personRepository.existsByEmail(studentRequestDTO.email())) {
            throw new BadRequestException(
                    "Ya hay una persona registrada con el correo: " + studentRequestDTO.email());
        }

        if (studentRepository.existsByCarnet(studentRequestDTO.carnet())) {
            throw new BadRequestException(
                    "Ya hay un estudiante registrado con el carnet: " + studentRequestDTO.carnet());
        }

        Student entity = studentMapper.toEntity(studentRequestDTO);

        if (studentRequestDTO.photo() != null && !studentRequestDTO.photo().isEmpty()) {
            String fileName = fileStorageService.storeFile(studentRequestDTO.photo());
            entity.setRoutePhoto(fileName);
        }

        Student saved = studentRepository.save(entity);

        //crear usuario global para el estudiante
        userProvisioningService.provisionUserForCurrentTenant(saved.getEmail(), "STUDENT", saved.getId());
        
        return studentMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public StudentResponseDTO update(Integer id, StudentEditRequestDTO studentRequestDTO) {
        Student studentFind = studentRepository.findById(id).orElseThrow(
                () -> new BadRequestException("No se encontró el estudiante con id: " + id));

        if (personRepository.existsByEmailAndIdNot(studentRequestDTO.email(), id)) {
            throw new BadRequestException(
                    "Ya hay un estudiante Registrado con el correo: " + studentRequestDTO.email());
        }

        if (studentRepository.existsByCarnetAndIdNot(studentRequestDTO.carnet(), id)) {
            throw new BadRequestException(
                    "Ya hay un estudiante registrado con el carnet: " + studentRequestDTO.carnet());
        }

        studentMapper.updateEntityFromDTO(studentRequestDTO, studentFind);

        if (studentRequestDTO.photo() != null && !studentRequestDTO.photo().isEmpty()) {
            // obtener nombre de la antigua
            String oldNamePhoto = studentFind.getRoutePhoto();

            // nueva foto
            String fileName = fileStorageService.storeFile(studentRequestDTO.photo());
            studentFind.setRoutePhoto(fileName);

            if (oldNamePhoto != null && !oldNamePhoto.isEmpty()) {
                fileStorageService.delteFile(oldNamePhoto);
            }
        }
        return studentMapper.toResponseDTO(studentFind);
    }

    @Override
    public void delete(Integer id) {
        Student studentFind = studentRepository.findById(id).orElseThrow(
                () -> new BadRequestException("No se encontró el estudiante con id: " + id));
        studentRepository.delete(studentFind);
        userProvisioningService.deactivateAccessForCurrentTenant(id, "STUDENT");
    }

    @Override
    public PaginateResponse<StudentResponseDTO> obtenerStudentPaginados(int page, int size, String search, LocalDate startDate, LocalDate endDate) {
        Pageable pageable = PageRequest.of(page, size);

        Specification<Student> filtros = Specification
                .where(StudentSpecification.searchAll(search))
                .and(CatalogoSpecification.<Student>createdBetween(startDate, endDate));

        Page<Student> studentsPage = studentRepository.findAll(filtros, pageable);

        Map<Integer, String> studentDegreeMap = getActiveDegreesMapForStudents(studentsPage.getContent());

        Page<StudentResponseDTO> dtoPage = studentsPage.map(student -> {
            String grado = studentDegreeMap.getOrDefault(student.getId(), "No matriculado");
            return studentMapper.toResponseDTOWithDegree(student, grado);
        });

        return pageMapper.toPaginateResponse(dtoPage, dto -> dto);
    }


    // Método privado de apoyo dentro de StudentService
    private Map<Integer, String> getActiveDegreesMapForStudents(List<Student> students) {
        List<Integer> studentIds = students.stream()
                .map(Student::getId)
                .toList();

        if (studentIds.isEmpty()) {
            return Collections.emptyMap();
        }

        LocalDate currentDate = LocalDate.now();

        List<DegreeEnrollment> activeEnrollments = degreeEnrollmentRepository
                .findActiveEnrollmentsByStudentIdsAndDate(studentIds, currentDate, EnrollmentStatus.ACTIVE);

        return activeEnrollments.stream()
                .collect(Collectors.toMap(
                        en -> en.getStudent().getId(),
                        en -> en.getAcademicCycle().getFullName(),
                        (existing, replacement) -> existing // Por si un alumno tiene 2 matrículas activas por error, no crashea
                ));
    }

    @Override
    public List<StudentSimpleResponseDTO> listartoSelect(String search) {
        Specification<Student> filtros = Specification
                .where(StudentSpecification.searchAll(search));

        List<Student> students = studentRepository.findAll(filtros);

        return students.stream()
                .map(studentMapper::toSimpleResponseDTO)
                .toList();
    }

    @Override
    public StudentFullResponseDTO obtenerStudent(Integer id) {
        Student studentFind = studentRepository.findById(id).orElseThrow(
                () -> new BadRequestException("No se encontró el estudiante con id: " + id));

        LocalDate currentDate = LocalDate.now();

        // Buscamos el detalle del grado
        Optional<AcademicCycle> academicCycleOpt = degreeEnrollmentRepository.findCurrentAcademicCycle(
                studentFind.getId(), currentDate, EnrollmentStatus.ACTIVE);

        String degreeName = academicCycleOpt.map(AcademicCycle::getFullName).orElse("No matriculado");
        Integer academicCycleId = academicCycleOpt.map(AcademicCycle::getId).orElse(null);

        return studentMapper.toFullResponse(studentFind, degreeName, academicCycleId);
    }

    @Override
    public StudentResponseEditDTO obtenerStudentEdit(Integer id) {
        Student studentFind = studentRepository.findById(id).orElseThrow(
                () -> new BadRequestException("No se encontró el estudiante con id: " + id));

        return studentMapper.toResponseEditDto(studentFind);
    }

}
