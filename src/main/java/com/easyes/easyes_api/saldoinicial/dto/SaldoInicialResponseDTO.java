package com.easyes.easyes_api.saldoinicial.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SaldoInicialResponseDTO(
        Long id, Integer tenantId, LocalDate fechaCorte, BigDecimal monto, String notas
){}
