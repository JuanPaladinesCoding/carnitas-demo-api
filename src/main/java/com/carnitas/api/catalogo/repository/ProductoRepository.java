package com.carnitas.api.catalogo.repository;

import com.carnitas.api.catalogo.domain.Producto;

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

public interface ProductoRepository extends JpaRepository<Producto, UUID> {

    Page<Producto> findByActivoTrueOrderByCategoriaIdAscNombreAsc(Pageable pageable);

    Page<Producto> findByCategoriaIdAndActivoTrue(Long categoriaId, Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.activo = true AND " +
            "(LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
            " LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :termino, '%')))")
    Page<Producto> buscarEnCatalogoPublico(@Param("termino") String termino, Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE " +
            "(LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
            " LOWER(p.sku) LIKE LOWER(CONCAT('%', :termino, '%')))")
    Page<Producto> buscarParaAdmin(@Param("termino") String termino, Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.stockActual <= p.stockMinimo " +
            "ORDER BY (p.stockActual - p.stockMinimo) ASC")
    List<Producto> findProductosConStockBajo();

    boolean existsBySkuAndIdNot(String sku, UUID id);

    Optional<Producto> findBySku(String sku);

    @Modifying
    @Query("UPDATE Producto p SET p.stockActual = p.stockActual - :cantidad " +
            "WHERE p.id = :id AND p.stockActual >= :cantidad")
    int descontarStockSiHay(@Param("id") UUID id, @Param("cantidad") BigDecimal cantidad);

    @Modifying
    @Query("UPDATE Producto p SET p.stockActual = p.stockActual + :cantidad WHERE p.id = :id")
    void restaurarStock(@Param("id") UUID id, @Param("cantidad") BigDecimal cantidad);
}
