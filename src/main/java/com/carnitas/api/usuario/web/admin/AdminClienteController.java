package com.carnitas.api.usuario.web.admin;

import com.carnitas.api.shared.web.Paginacion;
import com.carnitas.api.usuario.service.UsuarioService;
import com.carnitas.api.usuario.web.dto.ActualizarClienteRequest;
import com.carnitas.api.usuario.web.dto.ClienteDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/usuarios")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminClienteController {

    private final UsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<Page<ClienteDTO>> listar(
            @RequestParam(defaultValue = "") String busqueda,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(usuarioService.listarClientes(busqueda, Paginacion.admin(page, size)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody ActualizarClienteRequest request) {
        return ResponseEntity.ok(ClienteDTO.desde(usuarioService.actualizarPerfil(
                id, request.nombre(), request.apellido(), request.telefono())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> suspender(@PathVariable UUID id) {
        usuarioService.desactivarUsuario(id);
        return ResponseEntity.noContent().build();
    }
}
