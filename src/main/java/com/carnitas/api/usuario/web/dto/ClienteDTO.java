package com.carnitas.api.usuario.web.dto;

import com.carnitas.api.usuario.domain.Usuario;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ClienteDTO(
        UUID id,
        String nombre,
        String apellido,
        String correo,
        String telefono,
        BigDecimal cashback,
        LocalDateTime fechaCreacion,
        boolean activo
) {
    public static ClienteDTO desde(Usuario u) {
        return new ClienteDTO(
                u.getId(),
                u.getNombre(),
                u.getApellido(),
                u.getCorreoElectronico(),
                u.getTelefono(),
                u.getSaldoCashback(),
                u.getFechaCreacion(),
                u.isActivo()
        );
    }
}
