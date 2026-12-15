package com.isil.ventas.modelo;

/**
 * INTERFAZ: define un comportamiento común (calcular descuento)
 * que implementan las clases cuyos objetos pueden tener descuento.
 */
public interface Descontable {

    /** Retorna el monto de descuento por unidad. */
    double calcularDescuento();
}
