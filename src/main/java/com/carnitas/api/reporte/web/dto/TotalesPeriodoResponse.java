package com.carnitas.api.reporte.web.dto;

import java.math.BigDecimal;

public record TotalesPeriodoResponse(
        BigDecimal totalIngresos,
        BigDecimal totalCosto,
        BigDecimal gananciaBruta,
        BigDecimal cashbackEmitido,
        BigDecimal cashbackRedimido,
        long totalPedidos) {

    public static TotalesPeriodoResponse desde(Object[] r) {
        if (r == null) {
            return new TotalesPeriodoResponse(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                    BigDecimal.ZERO, BigDecimal.ZERO, 0L);
        }
        return new TotalesPeriodoResponse(
                aDecimal(r, 0), aDecimal(r, 1), aDecimal(r, 2), aDecimal(r, 3), aDecimal(r, 4), aLong(r, 5));
    }

    private static BigDecimal aDecimal(Object[] r, int i) {
        if (i >= r.length || r[i] == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(r[i].toString());
    }

    private static long aLong(Object[] r, int i) {
        if (i >= r.length || r[i] == null) {
            return 0L;
        }
        return Long.parseLong(r[i].toString().split("\\.")[0]);
    }
}
