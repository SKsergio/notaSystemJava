package com.sistema.notas.service.core.impl;

import com.sistema.notas.utils.DefaultSort;

import com.sistema.notas.dto.core.managers.*;
import com.sistema.notas.dto.generics.PaginateResponse;
import com.sistema.notas.entity.core.Manager;
import com.sistema.notas.specifications.catalogue.CatalogoSpecification;
import com.sistema.notas.specifications.core.people.PersonSpecification;
import org.springframework.data.domain.Page;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.mapper.PageMapper;
import com.sistema.notas.mapper.core.ManagerMapper;
import com.sistema.notas.respository.core.ManagerRepository;
import com.sistema.notas.entity.InstitutionalPerson;
import com.sistema.notas.service.core.ManagerService;
import com.sistema.notas.service.core.PersonService;
import com.sistema.notas.service.security.UserProvisioningService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ManagerServiceImpl implements ManagerService {
    //INYECCION DE DEPENDENCIAS
    private final ManagerRepository managerRepository;
    private final PageMapper pageMapper;
    private final ManagerMapper managerMapper;
    private final PersonService personService;
    //servoicio de seguridad
    private final UserProvisioningService userProvisioningService;


    @Override
    @Transactional
    public ManagerResponseDTO save(ManagerRequestDTO manager) {
        if (manager.personId() != null && managerRepository.existsByPersonId(manager.personId())) {
            throw new BadRequestException("Esta persona ya tiene un perfil de encargado en la institución.");
        }

        // Persona existente (personId) o nueva; valida correo, DUI y foto
        InstitutionalPerson person = personService.resolveForNewProfile(manager.personId(), manager);

        Manager entity = managerMapper.toEntity(manager);
        entity.setPerson(person);

        Manager saved = managerRepository.save(entity);

        //crear el usuario global (o reutilizarlo) y agregarle el perfil de encargado
        userProvisioningService.provisionUserForCurrentTenant(person.getEmail(), "MANAGER", saved.getId());
        return managerMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ManagerResponseDTO update(Integer id, ManagerRequestUpdateDTO manager) {
        Manager managerFind = managerRepository.findById(id).orElseThrow(
                ()->new BadRequestException("No ecxiste ningun encargado con el id: " + id)
        );

        // Los datos personales son de la persona: el cambio se ve en todos sus perfiles
        personService.updatePersonData(managerFind.getPerson(), manager);
        managerMapper.updateEntityFromDTO(manager, managerFind);

        return managerMapper.toResponseDTO(managerFind);

    }

    @Override
    public void delete(Integer id) {
        Manager managerFind = managerRepository.findById(id).orElseThrow(
                ()->new BadRequestException("No ecxiste ningun encargado con el id: " + id)
        );

        managerRepository.delete(managerFind);
        userProvisioningService.deactivateAccessForCurrentTenant(id, "MANAGER");
    }

    @Override
    public PaginateResponse<ManagerResponseDTO> obtenerManagerPaginados(int page, int size, String search, LocalDate fromDate, LocalDate toDate) {
        Pageable pagable = DefaultSort.page(page, size);

        Specification<Manager> filtros = Specification
                .where(PersonSpecification.<Manager>searchContains(search))
                .and(CatalogoSpecification.<Manager>createdBetween(fromDate, toDate));

        Page<Manager> managers = managerRepository.findAll(filtros, pagable);

        return pageMapper.toPaginateResponse(
                managers,
                managerMapper::toResponseDTO);
    }

    @Override
    public List<ManagerSimpleResponseDTO> listartoSelect(String search) {
        Specification<Manager> filtros = Specification
                .where(PersonSpecification.searchContains(search));

        List<Manager>  managers= managerRepository.findAll(filtros, DefaultSort.CREATION_ASC);

        return managers.stream().
                map(managerMapper::toSimpleResponseDTO).
                toList();
    }

    @Override
    public ManagerFullResponseDTO obtenerManager(Integer id) {
        Manager managerFind = managerRepository.findManagerWithStudentsById(id).orElseThrow(
                () -> new BadRequestException("No se encontró el encargado con id: " + id));

        return managerMapper.toFullResponse(managerFind);

    }

    @Override
    public ManagerResponseEditDTO obtenerManagertoEdit(Integer id) {
        Manager managerFind = managerRepository.findById(id).orElseThrow(
                () -> new BadRequestException("No se encontró el encargado con id: " + id));

        return managerMapper.toResponseEditDTO(managerFind);
    }
}
