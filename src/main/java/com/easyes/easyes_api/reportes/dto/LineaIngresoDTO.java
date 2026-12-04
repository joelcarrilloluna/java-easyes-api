package com.easyes.easyes_api.reportes.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LineaIngresoDTO(
        LocalDate fecha,
        String concepto,
        BigDecimal monto
) {}
