package com.carnitas.api.facturacion.web.dto;

import com.carnitas.api.facturacion.domain.DetalleFactura;
import com.carnitas.api.facturacion.domain.Factura;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record FacturaResponse(
        UUID id,
        String numeroFactura,
        LocalDateTime fechaEmision,

        String emisorRuc,
        String emisorRazonSocial,
        String emisorDireccion,

        String tipoIdentificacion,
        String numeroIdentificacion,
        String razonSocialComprador,
        String direccionComprador,
        String correoComprador,

        BigDecimal subtotal0,
        BigDecimal subtotal15,
        BigDecimal totalIva,
        BigDecimal total,
        String formaPago,
        String estado,

        UUID pedidoId,
        String codigoPedido,

        String estadoSri,

        List<DetalleFacturaResponse> detalles
) {
    public record DetalleFacturaResponse(
            Long id,
            String descripcion,
            BigDecimal cantidad,
            BigDecimal precioUnitario,
            Integer tarifaIva,
            BigDecimal subtotal,
            BigDecimal valorIva,
            BigDecimal total
    ) {}

    public static FacturaResponse desde(Factura f) {
        List<DetalleFacturaResponse> detalles = f.getDetalles().stream()
                .map(FacturaResponse::detalleDesde)
                .toList();

        return new FacturaResponse(
                f.getId(),
                f.getNumeroFactura(),
                f.getFechaEmision(),
                f.getEmisorRuc(),
                f.getEmisorRazonSocial(),
                f.getEmisorDireccion(),
                f.getTipoIdentificacion() != null ? f.getTipoIdentificacion().name() : null,
                f.getNumeroIdentificacion(),
                f.getRazonSocialComprador(),
                f.getDireccionComprador(),
                f.getCorreoComprador(),
                f.getSubtotal0(),
                f.getSubtotal15(),
                f.getTotalIva(),
                f.getTotal(),
                f.getFormaPago(),
                f.getEstado() != null ? f.getEstado().name() : null,
                f.getPedidoId(),
                f.getCodigoPedido(),
                f.getEstadoSri() != null ? f.getEstadoSri().name() : null,
                detalles
        );
    }

    private static DetalleFacturaResponse detalleDesde(DetalleFactura d) {
        return new DetalleFacturaResponse(
                d.getId(),
                d.getDescripcion(),
                d.getCantidad(),
                d.getPrecioUnitario(),
                d.getTarifaIva(),
                d.getSubtotal(),
                d.getValorIva(),
                d.getTotal()
        );
    }
}
