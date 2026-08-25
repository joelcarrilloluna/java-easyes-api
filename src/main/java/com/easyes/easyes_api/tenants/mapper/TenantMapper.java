package com.easyes.easyes_api.tenants.mapper;

import com.easyes.easyes_api.tenants.dto.TenantResponseDTO;
import com.easyes.easyes_api.tenants.model.Tenant;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper (componentModel = "spring")
public interface TenantMapper {

    TenantResponseDTO toResponseDTO(Tenant tenant);
    List<TenantResponseDTO> toResponseDTOList(List<Tenant> tenants);

}
