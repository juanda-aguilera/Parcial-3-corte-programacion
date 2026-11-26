package com.gitb.juandaaguilera.nominalibre.persistencia;

import com.gitb.juandaaguilera.nominalibre.excepciones.PersistenciaException;
import com.gitb.juandaaguilera.nominalibre.modelo.Liquidacion;
import java.time.YearMonth;
import java.util.List;

public interface LiquidacionDAO {
    void guardar(Liquidacion liquidacion) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

    List<Liquidacion> listar() throws PersistenciaException;

    List<ResumenNomina> totalPorTipo(YearMonth periodo) throws PersistenciaException;
}
