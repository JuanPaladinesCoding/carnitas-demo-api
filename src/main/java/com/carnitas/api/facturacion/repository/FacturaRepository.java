package com.carnitas.api.facturacion.repository;

import com.carnitas.api.facturacion.domain.Factura;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FacturaRepository extends JpaRepository<Factura, UUID> {

    long count();

    Optional<Factura> findByPedidoId(UUID pedidoId);

    Page<Factura> findAllByOrderByFechaEmisionDesc(Pageable pageable);
}
