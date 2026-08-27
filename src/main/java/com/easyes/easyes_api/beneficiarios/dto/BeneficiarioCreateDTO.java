package com.easyes.easyes_api.beneficiarios.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BeneficiarioCreateDTO(

        @NotNull(message = "El ID del tenant es oblitatorio")
        Integer tenantId,

        @NotNull(message = "El tipo de beneficiario es obligatorio")
        String tipo,

        @NotNull(message = "El nombre del beneficiario es obligatorio")
        @Size(max = 255, message = "El nombre del beneficiario solo puede tener 255 caracteres")
        String nombre
) {
}
