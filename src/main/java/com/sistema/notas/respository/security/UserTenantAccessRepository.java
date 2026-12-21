package com.sistema.notas.respository.security;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sistema.notas.dto.security.tenant.UserTenantSummaryDTO;
import com.sistema.notas.entity.security.UserTenantAccess;

public interface UserTenantAccessRepository extends JpaRepository<UserTenantAccess, Integer> {
    // Membresias activas del usuario en colegios activos, la mas antigua primero (login y selector de perfiles)
    @Query("""
                SELECT uta
                FROM UserTenantAccess uta
                JOIN FETCH uta.tenant t
                JOIN FETCH uta.role
                WHERE uta.user.id = :userId
                  AND t.active = true
                ORDER BY uta.createdAt ASC, uta.id ASC
            """)
    List<UserTenantAccess> findActiveByUserId(@Param("userId") Integer userId);

    // Una membresia concreta, solo si pertenece al usuario y su colegio sigue activo (switch-tenant)
    @Query("""
                SELECT uta
                FROM UserTenantAccess uta
                JOIN FETCH uta.user
                JOIN FETCH uta.tenant t
                JOIN FETCH uta.role
                WHERE uta.id = :accessId
                  AND uta.user.id = :userId
                  AND t.active = true
            """)
    Optional<UserTenantAccess> findActiveByIdAndUserId(
            @Param("accessId") Integer accessId,
            @Param("userId") Integer userId);

    // Un perfil concreto (usuario + colegio + rol). Un usuario puede tener varios perfiles en el mismo colegio,
    // asi que buscar solo por usuario + colegio no identifica una unica membresia.
    @Query("""
                SELECT uta
                FROM UserTenantAccess uta
                JOIN FETCH uta.user
                JOIN FETCH uta.role r
                JOIN FETCH uta.tenant
                WHERE uta.user.id = :userId
                  AND uta.tenant.id = :tenantId
                  AND r.name = :roleName
            """)
    Optional<UserTenantAccess> findByUserIdAndTenantIdAndRoleName(
            @Param("userId") Integer userId,
            @Param("tenantId") Integer tenantId,
            @Param("roleName") String roleName);

    Optional<UserTenantAccess> findByInstitutionalPersonIdAndTenantIdAndRoleName(
            Integer institutionalPersonId, Integer tenantId, String roleName);

    @Query("""
                SELECT new com.sistema.notas.dto.security.tenant.UserTenantSummaryDTO(
                    uta.id,
                    t.id,
                    t.name,
                    uta.role.name
                )
                FROM UserTenantAccess uta
                JOIN uta.tenant t
                WHERE uta.user.id = :userId
                  AND t.active = true
                ORDER BY uta.createdAt ASC, uta.id ASC
            """)
    List<UserTenantSummaryDTO> findTenantsByUserId(@Param("userId") Integer userId);
}
