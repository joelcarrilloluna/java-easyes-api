package com.easyes.easyes_api.transacciones.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransaccionResponseDTO(

        Long id,
        Integer tenantId,
        Integer categoriaId,
        String categoriaNombre,
        String categoriaTipo,
        Integer metodoPagoId,
        String metodoPagoNombre,
        BigDecimal monto,
        LocalDate fechaTransaccion,
        String descripcion,
        String nombreBeneficiario,
        Integer beneficiarioId
)
{}
