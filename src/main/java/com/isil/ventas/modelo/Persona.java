package com.isil.ventas.modelo;

/**
 * Clase abstracta base (superclase). No se puede instanciar.
 * Aplica ENCAPSULAMIENTO: atributos private + getters/setters.
 */
public abstract class Persona {

    private int id;
    private String nombre;
    private String email;

    public Persona(int id, String nombre, String email) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
    }

    // Método abstracto: cada subclase lo implementa a su manera
    public abstract String tipo();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return tipo() + " #" + id + " | " + nombre + " | " + email;
    }
}
