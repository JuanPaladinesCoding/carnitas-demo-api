package com.carnitas.api.envio.domain;

import com.carnitas.api.pedido.domain.Pedido;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "zonas_envio")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZonaEnvio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre de la zona no puede estar vacío")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    @Column(name = "nombre_zona", nullable = false, length = 100)
    private String nombreZona;

    @NotNull(message = "El costo base de envío no puede ser nulo")
    @DecimalMin(value = "0.00", message = "El costo de envío no puede ser negativo")
    @Digits(integer = 6, fraction = 2)
    @Column(name = "costo_base", nullable = false, precision = 8, scale = 2)
    private BigDecimal costoBase;

    @DecimalMin(value = "0.00", message = "La compra mínima para envío gratis no puede ser negativa")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "compra_minima_envio_gratis", precision = 10, scale = 2)
    private BigDecimal compraMinimaEnvioGratis;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @JsonIgnore
    @OneToMany(mappedBy = "zonaEnvio", fetch = FetchType.LAZY)
    private List<Pedido> pedidos = new ArrayList<>();
}
