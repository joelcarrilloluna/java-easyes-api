package com.easyes.easyes_api.categorias.model;

import com.easyes.easyes_api.config.AuditableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "categorias")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Categoria extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "tenant_id", nullable = false)
    private  Integer tenantId;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "tipo", nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoTransaccion tipoTransaccion;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "isactive")
    private Boolean active = true;

    @Column(name = "grupo_reporte")
    @Enumerated(EnumType.STRING)
    private GrupoReporte grupoReporte;

}
