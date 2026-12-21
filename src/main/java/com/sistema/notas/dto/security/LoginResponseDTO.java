package com.sistema.notas.dto.security;

import java.util.List;

import com.sistema.notas.dto.security.tenant.UserTenantSummaryDTO;

/**
 * Respuesta de un login exitoso. Nunca incluye el password hash.
 * currentAccess es el perfil con el que se emitio el token (null para un superadmin sin colegio)
 * y accesses son todos los perfiles del usuario, para el selector del frontend.
 */
public record LoginResponseDTO(
        String token,
        String tokenType,
        long expiresInMs,
        UserResponseDTO user,
        boolean firstLogin,
        UserTenantSummaryDTO currentAccess,
        List<UserTenantSummaryDTO> accesses
) {
}
