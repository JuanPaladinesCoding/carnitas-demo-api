package com.carnitas.api.cashback.web;

import com.carnitas.api.cashback.service.CashbackService;
import com.carnitas.api.cashback.web.dto.MovimientoDTO;
import com.carnitas.api.cashback.web.dto.SaldoDTO;
import com.carnitas.api.shared.web.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/cashback")
@PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
@RequiredArgsConstructor
public class CashbackController {

    private final CashbackService cashbackService;

    @GetMapping("/saldo")
    public ResponseEntity<SaldoDTO> miSaldo(Authentication authentication) {
        BigDecimal saldo = UsuarioAutenticado.id(authentication)
                .map(cashbackService::consultarSaldo)
                .orElse(BigDecimal.ZERO);
        return ResponseEntity.ok(new SaldoDTO(saldo));
    }

    @GetMapping("/historial")
    public ResponseEntity<List<MovimientoDTO>> miHistorial(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100));
        List<MovimientoDTO> movimientos = UsuarioAutenticado.id(authentication)
                .map(id -> cashbackService.historial(id, pageable).map(MovimientoDTO::from).getContent())
                .orElse(List.of());
        return ResponseEntity.ok(movimientos);
    }
}
