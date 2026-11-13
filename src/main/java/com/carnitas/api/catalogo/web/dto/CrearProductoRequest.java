package com.carnitas.api.catalogo.web.dto;

import com.carnitas.api.catalogo.domain.TipoUnidad;
import com.carnitas.api.catalogo.service.DatosProducto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CrearProductoRequest(
        @NotNull Long categoriaId,
        @NotBlank String nombre,
        String descripcion,
        @NotBlank String sku,
        String imagenUrl,
        @NotNull TipoUnidad tipoUnidad,
        @NotNull BigDecimal precioCosto,
        @NotNull BigDecimal precioVenta,
        @NotNull BigDecimal stockInicial,
        @NotNull BigDecimal stockMinimo,
        Boolean permiteCorte,
        Integer tarifaIva) {

    public DatosProducto aDatos() {
        return new DatosProducto(categoriaId, nombre, descripcion, sku, imagenUrl, tipoUnidad,
                precioCosto, precioVenta, stockInicial, stockMinimo, permiteCorte, tarifaIva);
    }
}
