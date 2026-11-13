package com.carnitas.api.inventario.repository;

import com.carnitas.api.inventario.domain.Merma;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface MermaRepository extends JpaRepository<Merma, Long> {

    Page<Merma> findByProductoIdOrderByFechaDesc(UUID productoId, Pageable pageable);

    Page<Merma> findAllByOrderByFechaDesc(Pageable pageable);

    @Query("SELECT m FROM Merma m WHERE m.fecha BETWEEN :inicio AND :fin " +
            "ORDER BY m.fecha DESC")
    List<Merma> findEntreFechas(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);

    @Query("SELECT COALESCE(SUM(m.cantidadPerdida * p.precioCosto), 0) " +
            "FROM Merma m JOIN m.producto p " +
            "WHERE m.fecha BETWEEN :inicio AND :fin")
    BigDecimal calcularPerdidaEconomica(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);
}
