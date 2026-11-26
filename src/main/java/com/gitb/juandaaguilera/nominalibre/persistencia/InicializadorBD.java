package com.gitb.juandaaguilera.nominalibre.persistencia;

import com.gitb.juandaaguilera.nominalibre.excepciones.PersistenciaException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class InicializadorBD {
    private static final String SCRIPT = "/nominalibre.sql";

    private InicializadorBD() {
    }

    public static void inicializar() throws PersistenciaException {
        String script = leerScript();
        try (Connection cn = ConexionBD.getConexionServidor();
             Statement st = cn.createStatement()) {
            for (String sentencia : script.split(";")) {
                if (!sentencia.isBlank()) {
                    st.execute(sentencia.trim());
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo preparar la base de datos.\n" + ConexionBD.describir(e), e);
        }
    }

    private static String leerScript() throws PersistenciaException {
        try (InputStream in = InicializadorBD.class.getResourceAsStream(SCRIPT)) {
            if (in == null) {
                throw new PersistenciaException("No se encontró el script " + SCRIPT, null);
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    int comentario = linea.indexOf("--");
                    String util = comentario >= 0 ? linea.substring(0, comentario) : linea;
                    if (!util.isBlank()) {
                        sb.append(util).append('\n');
                    }
                }
            }
            return sb.toString();
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer el script de la base de datos.", e);
        }
    }
}
