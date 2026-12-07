package com.easyes.easyes_api.transacciones.dto;

import java.math.BigDecimal;

public record ResumenMensualDTO(
        int anio,
        int mes,
        BigDecimal saldoAnterior,
        BigDecimal totalIngresos,
        BigDecimal totalEgresos,
        BigDecimal totalEnCaja
)
{}
