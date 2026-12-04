package com.easyes.easyes_api.saldoinicial.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SaldoInicialCreateDTO(
        @NotNull(message = "El tenantId es obligatorio") Integer tenantId,
        @NotNull(message = "La fecha de corte es obligatoria") LocalDate fechaCorte,
        @NotNull(message = "El monto es obligatorio") BigDecimal monto,
        @Size(max = 255) String notas
) {}

