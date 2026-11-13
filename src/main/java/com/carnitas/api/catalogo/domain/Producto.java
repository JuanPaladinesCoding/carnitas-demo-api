package com.carnitas.api.catalogo.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "productos", indexes = {
        @Index(name = "idx_producto_sku", columnList = "sku", unique = true),
        @Index(name = "idx_producto_categoria", columnList = "categoria_id"),
        @Index(name = "idx_producto_activo_categoria", columnList = "activo, categoria_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "UUID")
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @NotBlank(message = "El nombre del producto no puede estar vacío")
    @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres")
    @Column(name = "descripcion", length = 1000)
    private String descripcion;

    @NotBlank(message = "El SKU no puede estar vacío")
    @Size(max = 80, message = "El SKU no puede superar los 80 caracteres")
    @Column(name = "sku", nullable = false, unique = true, length = 80)
    private String sku;

    @Column(name = "imagen_url", length = 500)
    private String imagenUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_unidad", nullable = false, length = 10)
    private TipoUnidad tipoUnidad;

    @NotNull(message = "El precio de costo no puede ser nulo")
    @DecimalMin(value = "0.00", inclusive = false, message = "El precio de costo debe ser mayor a cero")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "precio_costo", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioCosto;

    @NotNull(message = "El precio de venta no puede ser nulo")
    @DecimalMin(value = "0.00", inclusive = false, message = "El precio de venta debe ser mayor a cero")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "precio_venta", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioVenta;

    @NotNull(message = "El stock actual no puede ser nulo")
    @DecimalMin(value = "0.000", message = "El stock no puede ser negativo")
    @Digits(integer = 8, fraction = 3)
    @Column(name = "stock_actual", nullable = false, precision = 11, scale = 3)
    private BigDecimal stockActual;

    @NotNull(message = "El stock mínimo no puede ser nulo")
    @DecimalMin(value = "0.000", message = "El stock mínimo no puede ser negativo")
    @Digits(integer = 8, fraction = 3)
    @Column(name = "stock_minimo", nullable = false, precision = 11, scale = 3)
    private BigDecimal stockMinimo;

    @Column(name = "permite_corte", nullable = false, columnDefinition = "boolean default true")
    private boolean permiteCorte = true;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;
    @NotNull(message = "La tarifa de IVA no puede ser nula")
    @Min(value = 0, message = "La tarifa de IVA no puede ser negativa")
    @Column(name = "tarifa_iva", nullable = false, columnDefinition = "integer default 0")
    private Integer tarifaIva = 0;
}
