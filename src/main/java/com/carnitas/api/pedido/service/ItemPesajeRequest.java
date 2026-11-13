package com.carnitas.api.pedido.service;

import java.math.BigDecimal;

public record ItemPesajeRequest(Long detalleId, BigDecimal cantidadReal) {
}
