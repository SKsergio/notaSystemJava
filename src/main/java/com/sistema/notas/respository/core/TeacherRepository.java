package com.sistema.notas.respository.core;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.sistema.notas.entity.core.Teacher;

public interface TeacherRepository extends JpaRepository<Teacher, Integer>, JpaSpecificationExecutor<Teacher> {
    // Una persona tiene a lo sumo un perfil activo de docente
    boolean existsByPersonId(Integer personId);

    Optional<Teacher> findByPersonId(Integer personId);
}
