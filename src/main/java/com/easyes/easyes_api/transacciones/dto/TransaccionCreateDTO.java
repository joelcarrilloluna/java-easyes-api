package com.easyes.easyes_api.transacciones.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransaccionCreateDTO(
        @NotNull(message = "El ID del tenant es obligatorio")
        Integer tenantId,

        @NotNull(message = "La cateogoría es obligatoria")
        Integer categoriaId,

        @NotNull(message = "El método de pago es obligatorio")
        Integer metodoPagoId,

        @NotNull(message = "El monto es obligatorio")
        @Positive(message = "El monto debe ser mayor a 0")
        BigDecimal monto,

        @NotNull(message = "La fecha de la transacción es obligatora")
        LocalDate fechaTransaccion,

        @Size(max = 255, message = "La descripción solo puede tener 255 caracteres")
        String descripcion

        ) {}
