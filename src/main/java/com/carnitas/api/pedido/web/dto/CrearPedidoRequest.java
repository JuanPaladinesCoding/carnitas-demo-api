package com.carnitas.api.pedido.web.dto;

import com.carnitas.api.pedido.domain.GrosorCorte;
import com.carnitas.api.pedido.domain.MetodoPago;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CrearPedidoRequest(
        @NotBlank(message = "El nombre del cliente es obligatorio")
        String nombreCliente,

        @NotBlank(message = "El teléfono es obligatorio")
        String telefonoCliente,

        String direccionEntrega,
        Long zonaEnvioId,
        String bloqueHorario,

        @NotNull(message = "El método de pago es obligatorio")
        MetodoPago metodoPago,

        BigDecimal cashbackAUtilizar,

        @NotEmpty(message = "El pedido debe tener al menos un producto")
        List<ItemRequest> items) {

    public record ItemRequest(@NotNull UUID productoId, @NotNull BigDecimal cantidad, GrosorCorte grosorCorte) {
    }
}
