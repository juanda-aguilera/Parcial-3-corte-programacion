package com.gitb.juandaaguilera.nominalibre.servicio;

import com.gitb.juandaaguilera.nominalibre.excepciones.DatoInvalidoException;
import com.gitb.juandaaguilera.nominalibre.excepciones.DocumentoInvalidoException;
import com.gitb.juandaaguilera.nominalibre.excepciones.NominaException;
import com.gitb.juandaaguilera.nominalibre.excepciones.PersistenciaException;
import com.gitb.juandaaguilera.nominalibre.modelo.Liquidacion;
import com.gitb.juandaaguilera.nominalibre.modelo.Trabajador;
import com.gitb.juandaaguilera.nominalibre.patron.Liquidador;
import com.gitb.juandaaguilera.nominalibre.persistencia.LiquidacionDAO;
import com.gitb.juandaaguilera.nominalibre.persistencia.ResumenNomina;
import com.gitb.juandaaguilera.nominalibre.persistencia.TrabajadorDAO;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class GestorNomina {
    private final TrabajadorDAO trabajadorDAO;
    private final LiquidacionDAO liquidacionDAO;
    private final Liquidador liquidador;

    public GestorNomina(TrabajadorDAO trabajadorDAO, LiquidacionDAO liquidacionDAO, Liquidador liquidador) {
        this.trabajadorDAO = trabajadorDAO;
        this.liquidacionDAO = liquidacionDAO;
        this.liquidador = liquidador;
    }

    public void registrar(Trabajador t) throws NominaException {
        if (trabajadorDAO.existe(t.getDocumento())) {
            throw new DocumentoInvalidoException("Ya existe un trabajador con el documento " + t.getDocumento() + ".");
        }
        trabajadorDAO.insertar(t);
    }

    public void actualizar(Trabajador t) throws NominaException {
        trabajadorDAO.actualizar(t);
    }

    public void eliminar(String documento) throws PersistenciaException {
        trabajadorDAO.eliminar(documento);
    }

    public Trabajador buscar(String documento) throws PersistenciaException {
        return trabajadorDAO.buscar(documento);
    }

    public List<Trabajador> listarTrabajadores() throws PersistenciaException {
        return trabajadorDAO.listar();
    }

    public Liquidacion liquidar(String documento, YearMonth periodo, LocalDate fecha, Integer horas)
            throws NominaException {
        Trabajador t = trabajadorDAO.buscar(documento);
        if (t == null) {
            throw new DocumentoInvalidoException("No existe un trabajador con documento " + documento + ".");
        }
        validarPeriodo(t, periodo, fecha);
        if (horas != null) {
            t.actualizarHorasMes(horas);
        }
        return liquidador.liquidar(t, periodo, fecha);
    }

    public List<String> liquidarTodos(YearMonth periodo, LocalDate fecha) throws PersistenciaException {
        List<String> errores = new ArrayList<>();
        for (Trabajador t : trabajadorDAO.listar()) {
            try {
                validarPeriodo(t, periodo, fecha);
                liquidador.liquidar(t, periodo, fecha);
            } catch (NominaException e) {
                errores.add(t.getDocumento() + ": " + e.getMessage());
            }
        }
        return errores;
    }

    private void validarPeriodo(Trabajador t, YearMonth periodo, LocalDate fecha) throws DatoInvalidoException {
        if (periodo == null || fecha == null) {
            throw new DatoInvalidoException("Debe indicar el mes y la fecha de liquidación.");
        }
        if (periodo.atEndOfMonth().isBefore(t.getFechaIngreso())) {
            throw new DatoInvalidoException(t.getNombre() + " ingresó el " + t.getFechaIngreso()
                    + "; no se puede liquidar " + periodo + ".");
        }
        if (fecha.isBefore(t.getFechaIngreso())) {
            throw new DatoInvalidoException("La fecha de liquidación no puede ser anterior a la fecha de ingreso.");
        }
    }

    public void eliminarPago(int id) throws PersistenciaException {
        liquidacionDAO.eliminar(id);
    }

    public List<Liquidacion> listarPagos() throws PersistenciaException {
        return liquidacionDAO.listar();
    }

    public List<ResumenNomina> totalNominaPorTipo(YearMonth periodo) throws PersistenciaException {
        return liquidacionDAO.totalPorTipo(periodo);
    }

    public List<Trabajador> trabajadoresSinPago(YearMonth periodo) throws PersistenciaException {
        return trabajadorDAO.listarSinPago(periodo);
    }
}
