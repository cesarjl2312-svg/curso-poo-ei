package com.isil.ventas.modelo;

import java.util.Objects;

/**
 * HERENCIA: Cliente hereda de Persona (extends) y usa super() en el constructor.
 */
public class Cliente extends Persona {

    private String dni;

    public Cliente(int id, String dni, String nombre, String email) {
        super(id, nombre, email);   // invoca al constructor de la superclase
        this.dni = dni;
    }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    // SOBRESCRITURA del método abstracto de Persona
    @Override
    public String tipo() {
        return "Cliente";
    }

    @Override
    public String toString() {
        return super.toString() + " | DNI: " + dni;
    }

    // equals/hashCode por DNI: necesarios para usar HashSet sin duplicados
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente)) return false;
        Cliente otro = (Cliente) o;
        return Objects.equals(dni, otro.dni);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dni);
    }
}
