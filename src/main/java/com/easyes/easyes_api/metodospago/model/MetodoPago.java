package com.easyes.easyes_api.metodospago.model;

import com.easyes.easyes_api.config.AuditableEntity;
import jakarta.persistence.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Entity
@Table(name = "metodos_pago")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class MetodoPago extends AuditableEntity  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;

    @Column(name = "tenant_id", nullable = false)
    public Integer tenantId;

    @Column(nullable = false, columnDefinition = "TEXT")
    public String nombre;

    @Column(name = "isactive")
    public Boolean active;
}
