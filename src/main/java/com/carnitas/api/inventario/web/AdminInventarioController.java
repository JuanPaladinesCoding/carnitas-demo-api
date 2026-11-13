package com.carnitas.api.inventario.web;

import com.carnitas.api.catalogo.domain.Producto;
import com.carnitas.api.inventario.service.InventarioService;
import com.carnitas.api.inventario.web.dto.AjusteStockRequest;
import com.carnitas.api.inventario.web.dto.MermaRequest;
import com.carnitas.api.inventario.web.dto.MermaResponse;
import com.carnitas.api.shared.web.Paginacion;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/inventario")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminInventarioController {

    private final InventarioService inventarioService;

    @PatchMapping("/{productoId}/ajuste")
    public ResponseEntity<Producto> ajustarStock(
            @PathVariable UUID productoId,
            @Valid @RequestBody AjusteStockRequest request,
            @RequestAttribute("usuarioId") UUID adminId) {
        return ResponseEntity.ok(inventarioService.ajustarStockManual(
                productoId, request.nuevoStock(), request.motivo(), adminId));
    }

    @PostMapping("/{productoId}/merma")
    public ResponseEntity<MermaResponse> registrarMerma(
            @PathVariable UUID productoId,
            @Valid @RequestBody MermaRequest request,
            @RequestAttribute("usuarioId") UUID adminId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventarioService.registrarMerma(
                productoId, request.cantidad(), request.motivo(), adminId));
    }

    @GetMapping("/mermas")
    public ResponseEntity<Page<MermaResponse>> mermasRecientes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(inventarioService.obtenerMermasRecientes(Paginacion.admin(page, size)));
    }

    @GetMapping("/{productoId}/mermas")
    public ResponseEntity<Page<MermaResponse>> historialMermas(
            @PathVariable UUID productoId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(inventarioService.obtenerHistorialMermas(productoId, Paginacion.admin(page, size)));
    }

    @GetMapping("/perdida-economica")
    public ResponseEntity<BigDecimal> perdidaEconomica(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(inventarioService.calcularPerdidaEconomica(inicio, fin));
    }
}
