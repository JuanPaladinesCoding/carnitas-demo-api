package com.carnitas.api.usuario.web.dto;

import com.carnitas.api.usuario.domain.Usuario;

import java.math.BigDecimal;
import java.util.UUID;

public record PerfilDTO(
        UUID id,
        String nombre,
        String apellido,
        String nombreCompleto,
        String correo,
        String telefono,
        BigDecimal cashback) {

    public static PerfilDTO from(Usuario u) {
        String nombre = u.getNombre() != null ? u.getNombre() : "";
        String apellido = u.getApellido() != null ? u.getApellido() : "";
        return new PerfilDTO(u.getId(), nombre, apellido, (nombre + " " + apellido).trim(),
                u.getCorreoElectronico(), u.getTelefono(), u.getSaldoCashback());
    }
}
