package com.isil.ventas.vista;

import com.isil.ventas.dao.ClienteDAO;
import com.isil.ventas.dao.ProductoDAO;
import com.isil.ventas.dao.VentaDAO;
import com.isil.ventas.modelo.Cliente;
import com.isil.ventas.modelo.DetalleVenta;
import com.isil.ventas.modelo.Producto;
import com.isil.ventas.modelo.Venta;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Opciones del menú relacionadas con ventas. */
public class VentaMenu {

    private final Consola consola;
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();

    public VentaMenu(Consola consola) {
        this.consola = consola;
    }

    public void registrar() throws SQLException {
        String dni = consola.leerTexto("DNI del cliente: ");
        Cliente cliente = clienteDAO.buscarPorDni(dni);
        if (cliente == null) {
            consola.mensaje("Cliente no encontrado. Regístralo primero (opción 1).");
            return;
        }
        consola.mensaje("Cliente: " + cliente.getNombre());

        Venta venta = new Venta(cliente);
        do {
            agregarProducto(venta);
        } while (consola.confirmar("¿Agregar otro producto?"));

        if (venta.getDetalles().isEmpty()) {
            consola.mensaje("Venta cancelada: no se agregaron productos.");
            return;
        }

        consola.titulo("RESUMEN DE VENTA");
        for (DetalleVenta d : venta.getDetalles()) {
            consola.mensaje(d.toString());
        }
        consola.mensaje(String.format("Subtotal:  S/ %9.2f", venta.subtotal()));
        consola.mensaje(String.format("IGV (18%%): S/ %9.2f", venta.igv()));
        consola.mensaje(String.format("TOTAL:     S/ %9.2f", venta.total()));

        if (consola.confirmar("¿Confirmar venta?")) {
            ventaDAO.registrar(venta);
            consola.mensaje("Venta #" + venta.getId() + " registrada y stock actualizado.");
        } else {
            consola.mensaje("Venta cancelada.");
        }
    }

    /** Pide un producto y una cantidad, y los agrega a la venta si hay stock. */
    private void agregarProducto(Venta venta) throws SQLException {
        for (Producto p : productoDAO.listar()) {
            if (p.sePuedeVender()) {
                consola.mensaje(p.toString());
            }
        }
        Producto p = productoDAO.buscarPorId(consola.leerEntero("ID del producto: "));
        if (p == null) {
            consola.mensaje("Producto no existe.");
            return;
        }
        if (!p.sePuedeVender()) {
            consola.mensaje("El producto no tiene stock o está vencido.");
            return;
        }
        int cantidad = consola.leerEntero("Cantidad: ");
        // Se descuenta lo que ya está en el carrito para no vender más de lo que hay
        int disponible = p.getStock() - venta.cantidadDe(p.getId());
        if (cantidad <= 0) {
            consola.mensaje("La cantidad debe ser mayor a 0.");
        } else if (cantidad > disponible) {
            consola.mensaje("Stock insuficiente. Disponible: " + disponible);
        } else {
            venta.agregarDetalle(new DetalleVenta(p, cantidad));
            consola.mensaje("Producto agregado.");
        }
    }

    public void listar() throws SQLException {
        List<String> lineas = ventaDAO.listarResumen();
        if (lineas.isEmpty()) {
            consola.mensaje("No hay ventas registradas.");
        }
        for (String linea : lineas) {
            consola.mensaje(linea);
        }
    }

    public void verDetalle() throws SQLException {
        List<String> lineas = ventaDAO.listarDetalle(consola.leerEntero("Número de venta: "));
        if (lineas.isEmpty()) {
            consola.mensaje("No existe una venta con ese número.");
        }
        for (String linea : lineas) {
            consola.mensaje(linea);
        }
    }

    /** Ranking de unidades vendidas: el Map acumula y luego se ordena de mayor a menor. */
    public void masVendidos() throws SQLException {
        Map<String, Integer> unidades = ventaDAO.unidadesPorProducto();
        if (unidades.isEmpty()) {
            consola.mensaje("Todavía no hay ventas.");
            return;
        }
        List<Map.Entry<String, Integer>> ranking = new ArrayList<>(unidades.entrySet());
        ranking.sort(Map.Entry.<String, Integer>comparingByValue().reversed());
        consola.titulo("PRODUCTOS MÁS VENDIDOS");
        int puesto = 1;
        for (Map.Entry<String, Integer> e : ranking) {
            consola.mensaje(String.format("%2d. %-24s %4d unidades", puesto++, e.getKey(), e.getValue()));
        }
    }
}
