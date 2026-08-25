package com.easyes.easyes_api.metodospago.repository;

import com.easyes.easyes_api.metodospago.model.MetodoPago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MetodoPagoRepository extends JpaRepository<MetodoPago, Integer> {

    List<MetodoPago> findByTenantIdAndActiveTrue(Integer tenantId);
}
