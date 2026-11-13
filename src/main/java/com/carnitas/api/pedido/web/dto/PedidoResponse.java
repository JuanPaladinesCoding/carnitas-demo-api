package com.carnitas.api.pedido.web.dto;

import com.carnitas.api.pedido.domain.EstadoPago;
import com.carnitas.api.pedido.domain.EstadoPedido;
import com.carnitas.api.pedido.domain.MetodoPago;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PedidoResponse(
        UUID id,
        String codigoPedido,

        UUID usuarioId,
        String nombreCliente,
        String telefonoCliente,
        String direccionEntrega,

        Long zonaEnvioId,
        String zonaEnvioNombre,
        BigDecimal costoEnvio,

        BigDecimal totalEstimado,
        BigDecimal totalReal,
        BigDecimal cashbackUtilizado,
        BigDecimal cashbackGenerado,

        MetodoPago metodoPago,
        EstadoPago estadoPago,
        String referenciaPagoPayphone,

        EstadoPedido estadoPedido,
        LocalDateTime fechaCreacion,
        String bloqueHorarioEntrega,

        List<DetallePedidoResponse> detalles
) {
}
