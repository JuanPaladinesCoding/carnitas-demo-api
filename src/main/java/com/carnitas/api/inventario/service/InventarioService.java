package com.carnitas.api.inventario.service;

import com.carnitas.api.catalogo.domain.Producto;
import com.carnitas.api.catalogo.repository.ProductoRepository;
import com.carnitas.api.inventario.domain.Merma;
import com.carnitas.api.inventario.repository.MermaRepository;
import com.carnitas.api.inventario.web.dto.MermaResponse;
import com.carnitas.api.notificacion.service.NotificacionService;
import com.carnitas.api.usuario.domain.Usuario;
import com.carnitas.api.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventarioService {

    private final ProductoRepository productoRepository;
    private final MermaRepository mermaRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionService notificacionService;

    @Transactional
    public void descontarStock(UUID productoId, BigDecimal cantidad) {
        Producto producto = buscarProducto(productoId);

        if (productoRepository.descontarStockSiHay(productoId, cantidad) == 0) {
            throw new IllegalStateException("Stock insuficiente para '" + producto.getNombre()
                    + "'. Disponible: " + producto.getStockActual() + " | Solicitado: " + cantidad);
        }

        alertarSiBajoMinimo(producto, producto.getStockActual().subtract(cantidad));
    }

    @Transactional
    public void restaurarStock(UUID productoId, BigDecimal cantidad) {
        productoRepository.restaurarStock(productoId, cantidad);
    }

    @Transactional
    public Producto ajustarStockManual(UUID productoId, BigDecimal nuevoStock, String motivo, UUID adminId) {
        Producto producto = buscarProducto(productoId);

        BigDecimal diferencia = producto.getStockActual().subtract(nuevoStock);
        if (diferencia.compareTo(BigDecimal.ZERO) > 0) {
            guardarMerma(producto, diferencia, "Ajuste de inventario: " + motivo, buscarAdmin(adminId));
        }

        producto.setStockActual(nuevoStock);
        Producto actualizado = productoRepository.save(producto);

        alertarSiBajoMinimo(producto, nuevoStock);
        return actualizado;
    }

    @Transactional
    public MermaResponse registrarMerma(UUID productoId, BigDecimal cantidad, String motivo, UUID adminId) {
        Producto producto = buscarProducto(productoId);

        if (producto.getStockActual().compareTo(cantidad) < 0) {
            throw new IllegalStateException("La merma (" + cantidad + ") supera el stock disponible ("
                    + producto.getStockActual() + ")");
        }

        Merma merma = guardarMerma(producto, cantidad, motivo, buscarAdmin(adminId));
        productoRepository.descontarStockSiHay(productoId, cantidad);

        alertarSiBajoMinimo(producto, producto.getStockActual().subtract(cantidad));
        return MermaResponse.de(merma);
    }

    @Transactional(readOnly = true)
    public Page<MermaResponse> obtenerHistorialMermas(UUID productoId, Pageable pageable) {
        return mermaRepository.findByProductoIdOrderByFechaDesc(productoId, pageable).map(MermaResponse::de);
    }

    @Transactional(readOnly = true)
    public Page<MermaResponse> obtenerMermasRecientes(Pageable pageable) {
        return mermaRepository.findAllByOrderByFechaDesc(pageable).map(MermaResponse::de);
    }

    @Transactional(readOnly = true)
    public BigDecimal calcularPerdidaEconomica(LocalDateTime inicio, LocalDateTime fin) {
        return mermaRepository.calcularPerdidaEconomica(inicio, fin);
    }

    @Transactional(readOnly = true)
    public List<Producto> obtenerAlertas() {
        return productoRepository.findProductosConStockBajo();
    }

    private Producto buscarProducto(UUID productoId) {
        return productoRepository.findById(productoId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + productoId));
    }

    private Usuario buscarAdmin(UUID adminId) {
        return usuarioRepository.findById(adminId).orElse(null);
    }

    private Merma guardarMerma(Producto producto, BigDecimal cantidad, String motivo, Usuario registradoPor) {
        Merma merma = new Merma();
        merma.setProducto(producto);
        merma.setCantidadPerdida(cantidad);
        merma.setMotivo(motivo);
        merma.setRegistradoPor(registradoPor);
        return mermaRepository.save(merma);
    }

    private void alertarSiBajoMinimo(Producto producto, BigDecimal stockResultante) {
        if (stockResultante.compareTo(producto.getStockMinimo()) <= 0) {
            notificacionService.notificarStockBajo(producto, stockResultante);
        }
    }
}
