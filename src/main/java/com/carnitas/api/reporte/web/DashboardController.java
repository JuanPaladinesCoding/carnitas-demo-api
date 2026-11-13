package com.carnitas.api.reporte.web;

import com.carnitas.api.catalogo.domain.Producto;
import com.carnitas.api.inventario.service.InventarioService;
import com.carnitas.api.pedido.service.PedidoService;
import com.carnitas.api.pedido.web.dto.PedidoResponse;
import com.carnitas.api.reporte.domain.ResumenVentasDiario;
import com.carnitas.api.reporte.service.ReporteVentasService;
import com.carnitas.api.reporte.web.dto.TotalesPeriodoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class DashboardController {

    private final PedidoService pedidoService;
    private final InventarioService inventarioService;
    private final ReporteVentasService reporteVentasService;

    @GetMapping("/pedidos-activos")
    public ResponseEntity<List<PedidoResponse>> pedidosActivosHoy() {
        return ResponseEntity.ok(pedidoService.obtenerPedidosActivosHoy());
    }

    @GetMapping("/alertas-stock")
    public ResponseEntity<List<Producto>> alertasStock() {
        return ResponseEntity.ok(inventarioService.obtenerAlertas());
    }

    @GetMapping("/ventas")
    public ResponseEntity<List<ResumenVentasDiario>> resumenVentas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(reporteVentasService.resumenEntre(inicio, fin));
    }

    @GetMapping("/ventas/totales")
    public ResponseEntity<TotalesPeriodoResponse> totalesPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(reporteVentasService.totalesEntre(inicio, fin));
    }
}
