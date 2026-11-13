package com.carnitas.api.facturacion.web.dto;

import com.carnitas.api.usuario.domain.TipoIdentificacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegenerarFacturaRequest(
        @NotNull(message = "El tipo de identificación es obligatorio")
        TipoIdentificacion tipoIdentificacion,

        @NotBlank(message = "El número de identificación es obligatorio")
        String numeroIdentificacion,

        @NotBlank(message = "La razón social / nombre es obligatorio")
        String razonSocial,

        String direccion,
        String correo) {
}
