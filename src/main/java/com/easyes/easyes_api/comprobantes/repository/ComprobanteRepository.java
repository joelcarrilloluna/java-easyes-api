package com.easyes.easyes_api.comprobantes.repository;

import com.easyes.easyes_api.comprobantes.model.Comprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComprobanteRepository extends JpaRepository<Comprobante, Long> {

        List<Comprobante> findByTransaccionId(Long transaccion);
}
