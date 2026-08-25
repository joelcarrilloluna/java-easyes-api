package com.easyes.easyes_api.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistoRequestDTO(
        @NotNull(message = "El tenant es obligatorio")
        Integer tenantId,

        @NotBlank(message = "El correo no puede quedar vacío")
        @Email(message = "El correo debe tener un formato válido")
        String email,

        @NotBlank(message = "La contraseña no puede estar vacía")
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caractéres")
        String password,

        @NotBlank(message = "El nombre no puede quedar vacío")
        String nombre,

        String rol

        ) {}
