package com.easyes.easyes_api.reportes.dto;

import java.math.BigDecimal;

public record LineaDirectivaDTO(
        String concepto,
        BigDecimal monto
) {}
