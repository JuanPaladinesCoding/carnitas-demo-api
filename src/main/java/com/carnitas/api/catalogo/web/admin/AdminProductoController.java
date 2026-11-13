package com.carnitas.api.catalogo.web.admin;

import com.carnitas.api.catalogo.domain.Producto;
import com.carnitas.api.catalogo.service.ProductoService;
import com.carnitas.api.catalogo.web.dto.ActualizarProductoRequest;
import com.carnitas.api.catalogo.web.dto.CrearProductoRequest;
import com.carnitas.api.shared.web.Paginacion;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/productos")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminProductoController {

    private final ProductoService productoService;

    @GetMapping
    public ResponseEntity<Page<Producto>> buscar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(productoService.buscarParaAdmin(q, Paginacion.admin(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtener(@PathVariable UUID id) {
        return ResponseEntity.ok(productoService.obtenerParaAdmin(id));
    }

    @PostMapping
    public ResponseEntity<Producto> crear(@Valid @RequestBody CrearProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request.aDatos()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody ActualizarProductoRequest request) {
        return ResponseEntity.ok(productoService.actualizar(id, request.aDatos()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable UUID id) {
        productoService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
