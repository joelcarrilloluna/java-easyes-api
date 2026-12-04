package com.easyes.easyes_api.saldoinicial.repository;

import com.easyes.easyes_api.saldoinicial.model.SaldoInicial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SaldoInicialRepository extends JpaRepository<SaldoInicial, Long> {

    boolean existsByTenantIdAndFechaCorte(Integer tenantId, LocalDate fechaCorte);

    List<SaldoInicial> findByTenantIdOrderByFechaCorteAsc(Integer tenantId);

    // El saldo vigente para una fecha: el más reciente cuya fecha_corte <= fecha
    Optional<SaldoInicial> findFirstByTenantIdAndFechaCorteLessThanEqualOrderByFechaCorteDesc(Integer tenantId, LocalDate fecha);
}
