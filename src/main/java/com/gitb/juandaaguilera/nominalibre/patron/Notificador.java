package com.gitb.juandaaguilera.nominalibre.patron;

@FunctionalInterface
public interface Notificador {
    void mostrar(String titulo, String mensaje);
}
