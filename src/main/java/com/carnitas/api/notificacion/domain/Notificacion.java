package com.carnitas.api.notificacion.domain;

import com.carnitas.api.usuario.domain.Usuario;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones", indexes = {
        @Index(name = "idx_notif_usuario_leido", columnList = "usuario_id, leido"),
        @Index(name = "idx_notif_fecha", columnList = "fecha")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 25)
    private TipoNotificacion tipo;

    @NotBlank(message = "El mensaje de la notificación no puede estar vacío")
    @Size(max = 500)
    @Column(name = "mensaje", nullable = false, length = 500)
    private String mensaje;

    @Size(max = 36)
    @Column(name = "referencia_id", length = 36)
    private String referenciaId;

    @Column(name = "leido", nullable = false)
    private boolean leido = false;

    @Column(name = "fecha", nullable = false, updatable = false)
    private LocalDateTime fecha;

    @PrePersist
    protected void antesDeInsertar() {
        this.fecha = LocalDateTime.now();
    }
}
