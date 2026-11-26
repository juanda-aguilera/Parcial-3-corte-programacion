package com.gitb.juandaaguilera.nominalibre.modelo;

import java.time.LocalDate;
import java.time.Period;

public interface Bonificable {
    double PORCENTAJE_POR_ANIO = 0.01;
    double PORCENTAJE_MAXIMO = 0.10;

    double calcularBono(LocalDate fechaLiquidacion);

    static double porcentajeAntiguedad(LocalDate fechaIngreso, LocalDate fechaLiquidacion) {
        int anios = Period.between(fechaIngreso, fechaLiquidacion).getYears();
        if (anios < 0) {
            anios = 0;
        }
        return Math.min(anios * PORCENTAJE_POR_ANIO, PORCENTAJE_MAXIMO);
    }

    static int aniosCompletos(LocalDate fechaIngreso, LocalDate fechaLiquidacion) {
        return Math.max(0, Period.between(fechaIngreso, fechaLiquidacion).getYears());
    }
}
