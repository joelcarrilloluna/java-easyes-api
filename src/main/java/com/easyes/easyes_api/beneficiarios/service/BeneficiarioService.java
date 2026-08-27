package com.easyes.easyes_api.beneficiarios.service;

import java.util.List;

import com.easyes.easyes_api.beneficiarios.dto.BeneficiarioCreateDTO;
import com.easyes.easyes_api.beneficiarios.dto.BeneficiarioResponseDTO;
import com.easyes.easyes_api.beneficiarios.dto.BeneficiarioUpdateDTO;

public interface BeneficiarioService {

    List<BeneficiarioResponseDTO> obtenerBeneficiariosActivosByTenantId(Integer tenantId);
    BeneficiarioResponseDTO createBeneficiario(BeneficiarioCreateDTO dto);
    BeneficiarioResponseDTO obtenerPorId(Integer id);
    BeneficiarioResponseDTO actualizar(Integer id, BeneficiarioUpdateDTO dto);
    void eliminar(Integer id);
}
