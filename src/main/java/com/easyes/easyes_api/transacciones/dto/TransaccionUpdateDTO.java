package com.easyes.easyes_api.transacciones.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.context.support.MessageSourceSupport;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransaccionUpdateDTO(
        @NotNull(message = "La categoría es obligatoria")
        Integer categoriaId,

        @NotNull(message = "El método de pago es obligatorio")
        Integer metodoPagoId,

        @NotNull(message = "El monto es obligatorio")
        @Positive(message = "El monto debe ser mayor a 0")
        BigDecimal monto,

        @NotNull(message = "La fecha es obligatoria")
        LocalDate fechaTransaccion,

        @Size(max = 255, message = "La descripción solo puede tener 255 caracteres")
        String descripcion,

        Long beneficiarioId
) {
}
