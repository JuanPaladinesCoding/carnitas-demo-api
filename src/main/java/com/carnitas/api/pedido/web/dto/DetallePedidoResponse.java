package com.carnitas.api.pedido.web.dto;

import com.carnitas.api.catalogo.domain.TipoUnidad;
import com.carnitas.api.pedido.domain.GrosorCorte;

import java.math.BigDecimal;
import java.util.UUID;

public record DetallePedidoResponse(
        Long id,
        UUID productoId,
        String productoNombre,
        String productoSku,
        TipoUnidad tipoUnidad,
        BigDecimal cantidadSolicitada,
        BigDecimal cantidadReal,
        GrosorCorte grosorCorte,
        BigDecimal precioUnitarioMomentoCompra,
        BigDecimal subtotal
) {}
