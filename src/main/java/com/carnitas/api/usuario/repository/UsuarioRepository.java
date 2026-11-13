package com.carnitas.api.usuario.repository;

import com.carnitas.api.usuario.domain.NombreRol;
import com.carnitas.api.usuario.domain.Usuario;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    Optional<Usuario> findByCorreoElectronicoAndActivoTrue(String correoElectronico);

    boolean existsByCorreoElectronico(String correoElectronico);

    @Query("SELECT u FROM Usuario u JOIN u.roles r WHERE r.nombre = 'ROLE_CUSTOMER' " +
            "AND (:busqueda IS NULL " +
            "OR LOWER(u.nombre) LIKE LOWER(CONCAT('%', CAST(:busqueda AS string), '%')) " +
            "OR LOWER(u.correoElectronico) LIKE LOWER(CONCAT('%', CAST(:busqueda AS string), '%'))) " +
            "ORDER BY u.fechaCreacion DESC")
    Page<Usuario> findClientes(@Param("busqueda") String busqueda, Pageable pageable);

    @Modifying
    @Query("UPDATE Usuario u SET u.saldoCashback = u.saldoCashback + :monto WHERE u.id = :id")
    void actualizarSaldoCashback(@Param("id") UUID id, @Param("monto") BigDecimal monto);

    @Modifying
    @Query("UPDATE Usuario u SET u.saldoCashback = u.saldoCashback - :monto " +
            "WHERE u.id = :id AND u.saldoCashback >= :monto")
    int debitarCashbackSiHay(@Param("id") UUID id, @Param("monto") BigDecimal monto);

    @Query("SELECT DISTINCT u FROM Usuario u JOIN u.roles r WHERE u.activo = true AND r.nombre = :rol")
    List<Usuario> findActivosConRol(@Param("rol") NombreRol rol);

    @Query("SELECT u.saldoCashback FROM Usuario u WHERE u.id = :id")
    Optional<BigDecimal> findSaldoCashbackById(@Param("id") UUID id);
}
