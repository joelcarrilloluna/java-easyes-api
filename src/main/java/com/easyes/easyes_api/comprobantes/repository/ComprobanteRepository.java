package com.easyes.easyes_api.comprobantes.repository;

import com.easyes.easyes_api.comprobantes.model.Comprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ComprobanteRepository extends JpaRepository<Comprobante, Long> {

        List<Comprobante> findByTransaccionId(Long transaccion);

        @Query(""" 
               SELECT c FROM Comprobante c
               WHERE c.transaccionId IN :ids
               ORDER BY c.transaccionId ASC, c.id ASC 
               """)
        List<Comprobante> findByTransaccionIdIn(@Param("ids") Collection<Long> ids);
}
