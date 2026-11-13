package com.carnitas.api.pedido.repository;

import com.carnitas.api.pedido.domain.DetallePedido;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

    @Query("SELECT d FROM DetallePedido d JOIN FETCH d.producto WHERE d.pedido.id = :pedidoId")
    List<DetallePedido> findByPedidoIdConProducto(@Param("pedidoId") UUID pedidoId);

    @Query("SELECT COALESCE(SUM(d.cantidadSolicitada * p.precioCosto), 0) " +
            "FROM DetallePedido d JOIN d.producto p WHERE d.pedido.id = :pedidoId")
    BigDecimal calcularCostoPedido(@Param("pedidoId") UUID pedidoId);

    @Query("SELECT d.producto.id, d.producto.nombre, SUM(d.cantidadSolicitada) as totalVendido " +
            "FROM DetallePedido d WHERE d.pedido.estadoPedido = 'ENTREGADO' " +
            "AND d.producto.categoria.id = :categoriaId " +
            "GROUP BY d.producto.id, d.producto.nombre " +
            "ORDER BY totalVendido DESC")
    List<Object[]> findProductosMasVendidosPorCategoria(@Param("categoriaId") Long categoriaId);
}
