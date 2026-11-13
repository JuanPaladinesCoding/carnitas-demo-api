package com.carnitas.api.notificacion.service;

import com.carnitas.api.catalogo.domain.Producto;
import com.carnitas.api.notificacion.domain.Notificacion;
import com.carnitas.api.notificacion.domain.TipoNotificacion;
import com.carnitas.api.notificacion.repository.NotificacionRepository;
import com.carnitas.api.pedido.domain.Pedido;
import com.carnitas.api.usuario.domain.NombreRol;
import com.carnitas.api.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public void notificarCambioEstado(Pedido pedido) {
        if (pedido.getUsuario() == null) {
            return;
        }

        String codigo = pedido.getCodigoPedido();
        String mensaje = switch (pedido.getEstadoPedido()) {
            case PENDIENTE_PESAJE -> "Tu pedido " + codigo + " fue recibido y está siendo preparado.";
            case PREPARANDO -> "Tu pedido " + codigo + " está siendo cortado y empacado.";
            case LISTO_PARA_ENVIO -> "Tu pedido " + codigo + " está listo y esperando al repartidor.";
            case EN_CAMINO -> "Tu pedido " + codigo + " ya está en camino. 🚚";
            case ENTREGADO -> "Tu pedido " + codigo + " fue entregado. ¡Gracias! Ganaste $"
                    + pedido.getCashbackGenerado() + " de cashback.";
            case CANCELADO -> "Tu pedido " + codigo + " fue cancelado.";
            default -> null;
        };

        if (mensaje != null) {
            Notificacion notificacion = new Notificacion();
            notificacion.setUsuario(pedido.getUsuario());
            notificacion.setTipo(TipoNotificacion.PEDIDO_ACTUALIZADO);
            notificacion.setMensaje(mensaje);
            notificacion.setReferenciaId(pedido.getId().toString());
            notificacionRepository.save(notificacion);
        }
    }

    @Transactional
    public void notificarStockBajo(Producto producto, BigDecimal stockActual) {
        String mensaje = "Stock bajo: '" + producto.getNombre() + "' tiene solo " + stockActual + " "
                + producto.getTipoUnidad().name().toLowerCase() + " disponibles.";

        usuarioRepository.findActivosConRol(NombreRol.ROLE_ADMIN).forEach(admin -> {
            Notificacion alerta = new Notificacion();
            alerta.setUsuario(admin);
            alerta.setTipo(TipoNotificacion.STOCK_BAJO);
            alerta.setMensaje(mensaje);
            alerta.setReferenciaId(producto.getId().toString());
            notificacionRepository.save(alerta);
        });
    }
}
