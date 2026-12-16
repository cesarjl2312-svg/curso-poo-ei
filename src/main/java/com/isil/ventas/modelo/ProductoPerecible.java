package com.isil.ventas.modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * HERENCIA + POLIMORFISMO (sobrescritura en tiempo de ejecución).
 * Un producto perecible recibe descuento automático cuando está próximo a vencer.
 */
public class ProductoPerecible extends Producto {

    private LocalDate fechaVencimiento;

    public ProductoPerecible(int id, String nombre, double precio, int stock, LocalDate fechaVencimiento) {
        super(id, nombre, precio, stock);
        this.fechaVencimiento = fechaVencimiento;
    }

    public ProductoPerecible(String nombre, double precio, int stock, LocalDate fechaVencimiento) {
        this(0, nombre, precio, stock, fechaVencimiento);
    }

    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public long diasParaVencer() {
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
    }

    // SOBRESCRITURA: regla de negocio con estructuras selectivas
    @Override
    public double calcularDescuento() {
        long dias = diasParaVencer();
        if (dias <= 0) {
            return getPrecio();            // vencido: no tiene valor (no debería venderse)
        } else if (dias <= 7) {
            return getPrecio() * 0.30;     // vence en 7 días o menos: 30%
        } else if (dias <= 15) {
            return getPrecio() * 0.15;     // vence en 15 días o menos: 15%
        }
        return 0;
    }

    public boolean estaVencido() {
        return diasParaVencer() <= 0;
    }

    // SOBRESCRITURA: además de tener stock, no debe estar vencido
    @Override
    public boolean sePuedeVender() {
        return super.sePuedeVender() && !estaVencido();
    }

    @Override
    public String tipo() {
        String estado = estaVencido() ? "VENCIDO " : "vence ";
        return "PERECIBLE (" + estado + fechaVencimiento + ")";
    }
}
