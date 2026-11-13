package com.carnitas.api.pedido.service;

import com.carnitas.api.pedido.domain.MetodoPago;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record NuevoPedido(
        UUID usuarioId,
        String nombreCliente,
        String telefonoCliente,
        String direccionEntrega,
        Long zonaEnvioId,
        String bloqueHorario,
        MetodoPago metodoPago,
        BigDecimal cashbackAUtilizar,
        List<ItemPedidoRequest> items,
        String idempotencyKey) {
}
