package com.isil.ventas.dao;

import com.isil.ventas.modelo.Producto;
import com.isil.ventas.modelo.ProductoPerecible;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de la tabla Producto. Devuelve Producto o ProductoPerecible según el tipo. */
public class ProductoDAO {

    private Producto mapear(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nombre = rs.getString("nombre");
        double precio = rs.getDouble("precio");
        int stock = rs.getInt("stock");
        String tipo = rs.getString("tipo");
        if ("PERECIBLE".equals(tipo)) {
            return new ProductoPerecible(id, nombre, precio, stock,
                    rs.getDate("fechaVencimiento").toLocalDate());
        }
        return new Producto(id, nombre, precio, stock);
    }

    public List<Producto> listar() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, precio, stock, tipo, fechaVencimiento FROM Producto";
        try (Connection cn = Conexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Producto buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, precio, stock, tipo, fechaVencimiento FROM Producto WHERE id = ?";
        try (Connection cn = Conexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    /** Actualiza precio y stock de un producto. */
    public void actualizar(Producto p) throws SQLException {
        String sql = "UPDATE Producto SET precio = ?, stock = ? WHERE id = ?";
        try (Connection cn = Conexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDouble(1, p.getPrecio());
            ps.setInt(2, p.getStock());
            ps.setInt(3, p.getId());
            ps.executeUpdate();
        }
    }

    public void insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO Producto (nombre, precio, stock, tipo, fechaVencimiento) VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = Conexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPrecio());
            ps.setInt(3, p.getStock());
            if (p instanceof ProductoPerecible) {
                ps.setString(4, "PERECIBLE");
                ps.setDate(5, Date.valueOf(((ProductoPerecible) p).getFechaVencimiento()));
            } else {
                ps.setString(4, "NORMAL");
                ps.setNull(5, Types.DATE);
            }
            ps.executeUpdate();
        }
    }
}
