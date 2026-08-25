package com.easyes.easyes_api.categorias.dto;

import com.easyes.easyes_api.categorias.model.TipoTransaccion;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoriaUpdateDTO(

        @NotNull(message = "El nombre es obligatorio")
        String nombre,

        @NotNull(message = "El tipo es obligatorio")
        TipoTransaccion tipoTransaccion,

        @NotNull(message = "La descripción es obligatoria")
        @Size(max = 255, message = "La descripción solo puede tener 255 caracteres")
        String descripcion

) {
}
