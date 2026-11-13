package com.carnitas.api.pedido.domain;

import com.carnitas.api.envio.domain.ZonaEnvio;
import com.carnitas.api.usuario.domain.Usuario;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "pedidos", indexes = {
        @Index(name = "idx_pedido_codigo", columnList = "codigo_pedido", unique = true),
        @Index(name = "idx_pedido_estado", columnList = "estado_pedido"),
        @Index(name = "idx_pedido_usuario", columnList = "usuario_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "UUID")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = true)
    private Usuario usuario;

    @NotBlank(message = "El código de pedido no puede estar vacío")
    @Size(max = 30, message = "El código de pedido no puede superar los 30 caracteres")
    @Column(name = "codigo_pedido", nullable = false, unique = true, length = 30)
    private String codigoPedido;

    @NotBlank(message = "El nombre del cliente no puede estar vacío")
    @Size(max = 200, message = "El nombre del cliente no puede superar los 200 caracteres")
    @Column(name = "nombre_cliente", nullable = false, length = 200)
    private String nombreCliente;

    @NotBlank(message = "El teléfono del cliente no puede estar vacío")
    @Size(max = 20)
    @Column(name = "telefono_cliente", nullable = false, length = 20)
    private String telefonoCliente;

    @Size(max = 500, message = "La dirección no puede superar los 500 caracteres")
    @Column(name = "direccion_entrega", length = 500)
    private String direccionEntrega;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zona_envio_id", nullable = true)
    private ZonaEnvio zonaEnvio;

    @NotNull(message = "El costo de envío no puede ser nulo")
    @DecimalMin(value = "0.00", message = "El costo de envío no puede ser negativo")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "costo_envio", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoEnvio = BigDecimal.ZERO;

    @NotNull(message = "El total estimado no puede ser nulo")
    @DecimalMin(value = "0.00", message = "El total estimado no puede ser negativo")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "total_estimado", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalEstimado;

    @DecimalMin(value = "0.00", message = "El total real no puede ser negativo")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "total_real", precision = 12, scale = 2)
    private BigDecimal totalReal;

    @NotNull
    @DecimalMin(value = "0.00", message = "El cashback utilizado no puede ser negativo")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "cashback_utilizado", nullable = false, precision = 10, scale = 2)
    private BigDecimal cashbackUtilizado = BigDecimal.ZERO;

    @DecimalMin(value = "0.00", message = "El cashback generado no puede ser negativo")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "cashback_generado", precision = 10, scale = 2)
    private BigDecimal cashbackGenerado;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pago", length = 20)
    private MetodoPago metodoPago;

    @Size(max = 100)
    @Column(name = "referencia_pago_payphone", length = 100)
    private String referenciaPagoPayphone;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_pago", length = 15)
    private EstadoPago estadoPago = EstadoPago.PENDIENTE;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_pedido", nullable = false, length = 20)
    private EstadoPedido estadoPedido = EstadoPedido.RECIBIDO;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Size(max = 100)
    @Column(name = "bloque_horario_entrega", length = 100)
    private String bloqueHorarioEntrega;

    @Size(max = 80)
    @Column(name = "idempotency_key", length = 80, unique = true)
    private String idempotencyKey;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    private List<DetallePedido> detalles = new ArrayList<>();

    @PrePersist
    protected void antesDeInsertar() {
        this.fechaCreacion = LocalDateTime.now();
    }
}
