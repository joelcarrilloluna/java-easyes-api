package com.easyes.easyes_api.transacciones.dto;

import java.math.BigDecimal;

public interface ResumenFinancieroProjection {
    BigDecimal getTotalIngresos();
    BigDecimal getTotalEgresos();
    BigDecimal getBalance();
}
