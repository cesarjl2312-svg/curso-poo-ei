package com.isil.ventas;

import com.isil.ventas.util.Calculos;
import com.isil.ventas.util.Validador;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CalculosYValidadorTest {

    @Test
    void calculaElIgvRedondeado() {
        assertEquals(1.17, Calculos.calcularIGV(6.50), 0.0001);
    }

    @Test
    void validaElDni() {
        assertTrue(Validador.dniValido("12345678"));
        assertFalse(Validador.dniValido("1234567"));
        assertFalse(Validador.dniValido("1234567A"));
    }

    @Test
    void validaElCorreo() {
        assertTrue(Validador.emailValido("ana@correo.com"));
        assertFalse(Validador.emailValido("ana@correo"));
        assertFalse(Validador.emailValido("ana@@correo.com"));
    }

    @Test
    void capitalizaNombres() {
        assertEquals("Ana María Torres", Validador.capitalizar("  ana   maría TORRES "));
    }

    @Test
    void rechazaPreciosFueraDeRango() {
        assertFalse(Validador.precioValido(0));
        assertFalse(Validador.precioValido(100_000_000));
        assertTrue(Validador.precioValido(6.5));
    }
}
