package com.gitb.juandaaguilera.nominalibre.persistencia;

import com.gitb.juandaaguilera.nominalibre.excepciones.NominaException;
import com.gitb.juandaaguilera.nominalibre.excepciones.PersistenciaException;
import com.gitb.juandaaguilera.nominalibre.modelo.TipoTrabajador;
import com.gitb.juandaaguilera.nominalibre.modelo.Trabajador;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class TrabajadorDAOJdbc implements TrabajadorDAO {
    private static final String INSERTAR =
            "INSERT INTO trabajador (documento, nombre, fecha_ingreso, tipo, valor_base, horas_mes) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String ACTUALIZAR =
            "UPDATE trabajador SET nombre = ?, fecha_ingreso = ?, tipo = ?, valor_base = ?, horas_mes = ? "
            + "WHERE documento = ?";
    private static final String ELIMINAR = "DELETE FROM trabajador WHERE documento = ?";
    private static final String BUSCAR = "SELECT * FROM trabajador WHERE documento = ?";
    private static final String LISTAR = "SELECT * FROM trabajador ORDER BY nombre";
    private static final String SIN_PAGO =
            "SELECT t.* FROM trabajador t "
            + "WHERE t.fecha_ingreso <= ? "
            + "AND NOT EXISTS (SELECT 1 FROM liquidacion l "
            + "                WHERE l.documento = t.documento AND l.periodo = ?) "
            + "ORDER BY t.nombre";

    @Override
    public void insertar(Trabajador t) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(INSERTAR)) {
            ps.setString(1, t.getDocumento());
            ps.setString(2, t.getNombre());
            ps.setDate(3, Date.valueOf(t.getFechaIngreso()));
            ps.setString(4, t.getTipo().name());
            ps.setDouble(5, t.getValorBase());
            ps.setInt(6, t.getHorasMes());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el trabajador:\n" + ConexionBD.describir(e), e);
        }
    }

    @Override
    public void actualizar(Trabajador t) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(ACTUALIZAR)) {
            ps.setString(1, t.getNombre());
            ps.setDate(2, Date.valueOf(t.getFechaIngreso()));
            ps.setString(3, t.getTipo().name());
            ps.setDouble(4, t.getValorBase());
            ps.setInt(5, t.getHorasMes());
            ps.setString(6, t.getDocumento());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un trabajador con documento " + t.getDocumento(), null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el trabajador:\n" + ConexionBD.describir(e), e);
        }
    }

    @Override
    public void eliminar(String documento) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(ELIMINAR)) {
            ps.setString(1, documento);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el trabajador:\n" + ConexionBD.describir(e), e);
        }
    }

    @Override
    public Trabajador buscar(String documento) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(BUSCAR)) {
            ps.setString(1, documento);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? reconstruir(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el trabajador:\n" + ConexionBD.describir(e), e);
        }
    }

    @Override
    public boolean existe(String documento) throws PersistenciaException {
        return buscar(documento) != null;
    }

    @Override
    public List<Trabajador> listar() throws PersistenciaException {
        List<Trabajador> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(reconstruir(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los trabajadores:\n" + ConexionBD.describir(e), e);
        }
        return lista;
    }

    @Override
    public List<Trabajador> listarSinPago(YearMonth periodo) throws PersistenciaException {
        List<Trabajador> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(SIN_PAGO)) {
            ps.setDate(1, Date.valueOf(periodo.atEndOfMonth()));
            ps.setString(2, periodo.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(reconstruir(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error en la consulta de trabajadores sin pago:\n" + ConexionBD.describir(e), e);
        }
        return lista;
    }

    private Trabajador reconstruir(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            TipoTrabajador tipo = TipoTrabajador.valueOf(rs.getString("tipo"));
            return tipo.crear(rs.getString("documento"), rs.getString("nombre"),
                    rs.getDate("fecha_ingreso").toLocalDate(),
                    rs.getDouble("valor_base"), rs.getInt("horas_mes"));
        } catch (NominaException | IllegalArgumentException e) {
            throw new PersistenciaException("Registro inválido en la base de datos: " + e.getMessage(), e);
        }
    }
}
