package com.sistema.notas.respository.core;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.sistema.notas.entity.core.Student;

public interface StudentRepository extends JpaRepository<Student, Integer>, JpaSpecificationExecutor<Student> {
    // El correo es de la persona: se valida en PersonRepository

    boolean existsByCarnet(String carnet);

    boolean existsByCarnetAndIdNot(String carnet, Integer id);

    // Una persona tiene a lo sumo un perfil activo de estudiante
    boolean existsByPersonId(Integer personId);

    Optional<Student> findByPersonId(Integer personId);
}
