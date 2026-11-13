package com.carnitas.api.pedido.domain;

import com.carnitas.api.catalogo.domain.Producto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "detalles_pedido", indexes = {
        @Index(name = "idx_detalle_pedido_id", columnList = "pedido_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DetallePedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @NotNull(message = "La cantidad solicitada no puede ser nula")
    @DecimalMin(value = "0.001", message = "La cantidad debe ser mayor a cero")
    @Digits(integer = 8, fraction = 3)
    @Column(name = "cantidad_solicitada", nullable = false, precision = 11, scale = 3)
    private BigDecimal cantidadSolicitada;

    @DecimalMin(value = "0.001", message = "El peso real debe ser mayor a cero")
    @Digits(integer = 8, fraction = 3)
    @Column(name = "cantidad_real", precision = 11, scale = 3)
    private BigDecimal cantidadReal;

    @JsonIgnore
    public BigDecimal getCantidadEfectiva() {
        return cantidadReal != null ? cantidadReal : cantidadSolicitada;
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "grosor_corte", length = 10)
    private GrosorCorte grosorCorte;

    @NotNull(message = "El precio unitario al momento de la compra es obligatorio")
    @DecimalMin(value = "0.00", inclusive = false, message = "El precio unitario debe ser mayor a cero")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "precio_unitario_momento_compra",
            nullable = false,
            updatable = false,
            precision = 12,
            scale = 2)
    private BigDecimal precioUnitarioMomentoCompra;

    @NotNull(message = "El subtotal no puede ser nulo")
    @DecimalMin(value = "0.00", message = "El subtotal no puede ser negativo")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;
}
