package com.carnitas.api.pedido.service;

import com.carnitas.api.pedido.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
class CodigoPedidoGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final PedidoRepository pedidoRepository;

    String generar() {
        LocalDate hoy = LocalDate.now();
        long correlativo = pedidoRepository.countPedidosDesde(hoy.atStartOfDay()) + 1;
        return String.format("PED-%s-%04d-%s", hoy.format(FORMATO_FECHA), correlativo, sufijo(4));
    }

    private String sufijo(int longitud) {
        StringBuilder sb = new StringBuilder(longitud);
        for (int i = 0; i < longitud; i++) {
            sb.append(ALFABETO.charAt(RANDOM.nextInt(ALFABETO.length())));
        }
        return sb.toString();
    }
}
