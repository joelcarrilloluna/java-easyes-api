package com.easyes.easyes_api.tenants.service;

import com.easyes.easyes_api.exception.ResourceNotFoundException;
import com.easyes.easyes_api.tenants.dto.TenantResponseDTO;
import com.easyes.easyes_api.tenants.mapper.TenantMapper;
import com.easyes.easyes_api.tenants.model.Tenant;
import com.easyes.easyes_api.tenants.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TenantServiceImpl implements TenantService{

    private final TenantRepository tenantRepository;
    private final TenantMapper tenantMapper;

    @Override

    @Transactional(readOnly = true)
    public TenantResponseDTO obtenerTenantById(Integer tenantId){
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant no encontrado con el id: "+tenantId));
                return  tenantMapper.toResponseDTO(tenant);
    }

}
