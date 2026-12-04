package com.easyes.easyes_api.reportes.dto;

import com.easyes.easyes_api.categorias.model.GrupoReporte;
import com.easyes.easyes_api.categorias.model.TipoTransaccion;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface MovimientoReporteProjection {

    Long getId();
    LocalDate getFecha();
    String getDescripcion();
    BigDecimal getMonto();
    String getCategoriaNombre();
    TipoTransaccion getTipo();
    GrupoReporte getGrupoReporte();
    String getBeneficiarioNombre();
}
