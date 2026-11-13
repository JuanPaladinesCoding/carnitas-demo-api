package com.carnitas.api.facturacion.web;

import com.carnitas.api.facturacion.domain.Factura;
import com.carnitas.api.facturacion.service.FacturaService;
import com.carnitas.api.facturacion.web.dto.FacturaResponse;
import com.carnitas.api.facturacion.web.dto.RegenerarFacturaRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/facturas")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class FacturaController {

    private final FacturaService facturaService;

    @GetMapping
    public ResponseEntity<Page<FacturaResponse>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(facturaService.listarFacturas(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FacturaResponse> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(facturaService.obtenerFactura(id));
    }

    @PostMapping("/regenerar/{pedidoId}")
    public ResponseEntity<FacturaResponse> regenerar(
            @PathVariable UUID pedidoId,
            @Valid @RequestBody RegenerarFacturaRequest request) {
        Factura factura = facturaService.regenerarConDatos(
                pedidoId,
                request.tipoIdentificacion(),
                request.numeroIdentificacion(),
                request.razonSocial(),
                request.direccion(),
                request.correo());
        return ResponseEntity.ok(facturaService.obtenerFactura(factura.getId()));
    }
}
