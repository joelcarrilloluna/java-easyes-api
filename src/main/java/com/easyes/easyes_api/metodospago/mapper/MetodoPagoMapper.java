package com.easyes.easyes_api.metodospago.mapper;

import com.easyes.easyes_api.metodospago.dto.MetodoPagoResponseDTO;
import com.easyes.easyes_api.metodospago.model.MetodoPago;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MetodoPagoMapper {

    MetodoPagoResponseDTO toResponseDTO(MetodoPago metodoPago);
    List<MetodoPagoResponseDTO> toResponseDTOList(List<MetodoPago> metodoPagos);
}
