package com.easyes.easyes_api.tenants.service;

import com.easyes.easyes_api.tenants.dto.TenantResponseDTO;

import java.util.List;

public interface TenantService {
    TenantResponseDTO obtenerTenantById(Integer tenantId);
}
