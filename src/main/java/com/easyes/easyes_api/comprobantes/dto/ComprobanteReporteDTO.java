package com.easyes.easyes_api.comprobantes.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

public record ComprobanteReporteDTO(
        Long id,
        String nombreArchivo,
        @JsonIgnore String url, //Ubicación del storage para almacenar el ZIP
        String rutaRelativa
) {
}
