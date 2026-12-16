package com.isil.ventas.dao;

import com.isil.ventas.modelo.DetalleVenta;
import com.isil.ventas.modelo.Venta;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Acceso a datos de Venta y DetalleVenta. El registro se hace en una TRANSACCIÓN. */
public class VentaDAO {

    /**
     * Guarda la venta, sus detalles y descuenta el stock.
     * Si algo falla se hace rollback y no queda nada a medias.
     */
    public void registrar(Venta v) throws SQLException {
        String sqlVenta = "INSERT INTO Venta (idCliente, fecha, subtotal, igv, total) VALUES (?, ?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO DetalleVenta (idVenta, idProducto, cantidad, precioUnit, subtotal) VALUES (?, ?, ?, ?, ?)";
        String sqlStock = "UPDATE Producto SET stock = stock - ? WHERE id = ? AND stock >= ?";

        try (Connection cn = Conexion.getConnection()) {
            cn.setAutoCommit(false);
            try {
                int idVenta;
                try (PreparedStatement ps = cn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, v.getCliente().getId());
                    ps.setDate(2, Date.valueOf(v.getFecha()));
                    ps.setDouble(3, v.subtotal());
                    ps.setDouble(4, v.igv());
                    ps.setDouble(5, v.total());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        idVenta = keys.getInt(1);
                    }
                }
                v.setId(idVenta);

                for (DetalleVenta d : v.getDetalles()) {
                    try (PreparedStatement ps = cn.prepareStatement(sqlDetalle)) {
                        ps.setInt(1, idVenta);
                        ps.setInt(2, d.getProducto().getId());
                        ps.setInt(3, d.getCantidad());
                        ps.setDouble(4, d.getPrecioUnitario());
                        ps.setDouble(5, d.getSubtotal());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = cn.prepareStatement(sqlStock)) {
                        ps.setInt(1, d.getCantidad());
                        ps.setInt(2, d.getProducto().getId());
                        ps.setInt(3, d.getCantidad());
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Stock insuficiente para: " + d.getProducto().getNombre());
                        }
                    }
                }
                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    /** Devuelve una línea de texto por cada venta registrada. */
    public List<String> listarResumen() throws SQLException {
        List<String> lineas = new ArrayList<>();
        String sql = "SELECT v.id, v.fecha, c.nombre, v.subtotal, v.igv, v.total "
                + "FROM Venta v INNER JOIN Cliente c ON c.id = v.idCliente ORDER BY v.id DESC";
        try (Connection cn = Conexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lineas.add(String.format("Venta #%d | %s | %-20s | Subtotal S/ %8.2f | IGV S/ %7.2f | TOTAL S/ %8.2f",
                        rs.getInt("id"), rs.getDate("fecha"), rs.getString("nombre"),
                        rs.getDouble("subtotal"), rs.getDouble("igv"), rs.getDouble("total")));
            }
        }
        return lineas;
    }

    /** Líneas de una venta: producto, cantidad, precio unitario y subtotal. */
    public List<String> listarDetalle(int idVenta) throws SQLException {
        List<String> lineas = new ArrayList<>();
        String sql = "SELECT p.nombre, d.cantidad, d.precioUnit, d.subtotal "
                + "FROM DetalleVenta d INNER JOIN Producto p ON p.id = d.idProducto "
                + "WHERE d.idVenta = ? ORDER BY d.id";
        try (Connection cn = Conexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lineas.add(String.format("%-24s x%3d  P.U. S/ %8.2f  Subtotal S/ %8.2f",
                            rs.getString("nombre"), rs.getInt("cantidad"),
                            rs.getDouble("precioUnit"), rs.getDouble("subtotal")));
                }
            }
        }
        return lineas;
    }

    /** Suma las unidades vendidas de cada producto en un HashMap. */
    public Map<String, Integer> unidadesPorProducto() throws SQLException {
        Map<String, Integer> unidades = new HashMap<>();
        String sql = "SELECT p.nombre, d.cantidad "
                + "FROM DetalleVenta d INNER JOIN Producto p ON p.id = d.idProducto";
        try (Connection cn = Conexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                unidades.merge(rs.getString("nombre"), rs.getInt("cantidad"), Integer::sum);
            }
        }
        return unidades;
    }
}
