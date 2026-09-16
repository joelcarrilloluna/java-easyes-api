package com.easyes.easyes_api.comprobantes.dto;

import java.time.LocalDateTime;

public record ComprobanteResponseDTO(

        Long id,
        Long transaccionId,
        String nombreOriginal,
        String tipoContenido,
        Long tamanio,
        String url,
        LocalDateTime createdAt,
        String createdBy
) {
}
