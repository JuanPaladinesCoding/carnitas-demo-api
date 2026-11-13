package com.carnitas.api.catalogo.web;

import com.carnitas.api.catalogo.domain.Categoria;
import com.carnitas.api.catalogo.service.CategoriaService;
import com.carnitas.api.catalogo.service.ProductoService;
import com.carnitas.api.catalogo.web.dto.ProductoPublicoDTO;
import com.carnitas.api.envio.domain.ZonaEnvio;
import com.carnitas.api.envio.service.ZonaEnvioService;
import com.carnitas.api.shared.web.Paginacion;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/catalogo")
@RequiredArgsConstructor
public class CatalogoController {

    private final CategoriaService categoriaService;
    private final ProductoService productoService;
    private final ZonaEnvioService zonaEnvioService;

    @GetMapping("/categorias")
    public ResponseEntity<List<Categoria>> listarCategorias() {
        return ResponseEntity.ok(categoriaService.listarPublicas());
    }

    @GetMapping("/productos")
    public ResponseEntity<Page<ProductoPublicoDTO>> listarProductos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(productoService.listarCatalogoPublico(Paginacion.publica(page, size)));
    }

    @GetMapping("/productos/categoria/{categoriaId}")
    public ResponseEntity<Page<ProductoPublicoDTO>> listarPorCategoria(
            @PathVariable Long categoriaId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(productoService.listarPorCategoria(categoriaId, Paginacion.publica(page, size)));
    }

    @GetMapping("/productos/buscar")
    public ResponseEntity<Page<ProductoPublicoDTO>> buscar(
            @RequestParam("q") String termino,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(productoService.buscarEnCatalogo(termino, Paginacion.publica(page, size)));
    }

    @GetMapping("/productos/{id}")
    public ResponseEntity<ProductoPublicoDTO> obtenerProducto(@PathVariable UUID id) {
        return ResponseEntity.ok(productoService.obtenerPublico(id));
    }

    @GetMapping("/zonas-envio")
    public ResponseEntity<List<ZonaEnvio>> listarZonasEnvio() {
        return ResponseEntity.ok(zonaEnvioService.listarActivas());
    }
}
