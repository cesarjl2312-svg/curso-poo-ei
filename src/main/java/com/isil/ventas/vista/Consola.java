package com.isil.ventas.vista;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * Entrada y salida por consola en un solo lugar.
 * Si existe la variable de entorno DEMO_ARCHIVO, las respuestas se leen de ese archivo
 * y se muestran en pantalla (sirve para generar la evidencia de funcionamiento).
 */
public class Consola {

    private final Scanner sc;
    private final boolean demo;

    public Consola() {
        String archivo = System.getenv("DEMO_ARCHIVO");
        demo = archivo != null && !archivo.isEmpty();

        // Misma codificación que la consola de Windows, para que las tildes se vean bien
        Charset charset = StandardCharsets.UTF_8;
        if (!demo) {
            charset = System.console() != null ? System.console().charset() : Charset.defaultCharset();
        }
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, charset));

        try {
            sc = demo ? new Scanner(Files.readString(Path.of(archivo)))
                      : new Scanner(System.in, charset);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo de demostración: " + archivo, e);
        }
    }

    public void mensaje(String texto) {
        System.out.println(texto);
    }

    public void titulo(String texto) {
        System.out.println();
        System.out.println("========== " + texto + " ==========");
    }

    public String leerTexto(String pregunta) {
        System.out.print(pregunta);
        if (!sc.hasNextLine()) {          // se cerró la entrada: se termina ordenadamente
            System.out.println();
            System.exit(0);
        }
        String linea = sc.nextLine();
        if (demo) {
            System.out.println(linea);
        }
        return linea.trim();
    }

    public int leerEntero(String pregunta) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(pregunta));
            } catch (NumberFormatException e) {
                System.out.println("Ingresa un número entero válido.");
            }
        }
    }

    public double leerDecimal(String pregunta) {
        while (true) {
            try {
                double valor = Double.parseDouble(leerTexto(pregunta).replace(',', '.'));
                if (Double.isFinite(valor)) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // se vuelve a preguntar
            }
            System.out.println("Ingresa un número válido.");
        }
    }

    /** Pregunta de sí o no. */
    public boolean confirmar(String pregunta) {
        return leerTexto(pregunta + " (S/N): ").equalsIgnoreCase("S");
    }
}
