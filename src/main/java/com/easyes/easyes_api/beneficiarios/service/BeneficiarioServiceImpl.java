package com.easyes.easyes_api.beneficiarios.service;

import com.easyes.easyes_api.beneficiarios.dto.BeneficiarioCreateDTO;
import com.easyes.easyes_api.beneficiarios.dto.BeneficiarioResponseDTO;
import com.easyes.easyes_api.beneficiarios.dto.BeneficiarioUpdateDTO;
import com.easyes.easyes_api.beneficiarios.mapper.BeneficiarioMapper;
import com.easyes.easyes_api.beneficiarios.model.Beneficiario;
import com.easyes.easyes_api.beneficiarios.repository.BeneficiarioRepository;
import com.easyes.easyes_api.exception.ResourceNotFoundException;
import com.easyes.easyes_api.transacciones.repository.TransaccionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor

public class BeneficiarioServiceImpl implements BeneficiarioService {

    private final BeneficiarioRepository beneficiarioRepository;
    private final BeneficiarioMapper beneficiarioMapper;
    private final TransaccionRepository transaccionRepository;

    @Override

    @Transactional(readOnly = true)
    public List<BeneficiarioResponseDTO> obtenerBeneficiariosActivosByTenantId(Integer tenantId) {
        var beneficiarios = beneficiarioRepository.findByTenantIdAndActiveTrue(tenantId);
        if (beneficiarios.isEmpty()){
            throw new ResourceNotFoundException("No se encontró el beneficiario para el tenant con id: "+tenantId);
        }
        return beneficiarioMapper.toResponseDTOList(beneficiarios);
    }

    @Override
    public BeneficiarioResponseDTO createBeneficiario(BeneficiarioCreateDTO dto) {
        Beneficiario beneficiarioEntity = beneficiarioMapper.toEntity(dto);
        Beneficiario savedBeneficiario = beneficiarioRepository.save(beneficiarioEntity);
        return beneficiarioMapper.toResponseDTO(savedBeneficiario);
    }

    @Override
    @Transactional(readOnly = true)
    public BeneficiarioResponseDTO obtenerPorId(Integer id){
        return beneficiarioRepository.findById(id)
                .map(beneficiarioMapper::toResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el beneficiario con el id: "+id));
    }

    @Override
    @Transactional
    public BeneficiarioResponseDTO actualizar(Integer id, BeneficiarioUpdateDTO dto) {
        //Buscar el beneficiario por id
        Beneficiario beneficiario = beneficiarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el beneficiario con el ID: "+ id));

        //Actualizar campos
        beneficiario.setTipo(dto.tipo());
        beneficiario.setNombre(dto.nombre());

        //  Guardar (JPA detecta que es una entidad existente y hace UPDATE)
        Beneficiario actualizado = beneficiarioRepository.save(beneficiario);

        //Retornar el DTO de la respuesta
        return new BeneficiarioResponseDTO(
                actualizado.getId(),
                actualizado.getTipo(),
                actualizado.getNombre(),
                actualizado.getActive()
        );
    }

    @Override
    @Transactional
    public void eliminar(Integer id){
        Beneficiario beneficiario = beneficiarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el beneficiario con el idx: "+id));

        boolean tieneTransacciones = transaccionRepository.existsByBeneficiarioId(Long.valueOf(id));

        if(tieneTransacciones) {
            //Tiene transacciones solo desactivar
            beneficiario.setActive(false);
            beneficiarioRepository.save(beneficiario);
        } else {
            //No tiene transacciones se puede borrar físicamente de manera segura
            beneficiarioRepository.deleteById(id);
        }
    }
}
