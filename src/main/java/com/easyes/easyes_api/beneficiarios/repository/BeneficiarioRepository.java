package com.easyes.easyes_api.beneficiarios.repository;

import com.easyes.easyes_api.beneficiarios.model.Beneficiario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BeneficiarioRepository extends JpaRepository<Beneficiario, Integer> {

    List<Beneficiario> findByTenantIdAndActiveTrue(Integer tenantId);

}
