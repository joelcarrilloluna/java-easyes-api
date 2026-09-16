package com.easyes.easyes_api.transacciones.model;

import com.easyes.easyes_api.config.AuditableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transacciones")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Transaccion extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private  Integer tenantId;

    @Column(name = "categoria_id", nullable = false)
    private Integer categoriaId;

    @Column(name = "metodo_pago_id", nullable = false)
    private  Integer metodoPagoId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @Column(name = "fecha_transaccion", nullable = false)
    private LocalDate fechaTransaccion;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "beneficiario_id")
    private Long beneficiarioId;
}