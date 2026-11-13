package com.carnitas.api.pedido.web.dto;

import com.carnitas.api.envio.domain.ZonaEnvio;
import com.carnitas.api.pedido.domain.DetallePedido;
import com.carnitas.api.pedido.domain.Pedido;

import java.util.List;

public final class PedidoMapper {

    private PedidoMapper() {
    }

    public static PedidoResponse toResponse(Pedido pedido) {
        if (pedido == null) {
            return null;
        }

        ZonaEnvio zona = pedido.getZonaEnvio();
        Long zonaId = (zona != null) ? zona.getId() : null;
        String zonaNombre = (zona != null) ? zona.getNombreZona() : null;

        var usuario = pedido.getUsuario();
        var usuarioId = (usuario != null) ? usuario.getId() : null;

        List<DetallePedidoResponse> detalles = pedido.getDetalles().stream()
                .map(PedidoMapper::toDetalleResponse)
                .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getCodigoPedido(),
                usuarioId,
                pedido.getNombreCliente(),
                pedido.getTelefonoCliente(),
                pedido.getDireccionEntrega(),
                zonaId,
                zonaNombre,
                pedido.getCostoEnvio(),
                pedido.getTotalEstimado(),
                pedido.getTotalReal(),
                pedido.getCashbackUtilizado(),
                pedido.getCashbackGenerado(),
                pedido.getMetodoPago(),
                pedido.getEstadoPago(),
                pedido.getReferenciaPagoPayphone(),
                pedido.getEstadoPedido(),
                pedido.getFechaCreacion(),
                pedido.getBloqueHorarioEntrega(),
                detalles
        );
    }

    private static DetallePedidoResponse toDetalleResponse(DetallePedido detalle) {
        var producto = detalle.getProducto();
        return new DetallePedidoResponse(
                detalle.getId(),
                (producto != null) ? producto.getId() : null,
                (producto != null) ? producto.getNombre() : null,
                (producto != null) ? producto.getSku() : null,
                (producto != null) ? producto.getTipoUnidad() : null,
                detalle.getCantidadSolicitada(),
                detalle.getCantidadReal(),
                detalle.getGrosorCorte(),
                detalle.getPrecioUnitarioMomentoCompra(),
                detalle.getSubtotal()
        );
    }
}
