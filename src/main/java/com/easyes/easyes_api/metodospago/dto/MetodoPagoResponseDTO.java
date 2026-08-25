package com.easyes.easyes_api.metodospago.dto;

public record MetodoPagoResponseDTO (
        Integer id,
        Integer tenantId,
        String nombre,
        Boolean active
){}
