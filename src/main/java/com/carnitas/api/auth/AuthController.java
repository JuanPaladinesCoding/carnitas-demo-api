package com.carnitas.api.auth;

import com.carnitas.api.auth.dto.LoginRequest;
import com.carnitas.api.auth.dto.RegistroRequest;
import com.carnitas.api.security.JwtService;
import com.carnitas.api.usuario.domain.Usuario;
import com.carnitas.api.usuario.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/registro")
    public ResponseEntity<Map<String, Object>> registrar(@Valid @RequestBody RegistroRequest request) {
        Usuario nuevo = usuarioService.registrarCliente(
                request.nombre(),
                request.apellido(),
                request.correo(),
                request.contrasena(),
                request.telefono(),
                request.cedula());

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "mensaje", "Usuario registrado exitosamente.",
                "id", nuevo.getId().toString(),
                "correo", nuevo.getCorreoElectronico()));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.correo(), request.contrasena()));

        String rol = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_CUSTOMER");

        return ResponseEntity.ok(Map.of(
                "token", jwtService.generarToken(auth.getName(), rol),
                "tipo", "Bearer",
                "rol", rol));
    }
}
