package com.isil.ventas;

import com.isil.ventas.modelo.Cliente;
import com.isil.ventas.modelo.DetalleVenta;
import com.isil.ventas.modelo.Producto;
import com.isil.ventas.modelo.ProductoPerecible;
import com.isil.ventas.modelo.Venta;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ProductoYVentaTest {

    private ProductoPerecible perecible(int dias) {
        return new ProductoPerecible(2, "Leche", 10.0, 5, LocalDate.now().plusDays(dias));
    }

    @Test
    void elDescuentoDependeDeLosDiasParaVencer() {
        assertEquals(7.0, perecible(5).precioFinal(), 0.0001);    // 30 %
        assertEquals(8.5, perecible(10).precioFinal(), 0.0001);   // 15 %
        assertEquals(10.0, perecible(20).precioFinal(), 0.0001);  // sin descuento
    }

    @Test
    void unProductoVencidoNoSePuedeVender() {
        assertFalse(perecible(0).sePuedeVender());
    }

    @Test
    void laVentaSumaLineasDelMismoProductoYCalculaElTotal() {
        Venta venta = new Venta(new Cliente(1, "12345678", "Ana Torres", "ana@correo.com"));
        Producto arroz = new Producto(1, "Arroz", 6.50, 50);
        venta.agregarDetalle(new DetalleVenta(arroz, 2));
        venta.agregarDetalle(new DetalleVenta(arroz, 3));

        assertEquals(1, venta.getDetalles().size());
        assertEquals(5, venta.cantidadDe(1));
        assertEquals(32.50, venta.subtotal(), 0.0001);
        assertEquals(5.85, venta.igv(), 0.0001);
        assertEquals(38.35, venta.total(), 0.0001);
    }
}
