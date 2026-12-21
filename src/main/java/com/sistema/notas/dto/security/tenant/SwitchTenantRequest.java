package com.sistema.notas.dto.security.tenant;

import jakarta.validation.constraints.NotNull;

/**
 * Cambio de perfil activo. Se identifica por la membresia (colegio + rol) y no solo por el colegio,
 * porque un usuario puede tener varios perfiles en el mismo colegio.
 */
public record SwitchTenantRequest(
    @NotNull(message = "El ID del perfil destino es obligatorio")
    Integer accessId
) {

}
