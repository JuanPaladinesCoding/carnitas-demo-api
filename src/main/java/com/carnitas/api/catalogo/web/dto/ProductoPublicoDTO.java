package com.carnitas.api.catalogo.web.dto;

import com.carnitas.api.catalogo.domain.Producto;
import com.carnitas.api.catalogo.domain.TipoUnidad;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductoPublicoDTO(
        UUID id,
        String nombre,
        String descripcion,
        String sku,
        String imagenUrl,
        TipoUnidad tipoUnidad,
        BigDecimal precioVenta,
        BigDecimal stockActual,
        boolean permiteCorte,
        CategoriaResumen categoria
) {
    public record CategoriaResumen(Long id, String nombre, String slug) {}

    public static ProductoPublicoDTO desde(Producto p) {
        var cat = p.getCategoria();
        CategoriaResumen catResumen = (cat != null)
                ? new CategoriaResumen(cat.getId(), cat.getNombre(), cat.getSlug())
                : null;

        return new ProductoPublicoDTO(
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                p.getSku(),
                p.getImagenUrl(),
                p.getTipoUnidad(),
                p.getPrecioVenta(),
                p.getStockActual(),
                p.isPermiteCorte(),
                catResumen
        );
    }
}
