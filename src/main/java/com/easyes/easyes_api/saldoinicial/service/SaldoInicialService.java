package com.easyes.easyes_api.saldoinicial.service;

import com.easyes.easyes_api.exception.BusinessExcepction;
import com.easyes.easyes_api.saldoinicial.dto.SaldoInicialCreateDTO;
import com.easyes.easyes_api.saldoinicial.dto.SaldoInicialResponseDTO;
import com.easyes.easyes_api.saldoinicial.model.SaldoInicial;
import com.easyes.easyes_api.saldoinicial.repository.SaldoInicialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor

public class SaldoInicialService {

    private final SaldoInicialRepository repository;

    @Transactional
    public SaldoInicialResponseDTO crear(SaldoInicialCreateDTO dto) {
        if(repository.existsByTenantIdAndFechaCorte(dto.tenantId(), dto.fechaCorte())) {
            throw new BusinessExcepction("Ya existe un saldo inicial para esa fecha de corte");
        }

        SaldoInicial s = new SaldoInicial();
        s.setTenantId(dto.tenantId());
        s.setFechaCorte(dto.fechaCorte());
        s.setMonto(dto.monto());
        s.setNotas(dto.notas());

        return toDTO(repository.save(s));
    }

    @Transactional(readOnly = true)
    public List<SaldoInicialResponseDTO> listar(Integer tenantId){
        return repository.findByTenantIdOrderByFechaCorteAsc(tenantId)
                .stream().map(this::toDTO).toList();
    }

    private SaldoInicialResponseDTO toDTO(SaldoInicial s) {
        return new SaldoInicialResponseDTO(
                s.getId(), s.getTenantId(), s.getFechaCorte(), s.getMonto(), s.getNotas()
        );
    }
}
