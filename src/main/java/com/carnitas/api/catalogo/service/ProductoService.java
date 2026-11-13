package com.carnitas.api.catalogo.service;

import com.carnitas.api.catalogo.domain.Categoria;
import com.carnitas.api.catalogo.domain.Producto;
import com.carnitas.api.catalogo.repository.ProductoRepository;
import com.carnitas.api.catalogo.web.dto.ProductoPublicoDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private static final UUID SIN_ID = new UUID(0L, 0L);

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;

    @Transactional(readOnly = true)
    public Page<ProductoPublicoDTO> listarCatalogoPublico(Pageable pageable) {
        return productoRepository.findByActivoTrueOrderByCategoriaIdAscNombreAsc(pageable)
                .map(ProductoPublicoDTO::desde);
    }

    @Transactional(readOnly = true)
    public Page<ProductoPublicoDTO> listarPorCategoria(Long categoriaId, Pageable pageable) {
        return productoRepository.findByCategoriaIdAndActivoTrue(categoriaId, pageable)
                .map(ProductoPublicoDTO::desde);
    }

    @Transactional(readOnly = true)
    public Page<ProductoPublicoDTO> buscarEnCatalogo(String termino, Pageable pageable) {
        return productoRepository.buscarEnCatalogoPublico(termino, pageable).map(ProductoPublicoDTO::desde);
    }

    @Transactional(readOnly = true)
    public ProductoPublicoDTO obtenerPublico(UUID id) {
        Producto producto = productoRepository.findById(id)
                .filter(Producto::isActivo)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + id));
        return ProductoPublicoDTO.desde(producto);
    }

    @Transactional(readOnly = true)
    public Page<Producto> buscarParaAdmin(String termino, Pageable pageable) {
        return productoRepository.buscarParaAdmin(termino, pageable);
    }

    @Transactional(readOnly = true)
    public Producto obtenerParaAdmin(UUID id) {
        return buscar(id);
    }

    @Transactional
    public Producto crear(DatosProducto datos) {
        validarSkuDisponible(datos.sku());
        validarPrecios(datos.precioCosto(), datos.precioVenta());

        Categoria categoria = categoriaService.buscar(datos.categoriaId());

        Producto producto = new Producto();
        producto.setCategoria(categoria);
        producto.setNombre(datos.nombre());
        producto.setDescripcion(datos.descripcion());
        producto.setSku(datos.sku().toUpperCase().trim());
        producto.setImagenUrl(datos.imagenUrl());
        producto.setTipoUnidad(datos.tipoUnidad());
        producto.setPrecioCosto(datos.precioCosto());
        producto.setPrecioVenta(datos.precioVenta());
        producto.setStockActual(datos.stockInicial());
        producto.setStockMinimo(datos.stockMinimo());
        producto.setPermiteCorte(datos.permiteCorte() == null || datos.permiteCorte());
        producto.setTarifaIva(datos.tarifaIva() == null ? 0 : datos.tarifaIva());

        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizar(UUID id, DatosProducto datos) {
        validarPrecios(datos.precioCosto(), datos.precioVenta());

        Producto producto = buscar(id);
        producto.setNombre(datos.nombre());
        producto.setDescripcion(datos.descripcion());
        producto.setImagenUrl(datos.imagenUrl());
        producto.setPrecioCosto(datos.precioCosto());
        producto.setPrecioVenta(datos.precioVenta());
        producto.setStockMinimo(datos.stockMinimo());
        if (datos.permiteCorte() != null) {
            producto.setPermiteCorte(datos.permiteCorte());
        }
        if (datos.tarifaIva() != null) {
            producto.setTarifaIva(datos.tarifaIva());
        }

        return productoRepository.save(producto);
    }

    @Transactional
    public void desactivar(UUID id) {
        Producto producto = buscar(id);
        producto.setActivo(false);
        productoRepository.save(producto);
    }

    private Producto buscar(UUID id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + id));
    }

    private void validarSkuDisponible(String sku) {
        if (productoRepository.existsBySkuAndIdNot(sku.toUpperCase().trim(), SIN_ID)) {
            throw new IllegalArgumentException("El SKU '" + sku + "' ya está en uso.");
        }
    }

    private static void validarPrecios(BigDecimal precioCosto, BigDecimal precioVenta) {
        if (precioVenta.compareTo(precioCosto) <= 0) {
            throw new IllegalArgumentException("El precio de venta debe ser mayor al precio de costo.");
        }
    }
}
