package com.carnitas.api.envio.service;

import com.carnitas.api.envio.domain.ZonaEnvio;
import com.carnitas.api.envio.repository.ZonaEnvioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ZonaEnvioService {

    private final ZonaEnvioRepository zonaEnvioRepository;

    @Transactional(readOnly = true)
    public List<ZonaEnvio> listarActivas() {
        return zonaEnvioRepository.findByActivoTrueOrderByNombreZonaAsc();
    }
}
