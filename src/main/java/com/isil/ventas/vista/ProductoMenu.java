package com.isil.ventas.vista;

import com.isil.ventas.dao.ProductoDAO;
import com.isil.ventas.modelo.Producto;
import com.isil.ventas.modelo.ProductoPerecible;
import com.isil.ventas.util.Calculos;
import com.isil.ventas.util.Validador;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/** Opciones del menú relacionadas con productos e inventario. */
public class ProductoMenu {

    private final Consola consola;
    private final ProductoDAO productoDAO = new ProductoDAO();

    public ProductoMenu(Consola consola) {
        this.consola = consola;
    }

    public void registrar() throws SQLException {
        String nombre = consola.leerTexto("Nombre del producto: ");
        if (!Validador.nombreValido(nombre)) {
            consola.mensaje("Nombre inválido (entre 3 y 100 caracteres).");
            return;
        }
        double precio = consola.leerDecimal("Precio (S/): ");
        int stock = consola.leerEntero("Stock inicial: ");
        if (!Validador.precioValido(precio) || stock < 0) {
            consola.mensaje("El precio debe estar entre 0.01 y 99999999.99 y el stock no puede ser negativo.");
            return;
        }
        int tipo = consola.leerEntero("Tipo (1 = Normal, 2 = Perecible): ");
        Producto p;
        if (tipo == 1) {
            p = new Producto(Validador.capitalizar(nombre), Calculos.redondear(precio), stock);
        } else if (tipo == 2) {
            int dias = consola.leerEntero("Días hasta el vencimiento: ");
            if (dias <= 0 || dias > 3650) {
                consola.mensaje("Los días deben estar entre 1 y 3650.");
                return;
            }
            p = new ProductoPerecible(Validador.capitalizar(nombre), Calculos.redondear(precio), stock,
                    LocalDate.now().plusDays(dias));
        } else {
            consola.mensaje("Tipo no válido.");
            return;
        }
        productoDAO.insertar(p);
        consola.mensaje("Producto registrado correctamente.");
    }

    public void listar() throws SQLException {
        List<Producto> lista = productoDAO.listar();
        if (lista.isEmpty()) {
            consola.mensaje("No hay productos registrados.");
            return;
        }
        int criterio = consola.leerEntero("Ordenar por (1 = nombre, 2 = precio): ");
        if (criterio == 2) {
            lista.sort(Comparator.comparingDouble(Producto::getPrecio));
        } else {
            lista.sort(Comparator.comparing(Producto::getNombre));
        }
        for (Producto p : lista) {
            consola.mensaje(p.toString());   // POLIMORFISMO: cada objeto usa su propio tipo() y descuento
        }
    }

    public void buscar() throws SQLException {
        String texto = consola.leerTexto("Texto a buscar: ").toLowerCase();
        boolean hallado = false;
        for (Producto p : productoDAO.listar()) {
            if (p.getNombre().toLowerCase().contains(texto)) {
                consola.mensaje(p.toString());
                hallado = true;
            }
        }
        if (!hallado) {
            consola.mensaje("No se encontraron productos.");
        }
    }

    /** Usa Iterator + remove() para quedarse solo con los productos de stock bajo. */
    public void stockBajo() throws SQLException {
        int limite = consola.leerEntero("Mostrar productos con stock menor o igual a: ");
        List<Producto> lista = new ArrayList<>(productoDAO.listar());
        Iterator<Producto> it = lista.iterator();
        while (it.hasNext()) {
            if (it.next().getStock() > limite) {
                it.remove();
            }
        }
        if (lista.isEmpty()) {
            consola.mensaje("Ningún producto con stock bajo.");
        }
        for (Producto p : lista) {
            consola.mensaje(p.toString());
        }
    }

    /** Actualiza el precio y el stock de un producto existente. */
    public void actualizar() throws SQLException {
        int id = consola.leerEntero("ID del producto: ");
        Producto p = productoDAO.buscarPorId(id);
        if (p == null) {
            consola.mensaje("Producto no existe.");
            return;
        }
        consola.mensaje(p.toString());
        double precio = consola.leerDecimal("Nuevo precio (S/): ");
        int stock = consola.leerEntero("Nuevo stock: ");
        if (!Validador.precioValido(precio) || stock < 0) {
            consola.mensaje("Datos no válidos: no se guardaron cambios.");
            return;
        }
        p.setPrecio(Calculos.redondear(precio));
        p.setStock(stock);
        productoDAO.actualizar(p);
        consola.mensaje("Producto actualizado.");
    }

    /** Resumen del inventario con Collections.max/min y la clase Math. */
    public void reporteInventario() throws SQLException {
        List<Producto> lista = productoDAO.listar();
        if (lista.isEmpty()) {
            consola.mensaje("No hay productos para el reporte.");
            return;
        }
        Comparator<Producto> porPrecio = Comparator.comparingDouble(Producto::getPrecio);
        Producto masCaro = Collections.max(lista, porPrecio);
        Producto masBarato = Collections.min(lista, porPrecio);
        double valorInventario = 0;
        int perecibles = 0;
        List<Producto> vendibles = new ArrayList<>();
        for (Producto p : lista) {
            valorInventario += p.precioFinal() * p.getStock();
            if (p instanceof ProductoPerecible) {
                perecibles++;
            }
            if (p.sePuedeVender()) {
                vendibles.add(p);
            }
        }
        consola.titulo("REPORTE DE INVENTARIO");
        consola.mensaje("Total de productos: " + lista.size() + " (perecibles: " + perecibles + ")");
        consola.mensaje(String.format("Más caro:   %s - S/ %.2f", masCaro.getNombre(), masCaro.getPrecio()));
        consola.mensaje(String.format("Más barato: %s - S/ %.2f", masBarato.getNombre(), masBarato.getPrecio()));
        consola.mensaje(String.format("Diferencia de precio: S/ %.2f",
                Calculos.diferencia(masCaro.getPrecio(), masBarato.getPrecio())));
        consola.mensaje(String.format("Valor del inventario (con descuentos): S/ %.2f", valorInventario));
        if (!vendibles.isEmpty()) {
            Producto sugerido = vendibles.get(Calculos.numeroAleatorio(0, vendibles.size() - 1));
            consola.mensaje("Producto sugerido del día (aleatorio): " + sugerido.getNombre());
        }
    }
}
