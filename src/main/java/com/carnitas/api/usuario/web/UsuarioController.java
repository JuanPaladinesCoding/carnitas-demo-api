package com.carnitas.api.usuario.web;

import com.carnitas.api.shared.web.UsuarioAutenticado;
import com.carnitas.api.usuario.service.UsuarioService;
import com.carnitas.api.usuario.web.dto.ActualizarPerfilRequest;
import com.carnitas.api.usuario.web.dto.CambiarContrasenaRequest;
import com.carnitas.api.usuario.web.dto.PerfilDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/perfil")
    public ResponseEntity<PerfilDTO> miPerfil(Authentication authentication) {
        return UsuarioAutenticado.id(authentication)
                .map(id -> ResponseEntity.ok(PerfilDTO.from(usuarioService.obtenerPorId(id))))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @PutMapping("/perfil")
    public ResponseEntity<PerfilDTO> actualizarPerfil(
            Authentication authentication,
            @Valid @RequestBody ActualizarPerfilRequest request) {
        return UsuarioAutenticado.id(authentication)
                .map(id -> ResponseEntity.ok(PerfilDTO.from(usuarioService.actualizarPerfil(
                        id, request.nombre(), request.apellido(), request.telefono()))))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @PutMapping("/contrasena")
    public ResponseEntity<Void> cambiarContrasena(
            Authentication authentication,
            @Valid @RequestBody CambiarContrasenaRequest request) {
        return UsuarioAutenticado.id(authentication)
                .map(id -> {
                    usuarioService.cambiarContrasena(id, request.contrasenaActual(), request.contrasenaNueva());
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
}
