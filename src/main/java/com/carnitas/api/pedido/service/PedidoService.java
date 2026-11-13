package com.carnitas.api.pedido.service;

import com.carnitas.api.cashback.service.CashbackService;
import com.carnitas.api.catalogo.domain.Producto;
import com.carnitas.api.catalogo.repository.ProductoRepository;
import com.carnitas.api.envio.domain.ZonaEnvio;
import com.carnitas.api.envio.repository.ZonaEnvioRepository;
import com.carnitas.api.facturacion.service.FacturaService;
import com.carnitas.api.inventario.service.InventarioService;
import com.carnitas.api.notificacion.service.NotificacionService;
import com.carnitas.api.pedido.domain.DetallePedido;
import com.carnitas.api.pedido.domain.EstadoPago;
import com.carnitas.api.pedido.domain.EstadoPedido;
import com.carnitas.api.pedido.domain.Pedido;
import com.carnitas.api.pedido.repository.PedidoRepository;
import com.carnitas.api.pedido.web.dto.PedidoMapper;
import com.carnitas.api.pedido.web.dto.PedidoResponse;
import com.carnitas.api.reporte.service.ReporteVentasService;
import com.carnitas.api.usuario.domain.Usuario;
import com.carnitas.api.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ZonaEnvioRepository zonaEnvioRepository;
    private final InventarioService inventarioService;
    private final FacturaService facturaService;
    private final CashbackService cashbackService;
    private final NotificacionService notificacionService;
    private final ReporteVentasService reporteVentasService;
    private final CodigoPedidoGenerator codigoPedidoGenerator;

    @Transactional
    public PedidoResponse crearPedido(NuevoPedido solicitud) {
        String idempotencyKey = solicitud.idempotencyKey();
        boolean tieneClave = idempotencyKey != null && !idempotencyKey.isBlank();

        if (tieneClave) {
            var existente = pedidoRepository.findByIdempotencyKey(idempotencyKey);
            if (existente.isPresent()) {
                return PedidoMapper.toResponse(existente.get());
            }
        }

        Pedido pedido = new Pedido();
        if (tieneClave) {
            pedido.setIdempotencyKey(idempotencyKey);
        }

        if (solicitud.usuarioId() != null) {
            pedido.setUsuario(buscarUsuarioActivo(solicitud.usuarioId()));
        }

        pedido.setNombreCliente(solicitud.nombreCliente());
        pedido.setTelefonoCliente(solicitud.telefonoCliente());
        pedido.setDireccionEntrega(solicitud.direccionEntrega());
        pedido.setBloqueHorarioEntrega(solicitud.bloqueHorario());
        pedido.setMetodoPago(solicitud.metodoPago());
        pedido.setCodigoPedido(codigoPedidoGenerator.generar());
        pedido.setEstadoPedido(EstadoPedido.RECIBIDO);
        pedido.setEstadoPago(EstadoPago.PENDIENTE);

        BigDecimal totalEstimado = BigDecimal.ZERO;
        for (ItemPedidoRequest item : solicitud.items()) {
            DetallePedido detalle = construirDetalle(pedido, item);
            pedido.getDetalles().add(detalle);
            totalEstimado = totalEstimado.add(detalle.getSubtotal());
        }

        BigDecimal costoEnvio = resolverCostoEnvio(solicitud.zonaEnvioId(), pedido);
        totalEstimado = totalEstimado.add(costoEnvio);

        BigDecimal cashbackUtilizado = cashbackService.redimirEnPedido(
                solicitud.usuarioId(), solicitud.metodoPago(), solicitud.cashbackAUtilizar(), totalEstimado);

        pedido.setCostoEnvio(costoEnvio);
        pedido.setTotalEstimado(totalEstimado);
        pedido.setCashbackUtilizado(cashbackUtilizado);
        pedido.setCashbackGenerado(cashbackService.calcularGenerado(totalEstimado));

        for (DetallePedido detalle : pedido.getDetalles()) {
            inventarioService.descontarStock(detalle.getProducto().getId(), detalle.getCantidadSolicitada());
        }

        return PedidoMapper.toResponse(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse avanzarEstado(UUID pedidoId, EstadoPedido nuevoEstado) {
        Pedido pedido = buscarEntidadPorId(pedidoId);
        TransicionEstado.validar(pedido.getEstadoPedido(), nuevoEstado);

        switch (nuevoEstado) {
            case PREPARANDO -> {
                calcularTotalReal(pedido);
                facturaService.generarDesdePedido(pedido);
            }
            case ENTREGADO -> {
                cashbackService.acreditarPorEntrega(pedido);
                reporteVentasService.registrarEntrega(pedido);
            }
            case CANCELADO -> procesarCancelacion(pedido);
            default -> {
            }
        }

        pedido.setEstadoPedido(nuevoEstado);
        Pedido actualizado = pedidoRepository.save(pedido);
        notificacionService.notificarCambioEstado(actualizado);
        return PedidoMapper.toResponse(actualizado);
    }

    @Transactional
    public PedidoResponse confirmarPesaje(UUID pedidoId, List<ItemPesajeRequest> pesajes) {
        Pedido pedido = buscarEntidadPorId(pedidoId);

        if (pedido.getEstadoPedido() != EstadoPedido.PENDIENTE_PESAJE) {
            throw new IllegalStateException("El pedido debe estar en PENDIENTE_PESAJE para confirmar el pesaje.");
        }

        for (ItemPesajeRequest pesaje : pesajes) {
            DetallePedido detalle = pedido.getDetalles().stream()
                    .filter(d -> d.getId().equals(pesaje.detalleId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "El detalle " + pesaje.detalleId() + " no pertenece a este pedido."));

            BigDecimal cantidadReal = pesaje.cantidadReal();
            if (cantidadReal == null || cantidadReal.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "El peso real debe ser mayor a cero para '" + detalle.getProducto().getNombre() + "'.");
            }

            ajustarStockPorPesaje(detalle, cantidadReal);

            detalle.setCantidadReal(cantidadReal);
            detalle.setSubtotal(cantidadReal.multiply(detalle.getPrecioUnitarioMomentoCompra())
                    .setScale(2, RoundingMode.HALF_UP));
        }

        return avanzarEstado(pedidoId, EstadoPedido.PREPARANDO);
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtenerPedidoPorId(UUID id) {
        return PedidoMapper.toResponse(buscarEntidadPorId(id));
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtenerPedidoParaUsuario(UUID pedidoId, UUID usuarioId, boolean accesoTotal) {
        Pedido pedido = buscarEntidadPorId(pedidoId);

        if (!accesoTotal) {
            boolean esDelUsuario = usuarioId != null
                    && pedido.getUsuario() != null
                    && usuarioId.equals(pedido.getUsuario().getId());
            if (!esDelUsuario) {
                throw new AccessDeniedException("No tienes permiso para ver este pedido.");
            }
        }

        return PedidoMapper.toResponse(pedido);
    }

    @Transactional(readOnly = true)
    public Pedido obtenerEntidad(UUID id) {
        return buscarEntidadPorId(id);
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtenerPorCodigo(String codigo) {
        Pedido pedido = pedidoRepository.findByCodigoPedido(codigo)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con código: " + codigo));
        return PedidoMapper.toResponse(pedido);
    }

    @Transactional(readOnly = true)
    public Page<PedidoResponse> listarPedidosAdmin(EstadoPedido estado, Pageable pageable) {
        return pedidoRepository.findByEstadoOptional(estado, pageable).map(PedidoMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<PedidoResponse> listarHistorialCliente(UUID usuarioId, Pageable pageable) {
        return pedidoRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId, pageable)
                .map(PedidoMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> obtenerPedidosActivosHoy() {
        return pedidoRepository.findPedidosActivosDelDia(LocalDate.now().atStartOfDay()).stream()
                .map(PedidoMapper::toResponse)
                .toList();
    }

    private Pedido buscarEntidadPorId(UUID id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con ID: " + id));
    }

    private Usuario buscarUsuarioActivo(UUID usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + usuarioId));
    }

    private DetallePedido construirDetalle(Pedido pedido, ItemPedidoRequest item) {
        Producto producto = productoRepository.findById(item.productoId())
                .filter(Producto::isActivo)
                .orElseThrow(() -> new IllegalArgumentException("Producto no disponible: " + item.productoId()));

        DetallePedido detalle = new DetallePedido();
        detalle.setPedido(pedido);
        detalle.setProducto(producto);
        detalle.setCantidadSolicitada(item.cantidad());
        detalle.setGrosorCorte(item.grosorCorte());
        detalle.setPrecioUnitarioMomentoCompra(producto.getPrecioVenta());
        detalle.setSubtotal(item.cantidad().multiply(producto.getPrecioVenta()).setScale(2, RoundingMode.HALF_UP));
        return detalle;
    }

    private void ajustarStockPorPesaje(DetallePedido detalle, BigDecimal cantidadReal) {
        BigDecimal diferencia = cantidadReal.subtract(detalle.getCantidadEfectiva());
        int signo = diferencia.compareTo(BigDecimal.ZERO);
        if (signo == 0) {
            return;
        }

        UUID productoId = detalle.getProducto().getId();
        if (signo > 0) {
            inventarioService.descontarStock(productoId, diferencia);
        } else {
            inventarioService.restaurarStock(productoId, diferencia.abs());
        }
    }

    private void calcularTotalReal(Pedido pedido) {
        BigDecimal totalReal = pedido.getDetalles().stream()
                .map(DetallePedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .add(pedido.getCostoEnvio());

        pedido.setTotalReal(totalReal);
        pedido.setCashbackGenerado(cashbackService.calcularGenerado(totalReal));
    }

    private void procesarCancelacion(Pedido pedido) {
        TransicionEstado.validarCancelable(pedido.getEstadoPedido());

        pedido.getDetalles().forEach(detalle ->
                inventarioService.restaurarStock(detalle.getProducto().getId(), detalle.getCantidadEfectiva()));

        cashbackService.devolverPorCancelacion(pedido);
    }

    private BigDecimal resolverCostoEnvio(Long zonaEnvioId, Pedido pedido) {
        if (zonaEnvioId == null) {
            pedido.setCostoEnvio(BigDecimal.ZERO);
            return BigDecimal.ZERO;
        }

        ZonaEnvio zona = zonaEnvioRepository.findByIdAndActivoTrue(zonaEnvioId)
                .orElseThrow(() -> new IllegalArgumentException("Zona de envío no disponible: " + zonaEnvioId));
        pedido.setZonaEnvio(zona);

        BigDecimal subtotalProductos = pedido.getDetalles().stream()
                .map(DetallePedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        boolean envioGratis = zona.getCompraMinimaEnvioGratis() != null
                && subtotalProductos.compareTo(zona.getCompraMinimaEnvioGratis()) >= 0;

        return envioGratis ? BigDecimal.ZERO : zona.getCostoBase();
    }
}
