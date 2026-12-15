package com.isil.ventas.util;

/** Utilitarios numéricos: uso de la clase nativa Math. */
public class Calculos {

    public static final double TASA_IGV = 0.18;

    private Calculos() { }

    /** Redondea a 2 decimales usando Math.round. */
    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    public static double calcularIGV(double subtotal) {
        return redondear(subtotal * TASA_IGV);
    }

    /** Número entero aleatorio entre min y max (ambos incluidos) con Math.random. */
    public static int numeroAleatorio(int min, int max) {
        return (int) Math.floor(Math.random() * (max - min + 1)) + min;
    }

    /** Valor absoluto de la diferencia entre dos precios (Math.abs). */
    public static double diferencia(double a, double b) {
        return Math.abs(a - b);
    }
}
