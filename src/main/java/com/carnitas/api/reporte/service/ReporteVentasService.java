package com.carnitas.api.reporte.service;

import com.carnitas.api.pedido.domain.Pedido;
import com.carnitas.api.pedido.repository.DetallePedidoRepository;
import com.carnitas.api.reporte.domain.ResumenVentasDiario;
import com.carnitas.api.reporte.repository.ResumenVentasDiarioRepository;
import com.carnitas.api.reporte.web.dto.TotalesPeriodoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReporteVentasService {

    private final ResumenVentasDiarioRepository resumenRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    @Transactional
    public void registrarEntrega(Pedido pedido) {
        LocalDate hoy = LocalDate.now();

        BigDecimal costoPedido = detallePedidoRepository.calcularCostoPedido(pedido.getId());
        costoPedido = redondear(costoPedido == null ? BigDecimal.ZERO : costoPedido);

        BigDecimal ingresos = redondear(pedido.getTotalReal() != null
                ? pedido.getTotalReal()
                : pedido.getTotalEstimado());

        ResumenVentasDiario resumen = resumenRepository.findByFecha(hoy).orElseGet(() -> {
            ResumenVentasDiario nuevo = new ResumenVentasDiario();
            nuevo.setFecha(hoy);
            return nuevo;
        });

        resumen.setTotalPedidosEntregados(resumen.getTotalPedidosEntregados() + 1);
        resumen.setTotalIngresos(redondear(resumen.getTotalIngresos().add(ingresos)));
        resumen.setTotalCosto(redondear(resumen.getTotalCosto().add(costoPedido)));
        resumen.setGananciaBruta(redondear(resumen.getTotalIngresos().subtract(resumen.getTotalCosto())));

        if (pedido.getCashbackGenerado() != null) {
            resumen.setCashbackEmitido(redondear(resumen.getCashbackEmitido().add(pedido.getCashbackGenerado())));
        }
        if (pedido.getCashbackUtilizado().compareTo(BigDecimal.ZERO) > 0) {
            resumen.setCashbackRedimido(redondear(resumen.getCashbackRedimido().add(pedido.getCashbackUtilizado())));
        }

        resumenRepository.save(resumen);
    }

    @Transactional(readOnly = true)
    public List<ResumenVentasDiario> resumenEntre(LocalDate inicio, LocalDate fin) {
        return resumenRepository.findByFechaBetweenOrderByFechaAsc(inicio, fin);
    }

    @Transactional(readOnly = true)
    public TotalesPeriodoResponse totalesEntre(LocalDate inicio, LocalDate fin) {
        Object[] r = resumenRepository.calcularTotalesPeriodo(inicio, fin);
        Object[] fila = (r != null && r.length == 1 && r[0] instanceof Object[] anidada) ? anidada : r;
        return TotalesPeriodoResponse.desde(fila);
    }

    private static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
