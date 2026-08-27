package com.easyes.easyes_api.beneficiarios.dto;

public record BeneficiarioResponseDTO(
        Integer id,
        String tipo,
        String nombre,
        Boolean active
) {}
