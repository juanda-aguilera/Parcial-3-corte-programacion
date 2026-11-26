package com.gitb.juandaaguilera.nominalibre.persistencia;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class ConfiguracionBD {
    private static final String ARCHIVO = "db.properties";
    private static final String PARAMETROS =
            "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota&characterEncoding=UTF-8";

    private final String host;
    private final String puerto;
    private final String nombreBase;
    private final String usuario;
    private final String clave;
    private final String prefijoUrl;

    private static ConfiguracionBD instancia;

    private ConfiguracionBD(Properties p) {
        host = p.getProperty("db.host", "localhost").trim();
        puerto = p.getProperty("db.puerto", "3306").trim();
        nombreBase = p.getProperty("db.nombre", "nominalibre").trim();
        usuario = p.getProperty("db.usuario", "root").trim();
        clave = p.getProperty("db.clave", "");
        prefijoUrl = p.getProperty("db.prefijo", "jdbc:mysql").trim();
    }

    public static synchronized ConfiguracionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConfiguracionBD(cargar());
        }
        return instancia;
    }

    private static Properties cargar() {
        Properties p = new Properties();
        Path externo = Paths.get(ARCHIVO);
        try {
            if (Files.exists(externo)) {
                try (InputStream in = Files.newInputStream(externo)) {
                    p.load(in);
                }
            } else {
                try (InputStream in = ConfiguracionBD.class.getResourceAsStream("/" + ARCHIVO)) {
                    if (in != null) {
                        p.load(in);
                    }
                }
            }
        } catch (IOException e) {
        }
        return p;
    }

    public String getUrlServidor() {
        return prefijoUrl + "://" + host + ":" + puerto + "/" + PARAMETROS;
    }

    public String getUrlBase() {
        return prefijoUrl + "://" + host + ":" + puerto + "/" + nombreBase + PARAMETROS;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getClave() {
        return clave;
    }

    public String getNombreBase() {
        return nombreBase;
    }

    public String getHost() {
        return host;
    }

    public String getPuerto() {
        return puerto;
    }
}
