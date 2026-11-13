package com.carnitas.api.cashback.repository;

import com.carnitas.api.cashback.domain.CashbackTransaccion;
import com.carnitas.api.cashback.domain.TipoCashback;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.UUID;

public interface CashbackTransaccionRepository extends JpaRepository<CashbackTransaccion, Long> {

    Page<CashbackTransaccion> findByUsuarioIdOrderByFechaDesc(UUID usuarioId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(CASE WHEN t.tipo = 'GANADO' THEN t.monto " +
            "WHEN t.tipo = 'REDIMIDO' THEN -t.monto " +
            "ELSE t.monto END), 0) " +
            "FROM CashbackTransaccion t WHERE t.usuario.id = :usuarioId")
    BigDecimal calcularSaldoDesdeHistorial(@Param("usuarioId") UUID usuarioId);

    @Query("SELECT COALESCE(SUM(t.monto), 0) FROM CashbackTransaccion t " +
            "WHERE t.tipo = :tipo AND t.fecha >= :inicio AND t.fecha < :fin")
    BigDecimal sumarPorTipoEnPeriodo(
            @Param("tipo") TipoCashback tipo,
            @Param("inicio") java.time.LocalDateTime inicio,
            @Param("fin") java.time.LocalDateTime fin);
}
