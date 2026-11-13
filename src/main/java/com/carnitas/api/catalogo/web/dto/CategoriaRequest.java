package com.carnitas.api.catalogo.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoriaRequest(@NotBlank String nombre, String descripcion) {
}
