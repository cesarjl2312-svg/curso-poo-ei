package com.isil.ventas.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexión JDBC a SQL Server.
 * Los valores por defecto se pueden cambiar con variables de entorno:
 * DB_URL, DB_USER, DB_PASS (así no se sube la contraseña a GitHub).
 */
public class Conexion {

    private static final String URL = valor("DB_URL",
            "jdbc:sqlserver://localhost:1433;databaseName=VentasISIL;encrypt=true;trustServerCertificate=true");
    private static final String USER = valor("DB_USER", "sa");
    private static final String PASS = valor("DB_PASS", "1234");

    private Conexion() { }

    private static String valor(String clave, String porDefecto) {
        String v = System.getenv(clave);
        return (v == null || v.isEmpty()) ? porDefecto : v;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
