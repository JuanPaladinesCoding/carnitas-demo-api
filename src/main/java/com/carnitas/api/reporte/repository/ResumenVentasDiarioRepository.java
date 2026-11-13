package com.carnitas.api.reporte.repository;

import com.carnitas.api.reporte.domain.ResumenVentasDiario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ResumenVentasDiarioRepository extends JpaRepository<ResumenVentasDiario, Long> {

    Optional<ResumenVentasDiario> findByFecha(LocalDate fecha);

    List<ResumenVentasDiario> findByFechaBetweenOrderByFechaAsc(
            LocalDate inicio, LocalDate fin);

    @Query("SELECT SUM(r.totalIngresos), SUM(r.totalCosto), SUM(r.gananciaBruta), " +
            "SUM(r.cashbackEmitido), SUM(r.cashbackRedimido), " +
            "SUM(r.totalPedidosEntregados), SUM(r.totalPedidosCancelados) " +
            "FROM ResumenVentasDiario r WHERE r.fecha BETWEEN :inicio AND :fin")
    Object[] calcularTotalesPeriodo(
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin);
}
