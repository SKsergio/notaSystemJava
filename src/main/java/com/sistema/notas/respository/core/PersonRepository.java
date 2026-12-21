package com.sistema.notas.respository.core;

import java.util.List;

import com.sistema.notas.entity.InstitutionalPerson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Personas del colegio actual. Todas las consultas quedan filtradas por tenant (@TenantId), asi que el correo y el
 * DUI se validan solo dentro del colegio.
 */
@Repository
public interface PersonRepository extends JpaRepository<InstitutionalPerson, Integer> {
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Integer id);
    boolean existsByDui(String dui);
    boolean existsByDuiAndIdNot(String dui, Integer id);

    // Busqueda de una persona ya registrada, para agregarle otro perfil
    List<InstitutionalPerson> findByDui(String dui);
    List<InstitutionalPerson> findByEmailIgnoreCase(String email);
}
