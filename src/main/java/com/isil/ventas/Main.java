package com.isil.ventas;

import com.isil.ventas.dao.ClienteDAO;
import com.isil.ventas.dao.ProductoDAO;
import com.isil.ventas.dao.VentaDAO;
import com.isil.ventas.modelo.Cliente;
import com.isil.ventas.modelo.DetalleVenta;
import com.isil.ventas.modelo.Producto;
import com.isil.ventas.modelo.ProductoPerecible;
import com.isil.ventas.modelo.Venta;
import com.isil.ventas.util.Calculos;
import com.isil.ventas.util.Validador;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * Clase principal (punto de entrada). Interfaz de consola.
 * Sistema de gestión de productos, clientes y ventas.
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final ClienteDAO clienteDAO = new ClienteDAO();
    private static final ProductoDAO productoDAO = new ProductoDAO();
    private static final VentaDAO ventaDAO = new VentaDAO();

    public static void main(String[] args) {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Elige una opción: ");
            try {
                switch (opcion) {
                    case 1: registrarCliente(); break;
                    case 2: listarClientes(); break;
                    case 3: registrarProducto(); break;
                    case 4: listarProductos(); break;
                    case 5: buscarProducto(); break;
                    case 6: alertaStockBajo(); break;
                    case 7: registrarVenta(); break;
                    case 8: listarVentas(); break;
                    case 9: reporte(); break;
                    case 0: System.out.println("Hasta pronto."); break;
                    default: System.out.println("Opción no válida.");
                }
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private static void mostrarMenu() {
        System.out.println("\n========== SISTEMA DE VENTAS (ISIL - POO) ==========");
        System.out.println("1. Registrar cliente");
        System.out.println("2. Listar clientes");
        System.out.println("3. Registrar producto");
        System.out.println("4. Listar productos (ordenados)");
        System.out.println("5. Buscar producto por nombre");
        System.out.println("6. Productos con stock bajo");
        System.out.println("7. Registrar venta");
        System.out.println("8. Listar ventas");
        System.out.println("9. Reporte (colecciones y Math)");
        System.out.println("0. Salir");
    }

    // ---------------------------------------------------------------- CLIENTES

    private static void registrarCliente() throws SQLException {
        String dni = leerTexto("DNI (8 dígitos): ");
        if (!Validador.dniValido(dni)) {
            System.out.println("DNI inválido: deben ser 8 dígitos numéricos.");
            return;
        }
        // HashSet: garantiza DNI únicos (equals/hashCode de Cliente usan el DNI)
        Set<Cliente> existentes = new HashSet<>(clienteDAO.listar());
        if (existentes.contains(new Cliente(0, dni.trim(), "", ""))) {
            System.out.println("Ya existe un cliente con ese DNI.");
            return;
        }
        String nombre = leerTexto("Nombre completo: ");
        if (!Validador.nombreValido(nombre)) {
            System.out.println("Nombre inválido (mínimo 3 caracteres).");
            return;
        }
        String email = leerTexto("Correo electrónico: ");
        if (!Validador.emailValido(email)) {
            System.out.println("Correo inválido.");
            return;
        }
        clienteDAO.insertar(new Cliente(0, dni.trim(), Validador.capitalizar(nombre), email.trim().toLowerCase()));
        System.out.println("Cliente registrado correctamente.");
    }

    private static void listarClientes() throws SQLException {
        List<Cliente> lista = clienteDAO.listar();
        if (lista.isEmpty()) {
            System.out.println("No hay clientes registrados.");
            return;
        }
        // Ordenar por nombre con Comparator
        Collections.sort(lista, Comparator.comparing(Cliente::getNombre));
        for (Cliente c : lista) {
            System.out.println(c);
        }
    }

    // ---------------------------------------------------------------- PRODUCTOS

    private static void registrarProducto() throws SQLException {
        String nombre = leerTexto("Nombre del producto: ");
        if (!Validador.nombreValido(nombre)) {
            System.out.println("Nombre inválido.");
            return;
        }
        double precio = leerDecimal("Precio (S/): ");
        int stock = leerEntero("Stock inicial: ");
        if (precio <= 0 || stock < 0) {
            System.out.println("Precio debe ser mayor a 0 y stock no negativo.");
            return;
        }
        int tipo = leerEntero("Tipo (1 = Normal, 2 = Perecible): ");
        Producto p;
        if (tipo == 2) {
            int dias = leerEntero("Días hasta el vencimiento: ");
            p = new ProductoPerecible(Validador.capitalizar(nombre), Calculos.redondear(precio), stock,
                    LocalDate.now().plusDays(dias));
        } else {
            p = new Producto(Validador.capitalizar(nombre), Calculos.redondear(precio), stock);
        }
        productoDAO.insertar(p);
        System.out.println("Producto registrado correctamente.");
    }

    private static void listarProductos() throws SQLException {
        List<Producto> lista = productoDAO.listar();
        if (lista.isEmpty()) {
            System.out.println("No hay productos registrados.");
            return;
        }
        int criterio = leerEntero("Ordenar por (1 = nombre, 2 = precio): ");
        if (criterio == 2) {
            Collections.sort(lista, Comparator.comparingDouble(Producto::getPrecio));
        } else {
            Collections.sort(lista, Comparator.comparing(Producto::getNombre));
        }
        for (Producto p : lista) {
            System.out.println(p);   // POLIMORFISMO: cada objeto usa su propio tipo() y descuento
        }
    }

    private static void buscarProducto() throws SQLException {
        String texto = leerTexto("Texto a buscar: ").trim().toLowerCase();
        boolean hallado = false;
        for (Producto p : productoDAO.listar()) {
            if (p.getNombre().toLowerCase().contains(texto)) {
                System.out.println(p);
                hallado = true;
            }
        }
        if (!hallado) {
            System.out.println("No se encontraron productos.");
        }
    }

    /** Usa Iterator + remove() para quedarse solo con los productos de stock bajo. */
    private static void alertaStockBajo() throws SQLException {
        int limite = leerEntero("Mostrar productos con stock menor o igual a: ");
        List<Producto> lista = new ArrayList<>(productoDAO.listar());
        Iterator<Producto> it = lista.iterator();
        while (it.hasNext()) {
            if (it.next().getStock() > limite) {
                it.remove();
            }
        }
        if (lista.isEmpty()) {
            System.out.println("Ningún producto con stock bajo.");
        }
        for (Producto p : lista) {
            System.out.println(p);
        }
    }

    // ---------------------------------------------------------------- VENTAS

    private static void registrarVenta() throws SQLException {
        String dni = leerTexto("DNI del cliente: ").trim();
        Cliente cliente = clienteDAO.buscarPorDni(dni);
        if (cliente == null) {
            System.out.println("Cliente no encontrado. Regístralo primero (opción 1).");
            return;
        }
        System.out.println("Cliente: " + cliente.getNombre());

        Venta venta = new Venta(cliente);
        String seguir;
        do {
            for (Producto p : productoDAO.listar()) {
                System.out.println(p);
            }
            int id = leerEntero("ID del producto: ");
            Producto p = productoDAO.buscarPorId(id);
            if (p == null) {
                System.out.println("Producto no existe.");
            } else if (p instanceof ProductoPerecible && ((ProductoPerecible) p).estaVencido()) {
                System.out.println("El producto está vencido y no puede venderse.");
            } else {
                int cant = leerEntero("Cantidad: ");
                if (cant <= 0) {
                    System.out.println("La cantidad debe ser mayor a 0.");
                } else if (cant > p.getStock()) {
                    System.out.println("Stock insuficiente. Disponible: " + p.getStock());
                } else {
                    venta.agregarDetalle(new DetalleVenta(p, cant));
                    System.out.println("Producto agregado.");
                }
            }
            seguir = leerTexto("¿Agregar otro producto? (S/N): ");
        } while (seguir.equalsIgnoreCase("S"));

        if (venta.getDetalles().isEmpty()) {
            System.out.println("Venta cancelada: no se agregaron productos.");
            return;
        }

        System.out.println("\n----- RESUMEN DE VENTA -----");
        for (DetalleVenta d : venta.getDetalles()) {
            System.out.println(d);
        }
        System.out.printf("Subtotal: S/ %.2f%n", venta.subtotal());
        System.out.printf("IGV (18%%): S/ %.2f%n", venta.igv());
        System.out.printf("TOTAL:    S/ %.2f%n", venta.total());

        if (leerTexto("¿Confirmar venta? (S/N): ").equalsIgnoreCase("S")) {
            ventaDAO.registrar(venta);
            System.out.println("Venta #" + venta.getId() + " registrada y stock actualizado.");
        } else {
            System.out.println("Venta cancelada.");
        }
    }

    private static void listarVentas() throws SQLException {
        List<String> lineas = ventaDAO.listarResumen();
        if (lineas.isEmpty()) {
            System.out.println("No hay ventas registradas.");
        }
        for (String l : lineas) {
            System.out.println(l);
        }
    }

    // ---------------------------------------------------------------- REPORTE

    private static void reporte() throws SQLException {
        List<Producto> lista = productoDAO.listar();
        if (lista.isEmpty()) {
            System.out.println("No hay productos para el reporte.");
            return;
        }
        Producto masCaro = Collections.max(lista, Comparator.comparingDouble(Producto::getPrecio));
        Producto masBarato = Collections.min(lista, Comparator.comparingDouble(Producto::getPrecio));
        double valorInventario = 0;
        int perecibles = 0;
        for (Producto p : lista) {
            valorInventario += p.precioFinal() * p.getStock();
            if (p instanceof ProductoPerecible) {
                perecibles++;
            }
        }
        System.out.println("Total de productos: " + lista.size() + " (perecibles: " + perecibles + ")");
        System.out.println("Más caro:   " + masCaro.getNombre() + " - S/ " + masCaro.getPrecio());
        System.out.println("Más barato: " + masBarato.getNombre() + " - S/ " + masBarato.getPrecio());
        System.out.println("Diferencia de precio: S/ "
                + Calculos.redondear(Calculos.diferencia(masCaro.getPrecio(), masBarato.getPrecio())));
        System.out.printf("Valor del inventario (con descuentos): S/ %.2f%n", valorInventario);
        System.out.println("Producto sugerido del día (aleatorio): "
                + lista.get(Calculos.numeroAleatorio(0, lista.size() - 1)).getNombre());
    }

    // ---------------------------------------------------------------- ENTRADA DE DATOS

    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return sc.nextLine();
    }

    private static int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje).trim());
            } catch (NumberFormatException e) {
                System.out.println("Ingresa un número entero válido.");
            }
        }
    }

    private static double leerDecimal(String mensaje) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(mensaje).trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Ingresa un número válido.");
            }
        }
    }
}
