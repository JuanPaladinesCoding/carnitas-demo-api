package com.carnitas.api.facturacion.domain;

import com.carnitas.api.usuario.domain.TipoIdentificacion;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "facturas", indexes = {
        @Index(name = "idx_factura_numero", columnList = "numero_factura", unique = true),
        @Index(name = "idx_factura_pedido", columnList = "pedido_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "UUID")
    private UUID id;

    @Column(name = "numero_factura", nullable = false, unique = true, length = 20)
    private String numeroFactura;

    @Column(name = "fecha_emision", nullable = false, updatable = false)
    private LocalDateTime fechaEmision;

    @Column(name = "emisor_ruc", nullable = false, length = 13)
    private String emisorRuc;

    @Column(name = "emisor_razon_social", nullable = false, length = 200)
    private String emisorRazonSocial;

    @Column(name = "emisor_direccion", length = 300)
    private String emisorDireccion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_identificacion", nullable = false, length = 20)
    private TipoIdentificacion tipoIdentificacion;

    @Column(name = "numero_identificacion", nullable = false, length = 20)
    private String numeroIdentificacion;

    @Column(name = "razon_social_comprador", nullable = false, length = 200)
    private String razonSocialComprador;

    @Column(name = "direccion_comprador", length = 300)
    private String direccionComprador;

    @Column(name = "correo_comprador", length = 180)
    private String correoComprador;

    @Column(name = "subtotal_0", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal0 = BigDecimal.ZERO;

    @Column(name = "subtotal_15", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal15 = BigDecimal.ZERO;

    @Column(name = "total_iva", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalIva = BigDecimal.ZERO;

    @Column(name = "total", nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = "forma_pago", length = 30)
    private String formaPago;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoFactura estado = EstadoFactura.EMITIDA;

    @Column(name = "pedido_id", columnDefinition = "UUID")
    private UUID pedidoId;

    @Column(name = "codigo_pedido", length = 40)
    private String codigoPedido;

    @Column(name = "clave_acceso", length = 49)
    private String claveAcceso;

    @Column(name = "numero_autorizacion", length = 49)
    private String numeroAutorizacion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_sri", nullable = false, length = 20)
    private EstadoSri estadoSri = EstadoSri.NO_ENVIADA;

    @Column(name = "fecha_autorizacion")
    private LocalDateTime fechaAutorizacion;

    @OneToMany(mappedBy = "factura", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetalleFactura> detalles = new ArrayList<>();

    @PrePersist
    protected void antesDeInsertar() {
        if (this.fechaEmision == null) {
            this.fechaEmision = LocalDateTime.now();
        }
    }
}
