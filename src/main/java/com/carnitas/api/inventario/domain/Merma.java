package com.carnitas.api.inventario.domain;

import com.carnitas.api.catalogo.domain.Producto;
import com.carnitas.api.usuario.domain.Usuario;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "mermas", indexes = {
        @Index(name = "idx_merma_producto", columnList = "producto_id"),
        @Index(name = "idx_merma_usuario", columnList = "usuario_id"),
        @Index(name = "idx_merma_fecha", columnList = "fecha")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Merma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @NotNull(message = "La cantidad perdida no puede ser nula")
    @DecimalMin(value = "0.001", message = "La cantidad perdida debe ser mayor a cero")
    @Digits(integer = 8, fraction = 3)
    @Column(name = "cantidad_perdida", nullable = false, precision = 11, scale = 3)
    private BigDecimal cantidadPerdida;

    @NotBlank(message = "El motivo de la merma es obligatorio")
    @Size(max = 500, message = "El motivo no puede superar los 500 caracteres")
    @Column(name = "motivo", nullable = false, length = 500)
    private String motivo;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = true)
    private Usuario registradoPor;

    @PrePersist
    protected void antesDeInsertar() {
        if (this.fecha == null) {
            this.fecha = LocalDateTime.now();
        }
    }
}
