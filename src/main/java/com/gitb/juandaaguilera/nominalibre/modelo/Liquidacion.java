package com.gitb.juandaaguilera.nominalibre.modelo;

import java.time.LocalDate;
import java.time.YearMonth;

public class Liquidacion {
    private int id;
    private final Trabajador trabajador;
    private final YearMonth periodo;
    private final LocalDate fechaLiquidacion;

    public Liquidacion(Trabajador trabajador, YearMonth periodo, LocalDate fechaLiquidacion) {
        this(0, trabajador, periodo, fechaLiquidacion);
    }

    public Liquidacion(int id, Trabajador trabajador, YearMonth periodo, LocalDate fechaLiquidacion) {
        this.id = id;
        this.trabajador = trabajador;
        this.periodo = periodo;
        this.fechaLiquidacion = fechaLiquidacion;
    }

    public double getPago() {
        return trabajador.calcularPago();
    }

    public double getBono() {
        return trabajador.calcularBono(fechaLiquidacion);
    }

    public double getTotal() {
        return trabajador.calcularTotal(fechaLiquidacion);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Trabajador getTrabajador() {
        return trabajador;
    }

    public YearMonth getPeriodo() {
        return periodo;
    }

    public LocalDate getFechaLiquidacion() {
        return fechaLiquidacion;
    }
}
