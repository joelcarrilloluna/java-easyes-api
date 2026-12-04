package com.easyes.easyes_api.reportes.dto;

import com.easyes.easyes_api.comprobantes.dto.ComprobanteReporteDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record LineaEgresoDTO(
        LocalDate fecha,
        String concepto,
        BigDecimal monto,
        String proveedor,
        List<ComprobanteReporteDTO> comprobantes
) {}
