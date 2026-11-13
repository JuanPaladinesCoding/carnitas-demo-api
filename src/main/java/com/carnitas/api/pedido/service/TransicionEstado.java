package com.carnitas.api.pedido.service;

import com.carnitas.api.pedido.domain.EstadoPedido;

import static com.carnitas.api.pedido.domain.EstadoPedido.CANCELADO;
import static com.carnitas.api.pedido.domain.EstadoPedido.ENTREGADO;
import static com.carnitas.api.pedido.domain.EstadoPedido.EN_CAMINO;
import static com.carnitas.api.pedido.domain.EstadoPedido.LISTO_PARA_ENVIO;
import static com.carnitas.api.pedido.domain.EstadoPedido.PENDIENTE_PESAJE;
import static com.carnitas.api.pedido.domain.EstadoPedido.PREPARANDO;

final class TransicionEstado {

    private TransicionEstado() {
    }

    static void validar(EstadoPedido actual, EstadoPedido nuevo) {
        boolean valida = switch (actual) {
            case RECIBIDO -> nuevo == PENDIENTE_PESAJE || nuevo == CANCELADO;
            case PENDIENTE_PESAJE -> nuevo == PREPARANDO || nuevo == CANCELADO;
            case PREPARANDO -> nuevo == LISTO_PARA_ENVIO || nuevo == CANCELADO;
            case LISTO_PARA_ENVIO -> nuevo == EN_CAMINO || nuevo == CANCELADO;
            case EN_CAMINO -> nuevo == ENTREGADO;
            case ENTREGADO, CANCELADO -> false;
        };

        if (!valida) {
            throw new IllegalStateException("Transición de estado inválida: " + actual + " → " + nuevo);
        }
    }

    static void validarCancelable(EstadoPedido actual) {
        if (actual == EN_CAMINO || actual == ENTREGADO) {
            throw new IllegalStateException("No se puede cancelar un pedido en estado: " + actual);
        }
    }
}
