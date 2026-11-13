package com.carnitas.api.catalogo.service;

import com.carnitas.api.catalogo.domain.TipoUnidad;

import java.math.BigDecimal;

public record DatosProducto(
        Long categoriaId,
        String nombre,
        String descripcion,
        String sku,
        String imagenUrl,
        TipoUnidad tipoUnidad,
        BigDecimal precioCosto,
        BigDecimal precioVenta,
        BigDecimal stockInicial,
        BigDecimal stockMinimo,
        Boolean permiteCorte,
        Integer tarifaIva) {
}
