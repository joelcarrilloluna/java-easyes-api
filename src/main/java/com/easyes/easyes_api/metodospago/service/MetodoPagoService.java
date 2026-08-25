package com.easyes.easyes_api.metodospago.service;

import com.easyes.easyes_api.metodospago.dto.MetodoPagoResponseDTO;

import java.util.List;

public interface MetodoPagoService {
    List<MetodoPagoResponseDTO> obtenerMetodosPagoByTenantId(Integer tenantId);
}
