package com.easyes.easyes_api.transacciones.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface TransaccionProjection {

    Long getId();
    Integer getTenantId();
    Integer getCategoriaId();
    String  getCategoriaNombre();
    String getCategoriaTipo();
    String  getMetodoPagoNombre();
    Integer getMetodoPagoId();
    BigDecimal getMonto();
    LocalDate getFechaTransaccion();
    String getDescripcion();
    String getNombreBeneficiario();
    Integer getBeneficiarioId();
}
