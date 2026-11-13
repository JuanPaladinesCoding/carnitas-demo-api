package com.carnitas.api.notificacion.repository;

import com.carnitas.api.notificacion.domain.Notificacion;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    Page<Notificacion> findByUsuarioIdAndLeidoFalseOrderByFechaDesc(
            UUID usuarioId, Pageable pageable);

    long countByUsuarioIdAndLeidoFalse(UUID usuarioId);

    Page<Notificacion> findByUsuarioIdOrderByFechaDesc(UUID usuarioId, Pageable pageable);

    @Modifying
    @Query("UPDATE Notificacion n SET n.leido = true WHERE n.usuario.id = :usuarioId AND n.leido = false")
    void marcarTodasComoLeidas(@Param("usuarioId") UUID usuarioId);
}
