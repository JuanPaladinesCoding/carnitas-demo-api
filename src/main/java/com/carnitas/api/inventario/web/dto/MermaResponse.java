package com.carnitas.api.inventario.web.dto;

import com.carnitas.api.inventario.domain.Merma;
import com.carnitas.api.usuario.domain.Usuario;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record MermaResponse(
        Long id,
        UUID productoId,
        String productoNombre,
        String sku,
        BigDecimal cantidad,
        String motivo,
        LocalDateTime fecha,
        String registradoPor) {

    public static MermaResponse de(Merma merma) {
        Usuario usuario = merma.getRegistradoPor();
        return new MermaResponse(
                merma.getId(),
                merma.getProducto().getId(),
                merma.getProducto().getNombre(),
                merma.getProducto().getSku(),
                merma.getCantidadPerdida(),
                merma.getMotivo(),
                merma.getFecha(),
                usuario == null ? null : usuario.getNombre() + " " + usuario.getApellido());
    }
}
