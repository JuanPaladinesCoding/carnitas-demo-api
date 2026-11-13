package com.carnitas.api.shared.web;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class UsuarioAutenticado {

    private UsuarioAutenticado() {
    }

    public static Optional<UUID> id(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(authentication.getName()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public static boolean tieneAlgunRol(Authentication authentication, String... roles) {
        if (authentication == null) {
            return false;
        }
        Set<String> buscados = Set.of(roles);
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(buscados::contains);
    }
}
