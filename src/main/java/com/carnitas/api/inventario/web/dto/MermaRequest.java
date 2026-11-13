package com.carnitas.api.inventario.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record MermaRequest(@NotNull BigDecimal cantidad, @NotBlank String motivo) {
}
