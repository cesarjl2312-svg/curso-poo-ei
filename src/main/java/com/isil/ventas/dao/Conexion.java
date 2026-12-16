package com.isil.ventas.dao;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Conexión JDBC a SQL Server.
 * La clave nunca se escribe en el código. Cada valor se toma, en este orden, de:
 * 1) las variables de entorno DB_URL, DB_USER y DB_PASS;
 * 2) el archivo db.properties (no se sube a GitHub);
 * 3) un valor por defecto (solo URL y usuario).
 */
public class Conexion {

    private static final Properties CONFIG = cargarArchivo(Path.of("db.properties"));

    private static final String URL = valor("DB_URL", "db.url",
            "jdbc:sqlserver://localhost:1433;databaseName=VentasISIL;encrypt=true;trustServerCertificate=true");
    private static final String USER = valor("DB_USER", "db.user", "sa");
    private static final String PASS = valor("DB_PASS", "db.password", "");

    private Conexion() { }

    private static Properties cargarArchivo(Path ruta) {
        Properties p = new Properties();
        if (Files.exists(ruta)) {
            try (Reader lector = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
                p.load(lector);
            } catch (IOException e) {
                System.out.println("No se pudo leer " + ruta + ": " + e.getMessage());
            }
        }
        return p;
    }

    private static String valor(String variable, String propiedad, String porDefecto) {
        String v = System.getenv(variable);
        if (v != null && !v.isEmpty()) {
            return v;
        }
        return CONFIG.getProperty(propiedad, porDefecto);
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
