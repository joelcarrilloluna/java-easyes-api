package com.easyes.easyes_api.reportes.dto;

import java.math.BigDecimal;

public record GastoCategoriaDTO(
        String categoria,
        BigDecimal monto,
        BigDecimal porcentaje
) {}
