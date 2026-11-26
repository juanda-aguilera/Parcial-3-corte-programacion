package com.gitb.juandaaguilera.nominalibre.persistencia;

import com.gitb.juandaaguilera.nominalibre.modelo.TipoTrabajador;

public class ResumenNomina {
    private final TipoTrabajador tipo;
    private final int cantidad;
    private final double totalPago;
    private final double totalBono;
    private final double total;

    public ResumenNomina(TipoTrabajador tipo, int cantidad, double totalPago, double totalBono, double total) {
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.totalPago = totalPago;
        this.totalBono = totalBono;
        this.total = total;
    }

    public TipoTrabajador getTipo() {
        return tipo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getTotalPago() {
        return totalPago;
    }

    public double getTotalBono() {
        return totalBono;
    }

    public double getTotal() {
        return total;
    }
}
