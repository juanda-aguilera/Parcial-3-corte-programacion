package com.gitb.juandaaguilera.nominalibre.persistencia;

import com.gitb.juandaaguilera.nominalibre.excepciones.PersistenciaException;
import com.gitb.juandaaguilera.nominalibre.modelo.Trabajador;
import java.time.YearMonth;
import java.util.List;

public interface TrabajadorDAO {
    void insertar(Trabajador trabajador) throws PersistenciaException;

    void actualizar(Trabajador trabajador) throws PersistenciaException;

    void eliminar(String documento) throws PersistenciaException;

    Trabajador buscar(String documento) throws PersistenciaException;

    boolean existe(String documento) throws PersistenciaException;

    List<Trabajador> listar() throws PersistenciaException;

    List<Trabajador> listarSinPago(YearMonth periodo) throws PersistenciaException;
}
