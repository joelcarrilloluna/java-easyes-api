package com.easyes.easyes_api.usuarios.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
@JsonInclude(JsonInclude.Include.NON_NULL)
public record LoginResponseDTO(
        boolean requiereSeleccion,
        String token,
        String email,
        String nombre,
        String rol,
        Integer tenantId,
        List<OrganizacionDTO> organizaciones
) {
    public static LoginResponseDTO sesion(String token, String email, String nombre, String rol, Integer tenantId) {
        return new LoginResponseDTO(false, token, email, nombre, rol, tenantId, null);
    }

    public static LoginResponseDTO seleccion(List<OrganizacionDTO> organizaciones) {
        return new LoginResponseDTO(true, null, null, null, null, null, organizaciones);
    }
}
