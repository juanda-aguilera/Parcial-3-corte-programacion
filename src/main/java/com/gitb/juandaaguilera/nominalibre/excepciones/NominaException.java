package com.gitb.juandaaguilera.nominalibre.excepciones;

public class NominaException extends Exception {
    public NominaException(String mensaje) {
        super(mensaje);
    }

    public NominaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
