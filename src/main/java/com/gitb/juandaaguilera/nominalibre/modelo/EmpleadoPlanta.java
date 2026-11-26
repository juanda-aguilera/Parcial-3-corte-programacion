package com.gitb.juandaaguilera.nominalibre.modelo;

import com.gitb.juandaaguilera.nominalibre.excepciones.NominaException;
import com.gitb.juandaaguilera.nominalibre.excepciones.SalarioInvalidoException;
import java.time.LocalDate;

public class EmpleadoPlanta extends Trabajador implements Bonificable {
    public static final double AUXILIO_TRANSPORTE = 200_000;

    private double salarioBase;

    public EmpleadoPlanta(String documento, String nombre, LocalDate fechaIngreso, double salarioBase)
            throws NominaException {
        super(documento, nombre, fechaIngreso);
        setSalarioBase(salarioBase);
    }

    @Override
    public double calcularPago() {
        double auxilio = salarioBase <= 2 * SALARIO_REFERENCIA ? AUXILIO_TRANSPORTE : 0;
        return redondear(salarioBase + auxilio);
    }

    @Override
    public double calcularBono(LocalDate fechaLiquidacion) {
        return redondear(calcularPago() * Bonificable.porcentajeAntiguedad(getFechaIngreso(), fechaLiquidacion));
    }

    @Override
    public TipoTrabajador getTipo() {
        return TipoTrabajador.PLANTA;
    }

    @Override
    public double getValorBase() {
        return salarioBase;
    }

    public double getSalarioBase() {
        return salarioBase;
    }

    public final void setSalarioBase(double salarioBase) throws SalarioInvalidoException {
        if (salarioBase < SALARIO_REFERENCIA) {
            throw new SalarioInvalidoException(String.format(
                    "El salario base ($%,.0f) no puede ser menor que el salario de referencia ($%,.0f).",
                    salarioBase, SALARIO_REFERENCIA));
        }
        this.salarioBase = salarioBase;
    }
}
