package com.carnitas.api.shared.web;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public final class Paginacion {

    public static final int MAX_SIZE_PUBLICO = 50;
    public static final int MAX_SIZE_ADMIN = 100;

    private Paginacion() {
    }

    public static Pageable publica(int page, int size) {
        return construir(page, size, MAX_SIZE_PUBLICO);
    }

    public static Pageable admin(int page, int size) {
        return construir(page, size, MAX_SIZE_ADMIN);
    }

    public static Pageable construir(int page, int size, int maxSize) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), maxSize));
    }
}
