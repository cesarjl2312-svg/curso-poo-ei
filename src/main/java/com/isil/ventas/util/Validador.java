package com.isil.ventas.util;

/** Validaciones y procesamiento de texto: uso de la clase nativa String. */
public class Validador {

    private Validador() { }

    /** El DNI debe tener exactamente 8 caracteres y todos deben ser dígitos. */
    public static boolean dniValido(String dni) {
        if (dni == null || dni.trim().length() != 8) {
            return false;
        }
        for (char c : dni.trim().toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    /** Correo básico: contiene '@' y un '.' después del '@'. */
    public static boolean emailValido(String email) {
        if (email == null) return false;
        String e = email.trim();
        int arroba = e.indexOf("@");
        return e.length() <= 100 && arroba > 0 && e.indexOf("@", arroba + 1) < 0 && e.indexOf(".", arroba) > arroba + 1 && !e.endsWith(".") && !e.contains(" ");
    }

    public static boolean nombreValido(String nombre) {
        return nombre != null && nombre.trim().length() >= 3 && nombre.trim().length() <= 100;
    }

    /** El precio debe ser positivo y caber en DECIMAL(10,2). */
    public static boolean precioValido(double precio) {
        return precio >= 0.01 && precio <= 99_999_999.99;
    }

    /** Convierte "ana maría torres" en "Ana María Torres". */
    public static String capitalizar(String texto) {
        String[] palabras = texto.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : palabras) {
            if (p.isEmpty()) continue;
            sb.append(p.substring(0, 1).toUpperCase()).append(p.substring(1)).append(" ");
        }
        return sb.toString().trim();
    }
}
