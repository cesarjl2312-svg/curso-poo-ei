package com.isil.ventas.modelo;

import com.isil.ventas.util.Calculos;

/** Línea de una venta: un producto y la cantidad comprada. */
public class DetalleVenta {

    private Producto producto;
    private int cantidad;

    public DetalleVenta(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }

    public void sumarCantidad(int extra) {
        cantidad += extra;
    }

    public double getPrecioUnitario() {
        return producto.precioFinal();   // POLIMORFISMO: llama a la versión según el tipo real
    }

    public double getSubtotal() {
        return Calculos.redondear(getPrecioUnitario() * cantidad);
    }

    @Override
    public String toString() {
        return String.format("%-24s x%3d  S/ %8.2f", producto.getNombre(), cantidad, getSubtotal());
    }
}
