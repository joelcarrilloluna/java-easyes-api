package com.easyes.easyes_api.beneficiarios.mapper;

import com.easyes.easyes_api.beneficiarios.dto.BeneficiarioCreateDTO;
import com.easyes.easyes_api.beneficiarios.dto.BeneficiarioResponseDTO;
import com.easyes.easyes_api.beneficiarios.model.Beneficiario;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")

public interface BeneficiarioMapper {

    List<BeneficiarioResponseDTO> toResponseDTOList(List<Beneficiario> beneficiarios);
    Beneficiario toEntity(BeneficiarioCreateDTO dto);
    BeneficiarioResponseDTO toResponseDTO(Beneficiario entity);
}
