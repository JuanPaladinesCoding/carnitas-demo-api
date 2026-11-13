package com.carnitas.api.usuario.service;

import com.carnitas.api.usuario.domain.NombreRol;
import com.carnitas.api.usuario.domain.Rol;
import com.carnitas.api.usuario.domain.TipoIdentificacion;
import com.carnitas.api.usuario.domain.Usuario;
import com.carnitas.api.usuario.repository.RolRepository;
import com.carnitas.api.usuario.repository.UsuarioRepository;
import com.carnitas.api.usuario.web.dto.ClienteDTO;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Transactional
    public Usuario registrarCliente(String nombre, String apellido,
                                    String correo, String contrasenaPlana,
                                    String telefono, String numeroIdentificacion) {
        if (usuarioRepository.existsByCorreoElectronico(correo)) {
            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado: " + correo);
        }

        Rol rolCliente = rolRepository.findByNombre(NombreRol.ROLE_CUSTOMER)
                .orElseThrow(() -> new IllegalStateException(
                        "Rol ROLE_CUSTOMER no encontrado. Ejecuta el seeder inicial."));

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNombre(nombre);
        nuevoUsuario.setApellido(apellido);
        nuevoUsuario.setCorreoElectronico(correo);
        nuevoUsuario.setTelefono(telefono);
        nuevoUsuario.setContrasenaHash(passwordEncoder.encode(contrasenaPlana));
        nuevoUsuario.setRoles(Set.of(rolCliente));
        if (numeroIdentificacion != null && !numeroIdentificacion.isBlank()) {
            nuevoUsuario.setNumeroIdentificacion(numeroIdentificacion.trim());
            nuevoUsuario.setTipoIdentificacion(TipoIdentificacion.CEDULA);
        }

        return usuarioRepository.save(nuevoUsuario);
    }

    @Transactional(readOnly = true)
    public Page<ClienteDTO> listarClientes(String busqueda, Pageable pageable) {
        String filtro = (busqueda == null || busqueda.isBlank()) ? null : busqueda;
        return usuarioRepository.findClientes(filtro, pageable)
                .map(ClienteDTO::desde);
    }

    @Transactional(readOnly = true)
    public Usuario obtenerPorId(UUID id) {
        return usuarioRepository.findById(id)
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario no encontrado con ID: " + id));
    }

    @Transactional
    public void desactivarUsuario(UUID id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario no encontrado con ID: " + id));
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario actualizarPerfil(UUID id, String nombre,
                                    String apellido, String telefono) {
        Usuario usuario = obtenerPorId(id);
        usuario.setNombre(nombre);
        usuario.setApellido(apellido);
        usuario.setTelefono(telefono);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void cambiarContrasena(UUID id, String contrasenaActual,
                                  String contrasenaNueva) {
        Usuario usuario = obtenerPorId(id);

        if (!passwordEncoder.matches(contrasenaActual, usuario.getContrasenaHash())) {
            throw new IllegalArgumentException("La contraseña actual es incorrecta.");
        }

        usuario.setContrasenaHash(passwordEncoder.encode(contrasenaNueva));
        usuarioRepository.save(usuario);
    }
}
