package com.carnitas.api.pedido.service;

import com.carnitas.api.pedido.domain.GrosorCorte;

import java.math.BigDecimal;
import java.util.UUID;

public record ItemPedidoRequest(UUID productoId, BigDecimal cantidad, GrosorCorte grosorCorte) {
}
