package com.easyes.easyes_api.categorias.dto;

import com.easyes.easyes_api.categorias.model.TipoTransaccion;

public record CategoriaResponseDTO(
    Integer id,
    String nombre,
    TipoTransaccion tipoTransaccion,
    String descripcion,
    Boolean active
) {}
