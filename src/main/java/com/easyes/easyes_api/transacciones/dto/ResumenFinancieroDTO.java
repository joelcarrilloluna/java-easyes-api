package com.easyes.easyes_api.transacciones.dto;

import java.math.BigDecimal;

public record ResumenFinancieroDTO(
        BigDecimal totalIngresos,
        BigDecimal totalEgresos,
        BigDecimal balance
) {}
