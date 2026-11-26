package com.gitb.juandaaguilera.nominalibre.patron;

import com.gitb.juandaaguilera.nominalibre.excepciones.PersistenciaException;
import com.gitb.juandaaguilera.nominalibre.modelo.Liquidacion;
import com.gitb.juandaaguilera.nominalibre.modelo.Trabajador;
import com.gitb.juandaaguilera.nominalibre.persistencia.LiquidacionDAO;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class Liquidador {
    private final List<LiquidacionObserver> observadores = new ArrayList<>();
    private final LiquidacionDAO liquidacionDAO;

    public Liquidador(LiquidacionDAO liquidacionDAO) {
        this.liquidacionDAO = liquidacionDAO;
    }

    public void agregarObservador(LiquidacionObserver observador) {
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void quitarObservador(LiquidacionObserver observador) {
        observadores.remove(observador);
    }

    public boolean tieneObservador(LiquidacionObserver observador) {
        return observadores.contains(observador);
    }

    public Liquidacion liquidar(Trabajador trabajador, YearMonth periodo, LocalDate fecha)
            throws PersistenciaException {
        Liquidacion liquidacion = new Liquidacion(trabajador, periodo, fecha);
        liquidacionDAO.guardar(liquidacion);
        notificar(liquidacion);
        return liquidacion;
    }

    private void notificar(Liquidacion liquidacion) {
        for (LiquidacionObserver o : new ArrayList<>(observadores)) {
            o.pagoLiquidado(liquidacion);
        }
    }
}
