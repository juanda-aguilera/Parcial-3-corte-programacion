package com.gitb.juandaaguilera.nominalibre.modelo;

import com.gitb.juandaaguilera.nominalibre.excepciones.NominaException;
import java.time.LocalDate;

public enum TipoTrabajador {
    PLANTA("Planta", "Salario base") {
        @Override
        public Trabajador crear(String documento, String nombre, LocalDate ingreso,
                double valorBase, int horasMes) throws NominaException {
            return new EmpleadoPlanta(documento, nombre, ingreso, valorBase);
        }
    },
    CONTRATISTA("Contratista", "Valor del contrato") {
        @Override
        public Trabajador crear(String documento, String nombre, LocalDate ingreso,
                double valorBase, int horasMes) throws NominaException {
            return new Contratista(documento, nombre, ingreso, valorBase);
        }
    },
    POR_HORAS("Por horas", "Valor de la hora") {
        @Override
        public Trabajador crear(String documento, String nombre, LocalDate ingreso,
                double valorBase, int horasMes) throws NominaException {
            return new EmpleadoPorHoras(documento, nombre, ingreso, valorBase, horasMes);
        }

        @Override
        public boolean usaHoras() {
            return true;
        }
    };

    private final String nombre;
    private final String etiquetaValorBase;

    TipoTrabajador(String nombre, String etiquetaValorBase) {
        this.nombre = nombre;
        this.etiquetaValorBase = etiquetaValorBase;
    }

    public abstract Trabajador crear(String documento, String nombre, LocalDate ingreso,
            double valorBase, int horasMes) throws NominaException;

    public boolean usaHoras() {
        return false;
    }

    public String getEtiquetaValorBase() {
        return etiquetaValorBase;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
