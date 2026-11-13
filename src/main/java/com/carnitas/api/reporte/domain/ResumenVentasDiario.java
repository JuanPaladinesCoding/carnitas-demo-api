package com.carnitas.api.reporte.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "resumen_ventas_diario", indexes = {
        @Index(name = "idx_resumen_fecha", columnList = "fecha", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResumenVentasDiario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La fecha del resumen no puede ser nula")
    @Column(name = "fecha", nullable = false, unique = true)
    private LocalDate fecha;

    @NotNull
    @Min(value = 0)
    @Column(name = "total_pedidos_entregados", nullable = false)
    private Integer totalPedidosEntregados = 0;

    @NotNull
    @Min(value = 0)
    @Column(name = "total_pedidos_cancelados", nullable = false)
    private Integer totalPedidosCancelados = 0;

    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 12, fraction = 2)
    @Column(name = "total_ingresos", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalIngresos = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 12, fraction = 2)
    @Column(name = "total_costo", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalCosto = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 12, fraction = 2)
    @Column(name = "ganancia_bruta", nullable = false, precision = 14, scale = 2)
    private BigDecimal gananciaBruta = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "cashback_emitido", nullable = false, precision = 12, scale = 2)
    private BigDecimal cashbackEmitido = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "cashback_redimido", nullable = false, precision = 12, scale = 2)
    private BigDecimal cashbackRedimido = BigDecimal.ZERO;
}
