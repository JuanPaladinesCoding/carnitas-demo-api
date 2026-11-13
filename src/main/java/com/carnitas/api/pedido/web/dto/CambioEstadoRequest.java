package com.carnitas.api.pedido.web.dto;

import com.carnitas.api.pedido.domain.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record CambioEstadoRequest(@NotNull EstadoPedido nuevoEstado) {
}
