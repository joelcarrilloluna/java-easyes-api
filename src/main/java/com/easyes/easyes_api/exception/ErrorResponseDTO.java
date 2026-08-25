package com.easyes.easyes_api.exception;

import java.time.LocalDateTime;

public record ErrorResponseDTO(
        int status,
        String message,
        String path,
        //String error,
        LocalDateTime timestamp
        //Map<String, String> validaciones
){
}
