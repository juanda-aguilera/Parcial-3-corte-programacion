package com.gitb.juandaaguilera.nominalibre.persistencia;

import com.gitb.juandaaguilera.nominalibre.excepciones.NominaException;
import com.gitb.juandaaguilera.nominalibre.excepciones.PersistenciaException;
import com.gitb.juandaaguilera.nominalibre.modelo.Liquidacion;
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

public class LiquidacionDAOJdbc implements LiquidacionDAO {
    private static final String GUARDAR =
            "INSERT INTO liquidacion (documento, periodo, fecha_liquidacion, valor_base, horas_mes, pago, bono, total) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE "
            + "fecha_liquidacion = VALUES(fecha_liquidacion), valor_base = VALUES(valor_base), "
            + "horas_mes = VALUES(horas_mes), pago = VALUES(pago), bono = VALUES(bono), total = VALUES(total)";
    private static final String BUSCAR_ID =
            "SELECT id FROM liquidacion WHERE documento = ? AND periodo = ?";
    private static final String ELIMINAR = "DELETE FROM liquidacion WHERE id = ?";
    private static final String LISTAR =
            "SELECT l.id, l.documento, l.periodo, l.fecha_liquidacion, l.valor_base, l.horas_mes, "
            + "       t.nombre, t.fecha_ingreso, t.tipo "
            + "FROM liquidacion l JOIN trabajador t ON t.documento = l.documento "
            + "ORDER BY l.periodo, t.nombre";
    private static final String TOTAL_POR_TIPO =
            "SELECT t.tipo, COUNT(*) AS cantidad, SUM(l.pago) AS pago, SUM(l.bono) AS bono, SUM(l.total) AS total "
            + "FROM liquidacion l JOIN trabajador t ON t.documento = l.documento "
            + "WHERE l.periodo = ? "
            + "GROUP BY t.tipo ORDER BY t.tipo";

    @Override
    public void guardar(Liquidacion l) throws PersistenciaException {
        Trabajador t = l.getTrabajador();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(GUARDAR);
             PreparedStatement psId = cn.prepareStatement(BUSCAR_ID)) {
            ps.setString(1, t.getDocumento());
            ps.setString(2, l.getPeriodo().toString());
            ps.setDate(3, Date.valueOf(l.getFechaLiquidacion()));
            ps.setDouble(4, t.getValorBase());
            ps.setInt(5, t.getHorasMes());
            ps.setDouble(6, l.getPago());
            ps.setDouble(7, l.getBono());
            ps.setDouble(8, l.getTotal());
            ps.executeUpdate();

            psId.setString(1, t.getDocumento());
            psId.setString(2, l.getPeriodo().toString());
            try (ResultSet rs = psId.executeQuery()) {
                if (rs.next()) {
                    l.setId(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el pago:\n" + ConexionBD.describir(e), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(ELIMINAR)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el pago:\n" + ConexionBD.describir(e), e);
        }
    }

    @Override
    public List<Liquidacion> listar() throws PersistenciaException {
        List<Liquidacion> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(reconstruir(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los pagos:\n" + ConexionBD.describir(e), e);
        }
        return lista;
    }

    @Override
    public List<ResumenNomina> totalPorTipo(YearMonth periodo) throws PersistenciaException {
        List<ResumenNomina> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(TOTAL_POR_TIPO)) {
            ps.setString(1, periodo.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ResumenNomina(TipoTrabajador.valueOf(rs.getString("tipo")),
                            rs.getInt("cantidad"), rs.getDouble("pago"),
                            rs.getDouble("bono"), rs.getDouble("total")));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error en la consulta del total de nómina:\n" + ConexionBD.describir(e), e);
        }
        return lista;
    }

    private Liquidacion reconstruir(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            TipoTrabajador tipo = TipoTrabajador.valueOf(rs.getString("tipo"));
            Trabajador t = tipo.crear(rs.getString("documento"), rs.getString("nombre"),
                    rs.getDate("fecha_ingreso").toLocalDate(),
                    rs.getDouble("valor_base"), rs.getInt("horas_mes"));
            return new Liquidacion(rs.getInt("id"), t,
                    YearMonth.parse(rs.getString("periodo")),
                    rs.getDate("fecha_liquidacion").toLocalDate());
        } catch (NominaException | IllegalArgumentException e) {
            throw new PersistenciaException("Pago inválido en la base de datos: " + e.getMessage(), e);
        }
    }
}
