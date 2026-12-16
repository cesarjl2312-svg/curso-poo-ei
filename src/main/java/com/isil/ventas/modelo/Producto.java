package com.isil.ventas.modelo;

import com.isil.ventas.util.Calculos;

/**
 * Clase Producto: implementa la interfaz Descontable.
 * Atributos encapsulados (private). Dos constructores.
 */
public class Producto implements Descontable {

    private int id;
    private String nombre;
    private double precio;
    private int stock;

    // Constructor con argumentos (parametrizado)
    public Producto(int id, String nombre, double precio, int stock) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
    }

    // Constructor para productos aún no guardados en la BD
    public Producto(String nombre, double precio, int stock) {
        this(0, nombre, precio, stock);
    }

    // Producto normal: sin descuento
    @Override
    public double calcularDescuento() {
        return 0;
    }

    /** Precio unitario luego de aplicar el descuento (usa Math.round vía Calculos). */
    public double precioFinal() {
        return Calculos.redondear(precio - calcularDescuento());
    }

    /** Regla de negocio: solo se vende si hay stock. Las subclases pueden exigir más. */
    public boolean sePuedeVender() {
        return stock > 0;
    }

    /** Descripción del tipo de producto; se sobrescribe en subclases. */
    public String tipo() {
        return "NORMAL";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return String.format("#%d | %-24s | S/ %8.2f | precio final S/ %8.2f | stock %3d | %s",
                id, nombre, precio, precioFinal(), stock, tipo());
    }
}
