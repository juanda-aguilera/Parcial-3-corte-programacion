package com.gitb.juandaaguilera.nominalibre.modelo;

import com.gitb.juandaaguilera.nominalibre.excepciones.DatoInvalidoException;
import com.gitb.juandaaguilera.nominalibre.excepciones.DocumentoInvalidoException;
import com.gitb.juandaaguilera.nominalibre.excepciones.HorasInvalidasException;
import com.gitb.juandaaguilera.nominalibre.excepciones.NominaException;
import java.time.LocalDate;

public abstract class Trabajador {
    public static final double SALARIO_REFERENCIA = 1_400_000;

    private String documento;
    private String nombre;
    private LocalDate fechaIngreso;

    protected Trabajador(String documento, String nombre, LocalDate fechaIngreso) throws NominaException {
        setDocumento(documento);
        setNombre(nombre);
        setFechaIngreso(fechaIngreso);
    }

    public abstract double calcularPago();

    public abstract TipoTrabajador getTipo();

    public abstract double getValorBase();

    public double calcularBono(LocalDate fechaLiquidacion) {
        return 0;
    }

    public double calcularTotal(LocalDate fechaLiquidacion) {
        return calcularPago() + calcularBono(fechaLiquidacion);
    }

    public int getHorasMes() {
        return 0;
    }

    public void actualizarHorasMes(int horas) throws HorasInvalidasException {
    }

    protected static double redondear(double valor) {
        return Math.round(valor);
    }

    public String getDocumento() {
        return documento;
    }

    public final void setDocumento(String documento) throws DocumentoInvalidoException {
        if (documento == null || !documento.trim().matches("\\d{6,10}")) {
            throw new DocumentoInvalidoException(
                    "El documento debe tener entre 6 y 10 dígitos (sin puntos ni letras).");
        }
        this.documento = documento.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) throws DatoInvalidoException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre del trabajador es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public final void setFechaIngreso(LocalDate fechaIngreso) throws DatoInvalidoException {
        if (fechaIngreso == null) {
            throw new DatoInvalidoException("La fecha de ingreso es obligatoria.");
        }
        if (fechaIngreso.isAfter(LocalDate.now())) {
            throw new DatoInvalidoException("La fecha de ingreso no puede ser futura.");
        }
        this.fechaIngreso = fechaIngreso;
    }

    @Override
    public String toString() {
        return documento + " - " + nombre + " (" + getTipo() + ")";
    }
}
