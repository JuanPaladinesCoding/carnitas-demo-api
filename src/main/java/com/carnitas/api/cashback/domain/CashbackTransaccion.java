package com.carnitas.api.cashback.domain;

import com.carnitas.api.pedido.domain.Pedido;
import com.carnitas.api.usuario.domain.Usuario;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cashback_transacciones", indexes = {
        @Index(name = "idx_cashback_usuario", columnList = "usuario_id"),
        @Index(name = "idx_cashback_pedido", columnList = "pedido_id"),
        @Index(name = "idx_cashback_fecha", columnList = "fecha")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CashbackTransaccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, updatable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = true, updatable = false)
    private Pedido pedido;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, updatable = false, length = 15)
    private TipoCashback tipo;

    @NotNull(message = "El monto del cashback no puede ser nulo")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a cero")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "monto", nullable = false, updatable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Size(max = 300)
    @Column(name = "descripcion", updatable = false, length = 300)
    private String descripcion;

    @Column(name = "fecha", nullable = false, updatable = false)
    private LocalDateTime fecha;

    @PrePersist
    protected void antesDeInsertar() {
        this.fecha = LocalDateTime.now();
    }
}
