package com.isil.ventas.dao;

import com.isil.ventas.modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de la tabla Cliente (JDBC con PreparedStatement). */
public class ClienteDAO {

    public List<Cliente> listar() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id, dni, nombre, email FROM Cliente";
        try (Connection cn = Conexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(rs.getInt("id"), rs.getString("dni").trim(),
                        rs.getString("nombre"), rs.getString("email")));
            }
        }
        return lista;
    }

    public Cliente buscarPorDni(String dni) throws SQLException {
        String sql = "SELECT id, dni, nombre, email FROM Cliente WHERE dni = ?";
        try (Connection cn = Conexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(rs.getInt("id"), rs.getString("dni").trim(),
                            rs.getString("nombre"), rs.getString("email"));
                }
            }
        }
        return null;
    }

    public void insertar(Cliente c) throws SQLException {
        String sql = "INSERT INTO Cliente (dni, nombre, email) VALUES (?, ?, ?)";
        try (Connection cn = Conexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getDni());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getEmail());
            ps.executeUpdate();
        }
    }
}
