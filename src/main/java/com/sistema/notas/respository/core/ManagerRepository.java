package com.sistema.notas.respository.core;

import com.sistema.notas.entity.core.Manager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ManagerRepository extends JpaRepository<Manager, Integer>, JpaSpecificationExecutor<Manager> {
    // Una persona tiene a lo sumo un perfil activo de encargado
    boolean existsByPersonId(Integer personId);

    Optional<Manager> findByPersonId(Integer personId);

    @Query("SELECT m FROM Manager m " +
            "JOIN FETCH m.person " +
            "LEFT JOIN FETCH m.studentRelations sr " +
            "LEFT JOIN FETCH sr.student " +
            "WHERE m.id = :id AND m.active = true")
    Optional<Manager> findManagerWithStudentsById(@Param("id") Integer id);
}
