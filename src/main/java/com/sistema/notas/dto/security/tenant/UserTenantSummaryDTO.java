package com.sistema.notas.dto.security.tenant;

/**
 * Una membresia del usuario: colegio + rol. El accessId es el que se envia a /api/auth/switch-tenant.
 */
public record UserTenantSummaryDTO(
    Integer accessId,
    Integer tenantId,
    String tenantName,
    String roleName // Ej: "TEACHER", "MANAGER"
    ) {

}
