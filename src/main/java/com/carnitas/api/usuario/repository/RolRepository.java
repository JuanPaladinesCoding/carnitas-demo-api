package com.carnitas.api.usuario.repository;

import com.carnitas.api.usuario.domain.NombreRol;
import com.carnitas.api.usuario.domain.Rol;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {

    Optional<Rol> findByNombre(NombreRol nombre);
}
