package com.carnitas.api.facturacion.service;

import com.carnitas.api.catalogo.domain.Producto;
import com.carnitas.api.facturacion.config.FacturacionProperties;
import com.carnitas.api.facturacion.domain.DetalleFactura;
import com.carnitas.api.facturacion.domain.Factura;
import com.carnitas.api.facturacion.domain.SecuenciaFactura;
import com.carnitas.api.facturacion.repository.FacturaRepository;
import com.carnitas.api.facturacion.repository.SecuenciaFacturaRepository;
import com.carnitas.api.facturacion.web.dto.FacturaResponse;
import com.carnitas.api.pedido.domain.DetallePedido;
import com.carnitas.api.pedido.domain.Pedido;
import com.carnitas.api.pedido.repository.PedidoRepository;
import com.carnitas.api.usuario.domain.TipoIdentificacion;
import com.carnitas.api.usuario.domain.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FacturaService {

    private static final String IDENTIFICACION_CONSUMIDOR_FINAL = "9999999999999";

    private final FacturaRepository facturaRepository;
    private final SecuenciaFacturaRepository secuenciaFacturaRepository;
    private final PedidoRepository pedidoRepository;
    private final FacturacionProperties properties;

    @Transactional
    public Factura generarDesdePedido(Pedido pedido) {
        var existente = facturaRepository.findByPedidoId(pedido.getId());
        if (existente.isPresent()) {
            return existente.get();
        }

        Factura factura = nuevaFacturaConEmisor();
        asignarReceptorDesdePedido(factura, pedido);
        return completarYGuardar(factura, pedido);
    }

    @Transactional
    public Factura regenerarConDatos(UUID pedidoId, TipoIdentificacion tipo, String numeroIdentificacion,
                                     String razonSocial, String direccion, String correo) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con ID: " + pedidoId));

        facturaRepository.findByPedidoId(pedido.getId()).ifPresent(facturaRepository::delete);
        facturaRepository.flush();

        Factura factura = nuevaFacturaConEmisor();
        factura.setTipoIdentificacion(tipo);
        factura.setNumeroIdentificacion(numeroIdentificacion);
        factura.setRazonSocialComprador(razonSocial);
        factura.setDireccionComprador(direccion);
        factura.setCorreoComprador(correo);

        return completarYGuardar(factura, pedido);
    }

    @Transactional(readOnly = true)
    public Page<FacturaResponse> listarFacturas(Pageable pageable) {
        return facturaRepository.findAllByOrderByFechaEmisionDesc(pageable).map(FacturaResponse::desde);
    }

    @Transactional(readOnly = true)
    public FacturaResponse obtenerFactura(UUID id) {
        Factura factura = facturaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Factura no encontrada con ID: " + id));
        return FacturaResponse.desde(factura);
    }

    private Factura nuevaFacturaConEmisor() {
        FacturacionProperties.Emisor emisor = properties.emisor();
        Factura factura = new Factura();
        factura.setEmisorRuc(emisor.ruc());
        factura.setEmisorRazonSocial(emisor.razonSocial());
        factura.setEmisorDireccion(emisor.direccion());
        return factura;
    }

    private void asignarReceptorDesdePedido(Factura factura, Pedido pedido) {
        Usuario usuario = pedido.getUsuario();

        if (usuario != null && usuario.getNumeroIdentificacion() != null
                && !usuario.getNumeroIdentificacion().isBlank()) {
            factura.setTipoIdentificacion(usuario.getTipoIdentificacion() != null
                    ? usuario.getTipoIdentificacion()
                    : TipoIdentificacion.CEDULA);
            factura.setNumeroIdentificacion(usuario.getNumeroIdentificacion());
            factura.setRazonSocialComprador(usuario.getNombre() + " " + usuario.getApellido());
            factura.setCorreoComprador(usuario.getCorreoElectronico());
        } else {
            factura.setTipoIdentificacion(TipoIdentificacion.CONSUMIDOR_FINAL);
            factura.setNumeroIdentificacion(IDENTIFICACION_CONSUMIDOR_FINAL);
            factura.setRazonSocialComprador(pedido.getNombreCliente() != null
                    ? pedido.getNombreCliente()
                    : "CONSUMIDOR FINAL");
        }

        factura.setDireccionComprador(pedido.getDireccionEntrega());
    }

    private Factura completarYGuardar(Factura factura, Pedido pedido) {
        factura.setNumeroFactura(siguienteNumero());
        factura.setPedidoId(pedido.getId());
        factura.setCodigoPedido(pedido.getCodigoPedido());
        factura.setFormaPago(pedido.getMetodoPago() != null ? pedido.getMetodoPago().name() : null);
        calcularDetallesYTotales(factura, pedido);
        return facturaRepository.save(factura);
    }

    private void calcularDetallesYTotales(Factura factura, Pedido pedido) {
        BigDecimal subtotal0 = BigDecimal.ZERO;
        BigDecimal subtotal15 = BigDecimal.ZERO;
        BigDecimal totalIva = BigDecimal.ZERO;

        for (DetallePedido detalle : pedido.getDetalles()) {
            Producto producto = detalle.getProducto();
            int tarifa = (producto != null && producto.getTarifaIva() != null) ? producto.getTarifaIva() : 0;

            BigDecimal subtotalLinea = detalle.getSubtotal();
            BigDecimal ivaLinea = subtotalLinea.multiply(BigDecimal.valueOf(tarifa))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            agregarLinea(factura, producto != null ? producto.getNombre() : "Producto",
                    detalle.getCantidadEfectiva(), detalle.getPrecioUnitarioMomentoCompra(),
                    tarifa, subtotalLinea, ivaLinea);

            if (tarifa == 0) {
                subtotal0 = subtotal0.add(subtotalLinea);
            } else {
                subtotal15 = subtotal15.add(subtotalLinea);
            }
            totalIva = totalIva.add(ivaLinea);
        }

        BigDecimal costoEnvio = pedido.getCostoEnvio() != null ? pedido.getCostoEnvio() : BigDecimal.ZERO;
        if (costoEnvio.compareTo(BigDecimal.ZERO) > 0) {
            agregarLinea(factura, "Servicio de envío a domicilio", BigDecimal.ONE, costoEnvio,
                    0, costoEnvio, BigDecimal.ZERO);
            subtotal0 = subtotal0.add(costoEnvio);
        }

        factura.setSubtotal0(subtotal0);
        factura.setSubtotal15(subtotal15);
        factura.setTotalIva(totalIva);
        factura.setTotal(subtotal0.add(subtotal15).add(totalIva));
    }

    private void agregarLinea(Factura factura, String descripcion, BigDecimal cantidad, BigDecimal precioUnitario,
                              int tarifaIva, BigDecimal subtotal, BigDecimal valorIva) {
        DetalleFactura linea = new DetalleFactura();
        linea.setFactura(factura);
        linea.setDescripcion(descripcion);
        linea.setCantidad(cantidad);
        linea.setPrecioUnitario(precioUnitario);
        linea.setTarifaIva(tarifaIva);
        linea.setSubtotal(subtotal);
        linea.setValorIva(valorIva);
        linea.setTotal(subtotal.add(valorIva));
        factura.getDetalles().add(linea);
    }

    private String siguienteNumero() {
        SecuenciaFactura secuencia = secuenciaFacturaRepository.obtenerConBloqueo();
        long siguiente = secuencia.getUltimoNumero() + 1;
        secuenciaFacturaRepository.incrementar();
        return String.format("%s-%s-%09d", properties.establecimiento(), properties.puntoEmision(), siguiente);
    }
}
