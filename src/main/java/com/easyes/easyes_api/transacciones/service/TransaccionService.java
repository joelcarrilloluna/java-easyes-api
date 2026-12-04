package com.easyes.easyes_api.transacciones.service;

import com.easyes.easyes_api.transacciones.dto.ResumenFinancieroDTO;
import com.easyes.easyes_api.transacciones.dto.TransaccionCreateDTO;
import com.easyes.easyes_api.transacciones.dto.TransaccionResponseDTO;
import com.easyes.easyes_api.transacciones.dto.TransaccionUpdateDTO;
import com.easyes.easyes_api.transacciones.model.Transaccion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransaccionService {

    TransaccionResponseDTO createTransaccion(TransaccionCreateDTO dto);
    List<TransaccionResponseDTO> obtenerTransaccionByTenant(Integer tenantId);
    Page<TransaccionResponseDTO> obtenerTransaccionByTenantPaginado(Integer tenantId, LocalDate desde, LocalDate hasta, Pageable pageable);
    BigDecimal obtenerBalance(Integer tenantId, LocalDate fechaInicial, LocalDate fechaFinal);
    ResumenFinancieroDTO obtenerResumenFinanciero(Integer tenantId, LocalDate fechaInicial, LocalDate fechaFinal);
    TransaccionResponseDTO obtenerPorId(Long id);
    TransaccionResponseDTO actualizar(Long id, TransaccionUpdateDTO dto);
    void eliminar(Long id);

}