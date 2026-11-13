package com.carnitas.api.pedido.repository;

import com.carnitas.api.pedido.domain.EstadoPedido;
import com.carnitas.api.pedido.domain.Pedido;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface PedidoRepository extends JpaRepository<Pedido, UUID> {

    @Query("SELECT p FROM Pedido p WHERE (:estado IS NULL OR p.estadoPedido = :estado) " +
            "ORDER BY p.fechaCreacion DESC")
    Page<Pedido> findByEstadoOptional(@Param("estado") EstadoPedido estado, Pageable pageable);

    Page<Pedido> findByUsuarioIdOrderByFechaCreacionDesc(UUID usuarioId, Pageable pageable);

    Optional<Pedido> findByCodigoPedido(String codigoPedido);

    @Query("SELECT DISTINCT p FROM Pedido p " +
            "LEFT JOIN FETCH p.zonaEnvio " +
            "LEFT JOIN FETCH p.detalles " +
            "WHERE p.idempotencyKey = :idempotencyKey")
    Optional<Pedido> findByIdempotencyKey(@Param("idempotencyKey") String idempotencyKey);

    @Query("SELECT p FROM Pedido p WHERE p.fechaCreacion >= :inicioDia " +
            "AND p.estadoPedido NOT IN ('ENTREGADO', 'CANCELADO') " +
            "ORDER BY p.fechaCreacion ASC")
    java.util.List<Pedido> findPedidosActivosDelDia(@Param("inicioDia") LocalDateTime inicioDia);

    long countByEstadoPedido(EstadoPedido estado);

    @Query("SELECT COUNT(p) FROM Pedido p WHERE p.fechaCreacion >= :inicioDia")
    long countPedidosDesde(@Param("inicioDia") LocalDateTime inicioDia);

    @Query("SELECT p FROM Pedido p WHERE p.estadoPedido = 'ENTREGADO' " +
            "AND p.fechaCreacion BETWEEN :inicio AND :fin")
    java.util.List<Pedido> findEntregadosEntreFechas(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);
}
