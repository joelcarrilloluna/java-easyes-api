package com.easyes.easyes_api.usuarios.dto;

public record LoginResponseDTO(

        String token,
        String email,
        String nombre,
        String rol,
        Integer tenantId
) {}
