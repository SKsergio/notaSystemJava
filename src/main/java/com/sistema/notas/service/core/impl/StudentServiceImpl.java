package com.sistema.notas.service.core.impl;

import com.sistema.notas.utils.DefaultSort;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import com.sistema.notas.entity.core.DegreeEnrollment;
import com.sistema.notas.entity.core.AcademicCycle;
import com.sistema.notas.entity.enums.EnrollmentStatus;
import com.sistema.notas.respository.core.DegreeEnrollmentRepository;
import com.sistema.notas.entity.InstitutionalPerson;
import org.springframework.data.domain.Page;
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
import com.sistema.notas.service.core.PersonService;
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
    private final PersonService personService;
    private final DegreeEnrollmentRepository degreeEnrollmentRepository;

    @Override
    @Transactional
    public StudentResponseDTO save(StudentRequestDTO studentRequestDTO) {
        if (studentRequestDTO.personId() != null && studentRepository.existsByPersonId(studentRequestDTO.personId())) {
            throw new BadRequestException("Esta persona ya tiene un perfil de estudiante en la institución.");
        }

        if (studentRepository.existsByCarnet(studentRequestDTO.carnet())) {
            throw new BadRequestException(
                    "Ya hay un estudiante registrado con el carnet: " + studentRequestDTO.carnet());
        }

        // Persona existente (personId) o nueva; valida correo y foto
        InstitutionalPerson person = personService.resolveForNewProfile(studentRequestDTO.personId(), studentRequestDTO);

        Student entity = studentMapper.toEntity(studentRequestDTO);
        entity.setPerson(person);

        Student saved = studentRepository.save(entity);

        //crear usuario global (o reutilizarlo) y agregarle el perfil de estudiante
        userProvisioningService.provisionUserForCurrentTenant(person.getEmail(), "STUDENT", saved.getId());
        
        return studentMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public StudentResponseDTO update(Integer id, StudentEditRequestDTO studentRequestDTO) {
        Student studentFind = studentRepository.findById(id).orElseThrow(
                () -> new BadRequestException("No se encontró el estudiante con id: " + id));

        if (studentRepository.existsByCarnetAndIdNot(studentRequestDTO.carnet(), id)) {
            throw new BadRequestException(
                    "Ya hay un estudiante registrado con el carnet: " + studentRequestDTO.carnet());
        }

        // Los datos personales son de la persona: el cambio se ve en todos sus perfiles
        personService.updatePersonData(studentFind.getPerson(), studentRequestDTO);
        studentMapper.updateEntityFromDTO(studentRequestDTO, studentFind);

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
        Pageable pageable = DefaultSort.page(page, size);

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

        List<Student> students = studentRepository.findAll(filtros, DefaultSort.CREATION_ASC);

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
