package com.carnitas.api.catalogo.service;

import com.carnitas.api.catalogo.domain.Categoria;
import com.carnitas.api.catalogo.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private static final long SIN_ID = -1L;

    private final CategoriaRepository categoriaRepository;

    @Transactional(readOnly = true)
    public List<Categoria> listarPublicas() {
        return categoriaRepository.findAllActivasConProductos();
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarActivas() {
        return categoriaRepository.findByActivoTrueOrderByNombreAsc();
    }

    @Transactional
    public Categoria crear(String nombre, String descripcion) {
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, SIN_ID)) {
            throw new IllegalArgumentException("Ya existe una categoría con el nombre: " + nombre);
        }

        String slug = generarSlug(nombre);
        validarSlugDisponible(slug, SIN_ID);

        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setDescripcion(descripcion);
        categoria.setSlug(slug);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria actualizar(Long id, String nombre, String descripcion) {
        Categoria categoria = buscar(id);

        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new IllegalArgumentException("Ya existe otra categoría con el nombre: " + nombre);
        }

        categoria.setNombre(nombre);
        categoria.setDescripcion(descripcion);

        String nuevoSlug = generarSlug(nombre);
        if (!nuevoSlug.equals(categoria.getSlug())) {
            validarSlugDisponible(nuevoSlug, id);
            categoria.setSlug(nuevoSlug);
        }

        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void desactivar(Long id) {
        Categoria categoria = buscar(id);
        categoria.setActivo(false);
        categoriaRepository.save(categoria);
    }

    @Transactional(readOnly = true)
    public Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada con ID: " + id));
    }

    private void validarSlugDisponible(String slug, Long idExcluir) {
        if (categoriaRepository.existsBySlugAndIdNot(slug, idExcluir)) {
            throw new IllegalArgumentException("El slug '" + slug + "' ya está en uso por otra categoría.");
        }
    }

    private static String generarSlug(String nombre) {
        return Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("[\\p{InCombiningDiacriticalMarks}]", "")
                .toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("[\\s]+", "-");
    }
}
