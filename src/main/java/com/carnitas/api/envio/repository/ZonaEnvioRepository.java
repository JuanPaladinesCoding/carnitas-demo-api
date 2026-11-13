package com.carnitas.api.envio.repository;

import com.carnitas.api.envio.domain.ZonaEnvio;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ZonaEnvioRepository extends JpaRepository<ZonaEnvio, Long> {

    List<ZonaEnvio> findByActivoTrueOrderByNombreZonaAsc();

    Optional<ZonaEnvio> findByIdAndActivoTrue(Long id);
}
