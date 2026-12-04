package com.easyes.easyes_api.reportes.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public record ReporteDTO(
        Integer tenantId,
        YearMonth desde,
        YearMonth hasta,
        List<ReporteMesDTO> meses,
        BigDecimal saldoAnteriorPeriodo,
        BigDecimal totalIngresosPeriodo,
        BigDecimal totalEgresosPeriodo,
        BigDecimal totalEnCajaPeriodo,
        List<GastoCategoriaDTO> gastosPorCategoria,
        List<LineaDirectivaDTO> totalesDirectivasPeriodo,
        Map<String, String> graficas
) {}


