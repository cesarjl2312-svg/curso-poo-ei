package com.isil.ventas;

import com.isil.ventas.dao.Conexion;
import com.isil.ventas.vista.ClienteMenu;
import com.isil.ventas.vista.Consola;
import com.isil.ventas.vista.ProductoMenu;
import com.isil.ventas.vista.VentaMenu;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Punto de entrada del sistema de ventas.
 * Verifica la conexión con la base de datos y muestra el menú principal.
 * Cada grupo de opciones se delega a su propia clase del paquete "vista".
 */
public class Main {

    public static void main(String[] args) {
        Consola consola = new Consola();

        try (Connection cn = Conexion.getConnection()) {
            consola.mensaje("Conexión con la base de datos: OK");
        } catch (SQLException e) {
            consola.mensaje("No se pudo conectar con la base de datos: " + e.getMessage());
            consola.mensaje("Revisa que SQL Server esté encendido y la clave configurada (ver README).");
            return;
        }

        ejecutarMenu(consola, new ClienteMenu(consola), new ProductoMenu(consola), new VentaMenu(consola));
    }

    private static void ejecutarMenu(Consola consola, ClienteMenu clientes,
                                     ProductoMenu productos, VentaMenu ventas) {
        int opcion;
        do {
            mostrarMenu(consola);
            opcion = consola.leerEntero("Elige una opción: ");
            try {
                switch (opcion) {
                    case 1: clientes.registrar(); break;
                    case 2: clientes.listar(); break;
                    case 3: clientes.buscar(); break;
                    case 4: productos.registrar(); break;
                    case 5: productos.listar(); break;
                    case 6: productos.buscar(); break;
                    case 7: productos.stockBajo(); break;
                    case 8: productos.actualizar(); break;
                    case 9: ventas.registrar(); break;
                    case 10: ventas.listar(); break;
                    case 11: ventas.verDetalle(); break;
                    case 12: productos.reporteInventario(); break;
                    case 13: ventas.masVendidos(); break;
                    case 0: consola.mensaje("Hasta pronto."); break;
                    default: consola.mensaje("Opción no válida.");
                }
            } catch (SQLException e) {
                consola.mensaje("Error de base de datos: " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private static void mostrarMenu(Consola consola) {
        consola.titulo("SISTEMA DE VENTAS (ISIL - POO)");
        consola.mensaje(" CLIENTES    1. Registrar     2. Listar      3. Buscar");
        consola.mensaje(" PRODUCTOS   4. Registrar     5. Listar      6. Buscar");
        consola.mensaje("             7. Stock bajo    8. Actualizar precio y stock");
        consola.mensaje(" VENTAS      9. Registrar    10. Listar     11. Ver detalle");
        consola.mensaje(" REPORTES   12. Inventario   13. Más vendidos");
        consola.mensaje("             0. Salir");
    }
}
