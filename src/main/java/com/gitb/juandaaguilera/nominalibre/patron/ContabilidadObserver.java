package com.gitb.juandaaguilera.nominalibre.patron;

import com.gitb.juandaaguilera.nominalibre.modelo.Liquidacion;

public class ContabilidadObserver implements LiquidacionObserver {
    private double totalSesion;
    private int cantidadPagos;

    @Override
    public void pagoLiquidado(Liquidacion liquidacion) {
        totalSesion += liquidacion.getTotal();
        cantidadPagos++;
    }

    public double getTotalSesion() {
        return totalSesion;
    }

    public int getCantidadPagos() {
        return cantidadPagos;
    }

    public String resumen() {
        return String.format("Pagos liquidados en la sesión: %d%nTotal liquidado en la sesión: $%,.0f",
                cantidadPagos, totalSesion);
    }
}
