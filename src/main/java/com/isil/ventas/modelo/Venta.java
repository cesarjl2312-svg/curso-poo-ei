package com.isil.ventas.modelo;

import com.isil.ventas.util.Calculos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Venta: relaciona un Cliente con una colección de DetalleVenta. */
public class Venta {

    private int id;
    private Cliente cliente;
    private LocalDate fecha;
    private final List<DetalleVenta> detalles = new ArrayList<>();

    public Venta(Cliente cliente) {
        this.cliente = cliente;
        this.fecha = LocalDate.now();
    }

    public void agregarDetalle(DetalleVenta d) {
        detalles.add(d);
    }

    public double subtotal() {
        double suma = 0;                       // variable acumuladora
        for (DetalleVenta d : detalles) {      // for each
            suma += d.getSubtotal();
        }
        return Calculos.redondear(suma);
    }

    public double igv() {
        return Calculos.calcularIGV(subtotal());
    }

    public double total() {
        return Calculos.redondear(subtotal() + igv());
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public LocalDate getFecha() { return fecha; }
    public List<DetalleVenta> getDetalles() { return detalles; }
}
