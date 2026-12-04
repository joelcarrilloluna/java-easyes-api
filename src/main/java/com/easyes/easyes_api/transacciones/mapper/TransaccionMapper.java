package com.easyes.easyes_api.transacciones.mapper;

import com.easyes.easyes_api.transacciones.dto.TransaccionCreateDTO;
import com.easyes.easyes_api.transacciones.dto.TransaccionProjection;
import com.easyes.easyes_api.transacciones.dto.TransaccionResponseDTO;
import com.easyes.easyes_api.transacciones.model.Transaccion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransaccionMapper {

    Transaccion toEntity(TransaccionCreateDTO dto);

    @Mapping(source = "categoriaNombre", target = "categoriaNombre")
    @Mapping(source = "categoriaTipo", target = "categoriaTipo")
    @Mapping(source = "metodoPagoNombre", target = "metodoPagoNombre")
    @Mapping(source = "nombreBeneficiario", target = "nombreBeneficiario")
    TransaccionResponseDTO toResponseDTO(TransaccionProjection projection);

    TransaccionResponseDTO toResponseDTO(Transaccion entity);
}
