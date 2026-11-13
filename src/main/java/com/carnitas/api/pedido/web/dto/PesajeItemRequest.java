package com.carnitas.api.pedido.web.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PesajeItemRequest(@NotNull Long detalleId, @NotNull BigDecimal cantidadReal) {
}
