package com.gitb.juandaaguilera.nominalibre.persistencia;

import com.gitb.juandaaguilera.nominalibre.excepciones.PersistenciaException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {
    private ConexionBD() {
    }

    public static Connection getConexion() throws SQLException {
        ConfiguracionBD c = ConfiguracionBD.getInstancia();
        return DriverManager.getConnection(c.getUrlBase(), c.getUsuario(), c.getClave());
    }

    static Connection getConexionServidor() throws SQLException {
        ConfiguracionBD c = ConfiguracionBD.getInstancia();
        return DriverManager.getConnection(c.getUrlServidor(), c.getUsuario(), c.getClave());
    }

    public static void probarConexion() throws PersistenciaException {
        try (Connection cn = getConexion()) {
            cn.isValid(3);
        } catch (SQLException e) {
            throw new PersistenciaException(describir(e), e);
        }
    }

    public static String describir(SQLException e) {
        ConfiguracionBD c = ConfiguracionBD.getInstancia();
        String estado = e.getSQLState() == null ? "" : e.getSQLState();
        if (estado.startsWith("08")) {
            return "No se pudo conectar a MySQL en " + c.getHost() + ":" + c.getPuerto()
                    + ".\nVerifique que MySQL esté iniciado en el panel de XAMPP (botón Start).";
        }
        if (e.getErrorCode() == 1045) {
            return "MySQL rechazó el usuario o la contraseña (" + c.getUsuario()
                    + "). Revise el archivo db.properties.";
        }
        if (e.getErrorCode() == 1049) {
            return "La base de datos " + c.getNombreBase()
                    + " no existe. Ejecute database/nominalibre.sql en phpMyAdmin o reinicie la aplicación.";
        }
        return e.getMessage();
    }
}
