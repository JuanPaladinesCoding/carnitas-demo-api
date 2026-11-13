package com.carnitas.api.cashback.service;

import com.carnitas.api.cashback.config.CashbackProperties;
import com.carnitas.api.cashback.domain.CashbackTransaccion;
import com.carnitas.api.cashback.domain.TipoCashback;
import com.carnitas.api.cashback.repository.CashbackTransaccionRepository;
import com.carnitas.api.pedido.domain.MetodoPago;
import com.carnitas.api.pedido.domain.Pedido;
import com.carnitas.api.usuario.domain.Usuario;
import com.carnitas.api.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CashbackService {

    private final CashbackTransaccionRepository transaccionRepository;
    private final UsuarioRepository usuarioRepository;
    private final CashbackProperties properties;

    public BigDecimal calcularGenerado(BigDecimal total) {
        return total.multiply(properties.tasa()).setScale(2, RoundingMode.DOWN);
    }

    @Transactional
    public BigDecimal redimirEnPedido(UUID usuarioId, MetodoPago metodoPago,
                                      BigDecimal montoSolicitado, BigDecimal totalPedido) {
        if (metodoPago == MetodoPago.TARJETA
                || metodoPago == MetodoPago.EFECTIVO
                || metodoPago == MetodoPago.TRANSFERENCIA
                || usuarioId == null
                || montoSolicitado == null
                || montoSolicitado.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal saldoDisponible = consultarSaldo(usuarioId);

        if (montoSolicitado.compareTo(saldoDisponible) > 0) {
            throw new IllegalArgumentException(
                    "Saldo de cashback insuficiente. Disponible: $" + saldoDisponible);
        }

        if (metodoPago == MetodoPago.CASHBACK && montoSolicitado.compareTo(totalPedido) < 0) {
            throw new IllegalArgumentException("El saldo de cashback ($" + montoSolicitado
                    + ") no cubre el total del pedido ($" + totalPedido + ").");
        }

        if (usuarioRepository.debitarCashbackSiHay(usuarioId, montoSolicitado) == 0) {
            throw new IllegalArgumentException(
                    "Saldo de cashback insuficiente. Disponible: $" + saldoDisponible);
        }

        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
        registrar(usuario, null, TipoCashback.REDIMIDO, montoSolicitado,
                "Cashback aplicado en pedido en curso");

        return montoSolicitado;
    }

    @Transactional
    public void acreditarPorEntrega(Pedido pedido) {
        BigDecimal generado = pedido.getCashbackGenerado();
        if (pedido.getUsuario() == null || generado == null || generado.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        usuarioRepository.actualizarSaldoCashback(pedido.getUsuario().getId(), generado);
        registrar(pedido.getUsuario(), pedido, TipoCashback.GANADO, generado,
                porcentajeTasa() + " por pedido " + pedido.getCodigoPedido() + " — $" + pedido.getTotalReal());
    }

    @Transactional
    public void devolverPorCancelacion(Pedido pedido) {
        BigDecimal utilizado = pedido.getCashbackUtilizado();
        if (pedido.getUsuario() == null || utilizado.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        usuarioRepository.actualizarSaldoCashback(pedido.getUsuario().getId(), utilizado);
        registrar(pedido.getUsuario(), pedido, TipoCashback.AJUSTE_ADMIN, utilizado,
                "Devolución de cashback por cancelación de " + pedido.getCodigoPedido());
    }

    @Transactional(readOnly = true)
    public BigDecimal consultarSaldo(UUID usuarioId) {
        return usuarioRepository.findSaldoCashbackById(usuarioId).orElse(BigDecimal.ZERO);
    }

    @Transactional(readOnly = true)
    public Page<CashbackTransaccion> historial(UUID usuarioId, Pageable pageable) {
        return transaccionRepository.findByUsuarioIdOrderByFechaDesc(usuarioId, pageable);
    }

    private void registrar(Usuario usuario, Pedido pedido, TipoCashback tipo,
                           BigDecimal monto, String descripcion) {
        CashbackTransaccion transaccion = new CashbackTransaccion();
        transaccion.setUsuario(usuario);
        transaccion.setPedido(pedido);
        transaccion.setTipo(tipo);
        transaccion.setMonto(monto);
        transaccion.setDescripcion(descripcion);
        transaccionRepository.save(transaccion);
    }

    private String porcentajeTasa() {
        return properties.tasa().multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString() + "%";
    }
}
