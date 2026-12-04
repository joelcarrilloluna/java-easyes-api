package com.easyes.easyes_api.reportes.dto;

import java.math.BigDecimal;
import java.util.List;

public record ReporteMesDTO(
        int anio,
        int mes,
        String nombreMes,
        BigDecimal saldoAnterior,
        List<LineaIngresoDTO> ofrendasGenerales,
        BigDecimal totalOfrendasGenerales,
        List<LineaDirectivaDTO> ofrendasDirectivas,
        BigDecimal totalOfrendasDirectivas,
        List<LineaIngresoDTO> miscelaneas,
        BigDecimal totalMiscelaneas,
        List<LineaEgresoDTO> salidas,
        BigDecimal totalIngresos,
        BigDecimal totalEgresos,
        BigDecimal totalEnCaja
) {}
