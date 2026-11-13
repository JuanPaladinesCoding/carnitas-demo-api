package com.carnitas.api.catalogo.web.dto;

import com.carnitas.api.catalogo.service.DatosProducto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ActualizarProductoRequest(
        @NotBlank String nombre,
        String descripcion,
        String imagenUrl,
        @NotNull BigDecimal precioCosto,
        @NotNull BigDecimal precioVenta,
        @NotNull BigDecimal stockMinimo,
        Boolean permiteCorte,
        Integer tarifaIva) {

    public DatosProducto aDatos() {
        return new DatosProducto(null, nombre, descripcion, null, imagenUrl, null,
                precioCosto, precioVenta, null, stockMinimo, permiteCorte, tarifaIva);
    }
}
