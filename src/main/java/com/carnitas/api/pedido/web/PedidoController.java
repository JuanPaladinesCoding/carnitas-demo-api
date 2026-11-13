package com.carnitas.api.pedido.web;

import com.carnitas.api.pedido.service.ItemPedidoRequest;
import com.carnitas.api.pedido.service.ItemPesajeRequest;
import com.carnitas.api.pedido.service.NuevoPedido;
import com.carnitas.api.pedido.service.PedidoService;
import com.carnitas.api.pedido.web.dto.CambioEstadoRequest;
import com.carnitas.api.pedido.web.dto.CrearPedidoRequest;
import com.carnitas.api.pedido.web.dto.PedidoResponse;
import com.carnitas.api.pedido.web.dto.PesajeItemRequest;
import com.carnitas.api.shared.web.UsuarioAutenticado;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    public ResponseEntity<PedidoResponse> crearPedido(
            @Valid @RequestBody CrearPedidoRequest request,
            @RequestAttribute(value = "usuarioId", required = false) UUID usuarioId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        List<ItemPedidoRequest> items = request.items().stream()
                .map(i -> new ItemPedidoRequest(i.productoId(), i.cantidad(), i.grosorCorte()))
                .toList();

        NuevoPedido solicitud = new NuevoPedido(
                usuarioId,
                request.nombreCliente(),
                request.telefonoCliente(),
                request.direccionEntrega(),
                request.zonaEnvioId(),
                request.bloqueHorario(),
                request.metodoPago(),
                request.cashbackAUtilizar(),
                items,
                idempotencyKey);

        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crearPedido(solicitud));
    }

    @GetMapping("/seguimiento/{codigo}")
    public ResponseEntity<PedidoResponse> seguimiento(@PathVariable String codigo) {
        return ResponseEntity.ok(pedidoService.obtenerPorCodigo(codigo));
    }

    @GetMapping("/mis-pedidos")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<Page<PedidoResponse>> misPedidos(
            @RequestAttribute(value = "usuarioId", required = false) UUID usuarioId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(pedidoService.listarHistorialCliente(usuarioId, PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN') or hasRole('REPARTIDOR')")
    public ResponseEntity<PedidoResponse> obtenerPedido(
            @PathVariable UUID id,
            @RequestAttribute(value = "usuarioId", required = false) UUID usuarioId,
            Authentication authentication) {
        boolean accesoTotal = UsuarioAutenticado.tieneAlgunRol(authentication, "ROLE_ADMIN", "ROLE_REPARTIDOR");
        return ResponseEntity.ok(pedidoService.obtenerPedidoParaUsuario(id, usuarioId, accesoTotal));
    }

    @PostMapping("/{id}/pesaje")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PedidoResponse> confirmarPesaje(
            @PathVariable UUID id,
            @RequestBody List<PesajeItemRequest> pesajes) {
        List<ItemPesajeRequest> items = pesajes.stream()
                .map(p -> new ItemPesajeRequest(p.detalleId(), p.cantidadReal()))
                .toList();
        return ResponseEntity.ok(pedidoService.confirmarPesaje(id, items));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN') or hasRole('REPARTIDOR')")
    public ResponseEntity<PedidoResponse> avanzarEstado(
            @PathVariable UUID id,
            @RequestBody CambioEstadoRequest request) {
        return ResponseEntity.ok(pedidoService.avanzarEstado(id, request.nuevoEstado()));
    }
}
