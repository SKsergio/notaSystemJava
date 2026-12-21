package com.sistema.notas.service.core;

import java.util.List;

import com.sistema.notas.dto.core.people.PersonDataDTO;
import com.sistema.notas.dto.core.people.PersonSearchResponseDTO;
import com.sistema.notas.entity.InstitutionalPerson;

/**
 * Datos personales de las personas del colegio, compartidos por todos sus perfiles.
 */
public interface PersonService {

    /**
     * Persona para un perfil nuevo. Con personId usa esa persona del colegio y actualiza sus datos con los recibidos;
     * sin personId crea una persona nueva (la foto es obligatoria). Nunca une personas por su cuenta: si el correo o
     * el DUI ya pertenecen a otra persona, rechaza la peticion.
     */
    InstitutionalPerson resolveForNewProfile(Integer personId, PersonDataDTO data);

    /** Actualiza los datos de la persona; el cambio se ve en todos sus perfiles. */
    void updatePersonData(InstitutionalPerson person, PersonDataDTO data);

    /** Busca personas del colegio por DUI y/o correo, para agregarles otro perfil. */
    List<PersonSearchResponseDTO> search(String dui, String email);
}
