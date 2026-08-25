package com.easyes.easyes_api.categorias.dto;

import com.easyes.easyes_api.categorias.model.TipoTransaccion;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CategoriaCreateDTO(

        @NotNull(message = "El ID del tenant es obligatorio")
        Integer tenantId,

        @NotNull(message = "El nombre de la categoría no puede estar vacío")
        String nombre,

        @NotNull(message = "El tipo de categoría es obligatorio")
        TipoTransaccion tipoTransaccion,

        @Size(max = 255, message = "La descripción solo puede tener 255 caracteres")
        String descripcion

) {
}
