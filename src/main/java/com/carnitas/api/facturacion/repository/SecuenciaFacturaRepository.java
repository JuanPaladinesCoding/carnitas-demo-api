package com.carnitas.api.facturacion.repository;

import com.carnitas.api.facturacion.domain.SecuenciaFactura;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface SecuenciaFacturaRepository extends JpaRepository<SecuenciaFactura, Integer> {

    @Modifying
    @Query("UPDATE SecuenciaFactura s SET s.ultimoNumero = s.ultimoNumero + 1 WHERE s.id = 1")
    void incrementar();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SecuenciaFactura s WHERE s.id = 1")
    SecuenciaFactura obtenerConBloqueo();
}
