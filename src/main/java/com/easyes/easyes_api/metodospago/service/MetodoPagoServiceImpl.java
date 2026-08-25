package com.easyes.easyes_api.metodospago.service;

import com.easyes.easyes_api.exception.ResourceNotFoundException;
import com.easyes.easyes_api.metodospago.dto.MetodoPagoResponseDTO;
import com.easyes.easyes_api.metodospago.mapper.MetodoPagoMapper;
import com.easyes.easyes_api.metodospago.repository.MetodoPagoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MetodoPagoServiceImpl implements MetodoPagoService{

        public final MetodoPagoRepository metodoPagoRepository;
        public final MetodoPagoMapper metodoPagoMapper;

        @Override
        @Transactional(readOnly = true)
        public List<MetodoPagoResponseDTO> obtenerMetodosPagoByTenantId(Integer tenantId){
            var metodoPagos = metodoPagoRepository.findByTenantIdAndActiveTrue(tenantId);

            if(metodoPagos.isEmpty()){
                throw new ResourceNotFoundException("No se encontraron métodos de pago registrados para el tenant: "+tenantId);
            }

            return metodoPagoMapper.toResponseDTOList(metodoPagos);
        }
}
