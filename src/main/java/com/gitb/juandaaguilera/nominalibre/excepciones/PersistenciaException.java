package com.gitb.juandaaguilera.nominalibre.excepciones;

public class PersistenciaException extends NominaException {
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
