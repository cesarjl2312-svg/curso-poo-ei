package com.isil.ventas.vista;

import com.isil.ventas.dao.ClienteDAO;
import com.isil.ventas.modelo.Cliente;
import com.isil.ventas.util.Validador;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Opciones del menú relacionadas con clientes. */
public class ClienteMenu {

    private final Consola consola;
    private final ClienteDAO clienteDAO = new ClienteDAO();

    public ClienteMenu(Consola consola) {
        this.consola = consola;
    }

    public void registrar() throws SQLException {
        String dni = consola.leerTexto("DNI (8 dígitos): ");
        if (!Validador.dniValido(dni)) {
            consola.mensaje("DNI inválido: deben ser 8 dígitos numéricos.");
            return;
        }
        // HashSet: equals y hashCode de Cliente usan el DNI, así se detectan duplicados
        Set<Cliente> existentes = new HashSet<>(clienteDAO.listar());
        if (existentes.contains(new Cliente(0, dni, "", ""))) {
            consola.mensaje("Ya existe un cliente con ese DNI.");
            return;
        }
        String nombre = consola.leerTexto("Nombre completo: ");
        if (!Validador.nombreValido(nombre)) {
            consola.mensaje("Nombre inválido (entre 3 y 100 caracteres).");
            return;
        }
        String email = consola.leerTexto("Correo electrónico: ");
        if (!Validador.emailValido(email)) {
            consola.mensaje("Correo inválido.");
            return;
        }
        clienteDAO.insertar(new Cliente(0, dni, Validador.capitalizar(nombre), email.toLowerCase()));
        consola.mensaje("Cliente registrado correctamente.");
    }

    public void listar() throws SQLException {
        List<Cliente> lista = clienteDAO.listar();
        if (lista.isEmpty()) {
            consola.mensaje("No hay clientes registrados.");
            return;
        }
        lista.sort(Comparator.comparing(Cliente::getNombre));   // ordenar con Comparator
        for (Cliente c : lista) {
            consola.mensaje(c.toString());
        }
    }

    /** Busca por parte del nombre o del DNI. */
    public void buscar() throws SQLException {
        String texto = consola.leerTexto("Nombre o DNI a buscar: ").toLowerCase();
        boolean hallado = false;
        for (Cliente c : clienteDAO.listar()) {
            if (c.getNombre().toLowerCase().contains(texto) || c.getDni().contains(texto)) {
                consola.mensaje(c.toString());
                hallado = true;
            }
        }
        if (!hallado) {
            consola.mensaje("No se encontraron clientes.");
        }
    }
}
