package com.carnitas.api.catalogo.repository;

import com.carnitas.api.catalogo.domain.Categoria;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    @Query("SELECT DISTINCT c FROM Categoria c JOIN c.productos p " +
            "WHERE c.activo = true AND p.activo = true " +
            "ORDER BY c.nombre ASC")
    List<Categoria> findAllActivasConProductos();

    List<Categoria> findByActivoTrueOrderByNombreAsc();

    Optional<Categoria> findBySlugAndActivoTrue(String slug);

    boolean existsBySlugAndIdNot(String slug, Long id);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
