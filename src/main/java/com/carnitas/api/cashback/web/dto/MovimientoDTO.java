package com.carnitas.api.cashback.web.dto;

import com.carnitas.api.cashback.domain.CashbackTransaccion;
import com.carnitas.api.cashback.domain.TipoCashback;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimientoDTO(LocalDateTime fecha, String descripcion, BigDecimal monto, String tipo) {

    public static MovimientoDTO from(CashbackTransaccion t) {
        boolean esCredito = switch (t.getTipo()) {
            case GANADO -> true;
            case REDIMIDO -> false;
            case AJUSTE_ADMIN -> t.getMonto().compareTo(BigDecimal.ZERO) >= 0;
        };
        return new MovimientoDTO(t.getFecha(), t.getDescripcion(), t.getMonto().abs(),
                esCredito ? "CREDITO" : "DEBITO");
    }
}
