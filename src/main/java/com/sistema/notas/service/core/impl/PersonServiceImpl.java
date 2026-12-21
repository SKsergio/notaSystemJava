package com.sistema.notas.service.core.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.sistema.notas.dto.core.people.PersonDataDTO;
import com.sistema.notas.dto.core.people.PersonSearchResponseDTO;
import com.sistema.notas.entity.InstitutionalPerson;
import com.sistema.notas.entity.core.Manager;
import com.sistema.notas.entity.core.Student;
import com.sistema.notas.entity.core.Teacher;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.respository.core.ManagerRepository;
import com.sistema.notas.respository.core.PersonRepository;
import com.sistema.notas.respository.core.StudentRepository;
import com.sistema.notas.respository.core.TeacherRepository;
import com.sistema.notas.service.core.PersonService;
import com.sistema.notas.service.fileStorage.FileStorageService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PersonServiceImpl implements PersonService {

    private final PersonRepository personRepository;
    private final TeacherRepository teacherRepository;
    private final ManagerRepository managerRepository;
    private final StudentRepository studentRepository;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public InstitutionalPerson resolveForNewProfile(Integer personId, PersonDataDTO data) {
        if (personId != null) {
            InstitutionalPerson person = personRepository.findById(personId).orElseThrow(
                    () -> new ResourceNotFoundException("No existe ninguna persona con el id: " + personId));
            updatePersonData(person, data);
            return person;
        }

        validateUniqueData(data, null);

        if (!hasPhoto(data.photo())) {
            throw new BadRequestException("La foto es obligatoria");
        }

        InstitutionalPerson person = new InstitutionalPerson();
        applyData(data, person);
        person.setRoutePhoto(fileStorageService.storeFile(data.photo()));
        return personRepository.save(person);
    }

    @Override
    @Transactional
    public void updatePersonData(InstitutionalPerson person, PersonDataDTO data) {
        validateUniqueData(data, person.getId());
        applyData(data, person);

        if (hasPhoto(data.photo())) {
            String oldPhoto = person.getRoutePhoto();
            person.setRoutePhoto(fileStorageService.storeFile(data.photo()));

            if (oldPhoto != null && !oldPhoto.isEmpty()) {
                fileStorageService.delteFile(oldPhoto);
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonSearchResponseDTO> search(String dui, String email) {
        boolean byDui = dui != null && !dui.isBlank();
        boolean byEmail = email != null && !email.isBlank();

        if (!byDui && !byEmail) {
            throw new BadRequestException("Indica el DUI o el correo de la persona a buscar.");
        }

        // Une los resultados de ambos criterios sin repetir personas
        Map<Integer, InstitutionalPerson> found = new LinkedHashMap<>();
        if (byDui) {
            personRepository.findByDui(dui.trim()).forEach(p -> found.putIfAbsent(p.getId(), p));
        }
        if (byEmail) {
            personRepository.findByEmailIgnoreCase(email.trim()).forEach(p -> found.putIfAbsent(p.getId(), p));
        }

        return found.values().stream().map(this::toSearchResponse).toList();
    }

    /**
     * El correo y el DUI identifican a una sola persona dentro del colegio. excludePersonId es la persona que se
     * esta editando (null al crear una nueva).
     */
    private void validateUniqueData(PersonDataDTO data, Integer excludePersonId) {
        String email = data.email();
        if (email != null && !email.isBlank()) {
            boolean taken = excludePersonId == null
                    ? personRepository.existsByEmail(email)
                    : personRepository.existsByEmailAndIdNot(email, excludePersonId);
            if (taken) {
                throw new BadRequestException(excludePersonId == null
                        ? "Ya hay una persona registrada en la institución con el correo: " + email
                                + ". Si es la misma persona, búscala y agrégale este perfil."
                        : "El correo " + email + " ya está siendo usado por otra persona de la institución.");
            }
        }

        String dui = data.dui();
        if (dui != null && !dui.isBlank()) {
            boolean taken = excludePersonId == null
                    ? personRepository.existsByDui(dui)
                    : personRepository.existsByDuiAndIdNot(dui, excludePersonId);
            if (taken) {
                throw new BadRequestException(excludePersonId == null
                        ? "Ya hay una persona registrada en la institución con el DUI: " + dui
                                + ". Si es la misma persona, búscala y agrégale este perfil."
                        : "El DUI " + dui + " ya está siendo usado por otra persona de la institución.");
            }
        }
    }

    // Solo copia los valores recibidos: un campo que un perfil no envia (p. ej. el DUI desde estudiantes) no borra
    // el dato que otro perfil ya registro para la persona.
    private void applyData(PersonDataDTO data, InstitutionalPerson person) {
        setIfPresent(data.firstName(), person::setFirstName);
        setIfPresent(data.secondName(), person::setSecondName);
        setIfPresent(data.firstLastName(), person::setFirstLastName);
        setIfPresent(data.secondLastName(), person::setSecondLastName);
        setIfPresent(data.address(), person::setAddress);
        setIfPresent(data.phoneNumber(), person::setPhoneNumber);
        setIfPresent(data.email(), person::setEmail);
        setIfPresent(data.gender(), person::setGender);
        setIfPresent(data.birthDate(), person::setBirthDate);
        setIfPresent(data.dui(), person::setDui);
    }

    private static <T> void setIfPresent(T value, Consumer<T> setter) {
        if (value != null) {
            setter.accept(value);
        }
    }

    private static boolean hasPhoto(MultipartFile photo) {
        return photo != null && !photo.isEmpty();
    }

    private PersonSearchResponseDTO toSearchResponse(InstitutionalPerson person) {
        Integer personId = person.getId();
        return new PersonSearchResponseDTO(
                personId,
                person.getfullName(),
                person.getFirstName(),
                person.getSecondName(),
                person.getFirstLastName(),
                person.getSecondLastName(),
                person.getDui(),
                person.getEmail(),
                person.getPhoneNumber(),
                person.getAddress(),
                person.getGender(),
                person.getBirthDate(),
                person.getRoutePhoto() == null || person.getRoutePhoto().isEmpty()
                        ? null
                        : "/photos/" + person.getRoutePhoto(),
                teacherRepository.findByPersonId(personId).map(Teacher::getId).orElse(null),
                managerRepository.findByPersonId(personId).map(Manager::getId).orElse(null),
                studentRepository.findByPersonId(personId).map(Student::getId).orElse(null));
    }
}
