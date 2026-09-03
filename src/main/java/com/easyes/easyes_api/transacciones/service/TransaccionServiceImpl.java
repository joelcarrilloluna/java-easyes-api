package com.easyes.easyes_api.transacciones.service;

import com.easyes.easyes_api.exception.ResourceNotFoundException;
import com.easyes.easyes_api.transacciones.dto.*;
import com.easyes.easyes_api.transacciones.mapper.TransaccionMapper;
import com.easyes.easyes_api.transacciones.model.Transaccion;
import com.easyes.easyes_api.transacciones.repository.TransaccionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor

public class TransaccionServiceImpl implements TransaccionService{

    private final TransaccionRepository transaccionRepository;
    private final TransaccionMapper transaccionMapper;

    @Override
    @Transactional
    public TransaccionResponseDTO createTransaccion(TransaccionCreateDTO dto){
        Transaccion transaccionEntity = transaccionMapper.toEntity(dto);
        Transaccion savedTransaccion = transaccionRepository.save(transaccionEntity);
        return transaccionMapper.toResponseDTO(savedTransaccion);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransaccionResponseDTO> obtenerTransaccionByTenant(Integer tenantId){
        return transaccionRepository.findByTenantId(tenantId)
                .stream()
                .map(transaccionMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransaccionResponseDTO> obtenerTransaccionByTenantPaginado(
            Integer tenantId, Pageable pageable){
        return transaccionRepository.findByTenantIdWithDetails(tenantId, pageable)
                .map(transaccionMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal obtenerBalance(Integer tenantId, LocalDate fechaInicial, LocalDate fechaFinal){
        return transaccionRepository.obtenerBalanceTenant(tenantId, fechaInicial, fechaFinal);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenFinancieroDTO obtenerResumenFinanciero(
            Integer tenantId,
            LocalDate fechaInicial,
            LocalDate fechaFinal) {

        ResumenFinancieroProjection projection = transaccionRepository
                .obtenerResumenFinanciero(tenantId, fechaInicial, fechaFinal);

        return new ResumenFinancieroDTO(
                projection.getTotalIngresos(),
                projection.getTotalEgresos(),
                projection.getBalance()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public TransaccionResponseDTO obtenerPorId(Long id) {
        return transaccionRepository.findByIdwithDetails(id)
                .map(transaccionMapper::toResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Transaccion no encontrada con el id: "+ id));
    }

    @Override
    @Transactional
    public TransaccionResponseDTO actualizar(Long id, TransaccionUpdateDTO dto) {
        Transaccion transaccion = transaccionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transacción no encontrada con id: " + id
                ));

        transaccion.setCategoriaId(dto.categoriaId());
        transaccion.setMetodoPagoId(dto.metodoPagoId());
        transaccion.setMonto(dto.monto());
        transaccion.setFechaTransaccion(dto.fechaTransaccion());
        transaccion.setDescripcion(dto.descripcion());

        Transaccion actualizada = transaccionRepository.save(transaccion);
        return transaccionRepository.findByIdwithDetails(id)
                .map(transaccionMapper::toResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Transacción no encontrada con el id: "+id));
    }

    @Override
    @Transactional
    public void eliminar (Long id){
        if (!transaccionRepository.existsById(id)){
            throw new ResourceNotFoundException("Transaccion no encontrada con el id: "+id);
        }
        transaccionRepository.deleteById(id);
    }


    }


