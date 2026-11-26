package com.gitb.juandaaguilera.nominalibre.modelo;

import com.gitb.juandaaguilera.nominalibre.excepciones.HorasInvalidasException;
import com.gitb.juandaaguilera.nominalibre.excepciones.NominaException;
import java.time.LocalDate;

public class EmpleadoPorHoras extends Trabajador implements Bonificable {
    public static final int HORAS_ORDINARIAS = 160;
    public static final int HORAS_MAXIMAS = 300;
    public static final double RECARGO_EXTRA = 0.25;

    private double valorHora;
    private int horasMes;

    public EmpleadoPorHoras(String documento, String nombre, LocalDate fechaIngreso,
            double valorHora, int horasMes) throws NominaException {
        super(documento, nombre, fechaIngreso);
        setValorHora(valorHora);
        setHorasMes(horasMes);
    }

    @Override
    public double calcularPago() {
        int ordinarias = Math.min(horasMes, HORAS_ORDINARIAS);
        int extra = Math.max(0, horasMes - HORAS_ORDINARIAS);
        return redondear(ordinarias * valorHora + extra * valorHora * (1 + RECARGO_EXTRA));
    }

    @Override
    public double calcularBono(LocalDate fechaLiquidacion) {
        return redondear(calcularPago() * Bonificable.porcentajeAntiguedad(getFechaIngreso(), fechaLiquidacion));
    }

    @Override
    public TipoTrabajador getTipo() {
        return TipoTrabajador.POR_HORAS;
    }

    @Override
    public double getValorBase() {
        return valorHora;
    }

    @Override
    public int getHorasMes() {
        return horasMes;
    }

    @Override
    public void actualizarHorasMes(int horas) throws HorasInvalidasException {
        setHorasMes(horas);
    }

    public double getValorHora() {
        return valorHora;
    }

    public final void setValorHora(double valorHora) throws HorasInvalidasException {
        if (valorHora <= 0) {
            throw new HorasInvalidasException("El valor de la hora debe ser mayor que 0.");
        }
        this.valorHora = valorHora;
    }

    public final void setHorasMes(int horasMes) throws HorasInvalidasException {
        if (horasMes < 0 || horasMes > HORAS_MAXIMAS) {
            throw new HorasInvalidasException("Las horas trabajadas en el mes deben estar entre 0 y "
                    + HORAS_MAXIMAS + " (se recibieron " + horasMes + ").");
        }
        this.horasMes = horasMes;
    }
}
