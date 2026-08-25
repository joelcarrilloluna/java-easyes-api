package com.easyes.easyes_api.tenants.model;

import com.easyes.easyes_api.config.AuditableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "tenants")
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Tenant  {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name="nombre", nullable = false)
    private String nombre;

    @Column(name = "tax_id")
    private String tax_id;



}
