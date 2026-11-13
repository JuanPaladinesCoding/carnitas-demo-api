package com.carnitas.api.facturacion.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "carnitas.facturacion")
public record FacturacionProperties(
        Emisor emisor,
        @DefaultValue("001") String establecimiento,
        @DefaultValue("001") String puntoEmision) {

    public record Emisor(String ruc, String razonSocial, String direccion) {
    }
}
