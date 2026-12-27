package com.sistema.notas.service.core.impl;

import com.sistema.notas.utils.DefaultSort;

import java.time.LocalDate;
import java.util.List;

import com.sistema.notas.entity.InstitutionalPerson;
import com.sistema.notas.specifications.core.people.PersonSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sistema.notas.dto.core.teacher.TeacherFullResponseDTO;
import com.sistema.notas.dto.core.teacher.TeacherRequestDTO;
import com.sistema.notas.dto.core.teacher.TeacherRequestUpdateDTO;
import com.sistema.notas.dto.core.teacher.TeacherResponseDTO;
import com.sistema.notas.dto.core.teacher.TeacherResponseEditDTO;
import com.sistema.notas.dto.core.teacher.TeacherSimpleResponseDTO;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.core.Teacher;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.core.TeacherMapper;
import com.sistema.notas.respository.core.TeacherRepository;
import com.sistema.notas.service.core.TeacherService;
import com.sistema.notas.service.core.PersonService;
import com.sistema.notas.service.security.UserProvisioningService;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final PageMapper pageMapper;
    private final TeacherMapper teacherMapper;
    private final PersonService personService;
    private final UserProvisioningService userProvisioningService;
    

    // los trabajaremos despues
    @Override
    public void ChangeDegree(Integer newDegreeId) {
        throw new UnsupportedOperationException("Unimplemented method 'ChangeDegree'");
    }

    @Override
    public void RegisterInCourse(Integer courseId) {
        throw new UnsupportedOperationException("Unimplemented method 'RegisterInCourse'");
    }

    @Override
    public void EvaluateStudent(Integer studentId) {
        throw new UnsupportedOperationException("Unimplemented method 'EvaluateStudent'");
    }

    @Override
    @Transactional
    public TeacherResponseDTO save(TeacherRequestDTO teacher) {
        if (teacher.personId() != null && teacherRepository.existsByPersonId(teacher.personId())) {
            throw new BadRequestException("Esta persona ya tiene un perfil de docente en la institución.");
        }

        // Persona existente (personId) o nueva; valida correo, DUI y foto
        InstitutionalPerson person = personService.resolveForNewProfile(teacher.personId(), teacher);

        Teacher entity = teacherMapper.toEntity(teacher);
        entity.setPerson(person);

        Teacher saved = teacherRepository.save(entity);
        userProvisioningService.provisionUserForCurrentTenant(person.getEmail(), "TEACHER", saved.getId());
        return teacherMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public TeacherResponseDTO update(Integer id, TeacherRequestUpdateDTO teacher) {
        Teacher teacherFind = teacherRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No esixte ningun maestro con el id: " + id));

        // Los datos personales son de la persona: el cambio se ve en todos sus perfiles
        personService.updatePersonData(teacherFind.getPerson(), teacher);
        teacherMapper.updateEntityFromDTO(teacher, teacherFind);

        return teacherMapper.toResponseDTO(teacherFind);
    }

    @Override
    public void delete(Integer id) {
        Teacher teacherFind = teacherRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No esixte ningun maestro con el id: " + id));

        teacherRepository.delete(teacherFind);
        userProvisioningService.deactivateAccessForCurrentTenant(id, "TEACHER");
    }

    @Override
    public PaginateResponse<TeacherResponseDTO> obtenerTeacherPaginados(int page, int size, String search,
            LocalDate fromDate, LocalDate toDate) {
        Pageable pagable = DefaultSort.page(page, size);

        Specification<Teacher> filtros = Specification
                .where(PersonSpecification.<Teacher>searchContains(search))
                .and(CatalogoSpecification.<Teacher>createdBetween(fromDate, toDate));

        Page<Teacher> teachers = teacherRepository.findAll(filtros, pagable);

        return pageMapper.toPaginateResponse(
                teachers,
                teacherMapper::toResponseDTO);
    }

    @Override
    public List<TeacherSimpleResponseDTO> listartoSelect() {
         List<Teacher> teachers = teacherRepository.findAll(DefaultSort.CREATION_ASC);

        return teachers.stream()
                .map(tch -> new TeacherSimpleResponseDTO(
                    tch.getId(),
                    tch.getPerson().getId(),
                    tch.getfullName(), 
                    tch.getEmail(),
                    tch.getRoutePhoto(),
                    tch.getAge(),
                    tch.getDui()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherFullResponseDTO obtenerTeachear(Integer id) {
        Teacher teacherFind = teacherRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No esixte ningun maestro con el id: " + id));

        return teacherMapper.toFullResponse(teacherFind);
    }

    @Override
    public TeacherResponseEditDTO obtenerTeacherEdit(Integer id) {
        Teacher teacherFind = teacherRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No esixte ningun maestro con el id: " + id));

        return teacherMapper.toResponseEditDTO(teacherFind);
    }

}
