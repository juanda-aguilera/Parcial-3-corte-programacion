package com.gitb.juandaaguilera.nominalibre.modelo;

import com.gitb.juandaaguilera.nominalibre.excepciones.NominaException;
import com.gitb.juandaaguilera.nominalibre.excepciones.SalarioInvalidoException;
import java.time.LocalDate;

public class Contratista extends Trabajador {
    public static final double RETENCION = 0.11;

    private double valorContrato;

    public Contratista(String documento, String nombre, LocalDate fechaIngreso, double valorContrato)
            throws NominaException {
        super(documento, nombre, fechaIngreso);
        setValorContrato(valorContrato);
    }

    @Override
    public double calcularPago() {
        return redondear(valorContrato - valorContrato * RETENCION);
    }

    @Override
    public TipoTrabajador getTipo() {
        return TipoTrabajador.CONTRATISTA;
    }

    @Override
    public double getValorBase() {
        return valorContrato;
    }

    public double getValorContrato() {
        return valorContrato;
    }

    public final void setValorContrato(double valorContrato) throws SalarioInvalidoException {
        if (valorContrato < SALARIO_REFERENCIA) {
            throw new SalarioInvalidoException(String.format(
                    "El valor del contrato ($%,.0f) no puede ser menor que el salario de referencia ($%,.0f).",
                    valorContrato, SALARIO_REFERENCIA));
        }
        this.valorContrato = valorContrato;
    }
}
