package com.carnitas.api.usuario.web.dto;

import jakarta.validation.constraints.NotBlank;

public record ActualizarClienteRequest(@NotBlank String nombre, @NotBlank String apellido, String telefono) {
}
