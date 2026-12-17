# Sistema de Ventas POO

Evaluación Integral Final de Programación Orientada a Objetos, ISIL.

## Video de exposición
**YouTube:** <https://drive.google.com/file/d/1CyFKo2tXbQd2frXqt-fhXazdGeGFqG7Q/view?usp=sharing>

## Datos del curso
| | |
|---|---|
| Institución | ISIL |
| Curso | Programación Orientada a Objetos (código 3663) |
| Docente | Wilder Julio Espinoza Bravo |
| Fecha | 15/12/2026 |

## Integrantes
- Ángel Fernando Reyes Moreno
- César Augusto Maguiña Robles

## Propósito
Un comercio pequeño necesita controlar sus clientes, su inventario y sus ventas, y no vender productos
vencidos ni sin stock. Esta aplicación de consola en Java resuelve ese caso y guarda la información en
**SQL Server** mediante **JDBC**.

## Funcionalidades
| Módulo | Opciones |
|---|---|
| Clientes | Registrar (DNI único), listar ordenados, buscar por nombre o DNI |
| Productos | Registrar normal o perecible, listar por nombre o precio, buscar, stock bajo, actualizar precio y stock |
| Ventas | Registrar con carrito e IGV (18 %), listar, ver detalle |
| Reportes | Resumen del inventario y ranking de productos más vendidos |

## Reglas de negocio
- Un producto perecible tiene **30 %** de descuento si vence en 7 días o menos y **15 %** si vence en 15 días o menos.
- Un producto vencido o sin stock no se puede vender.
- No se puede vender más que el stock disponible, contando lo que ya está en el carrito.
- La venta se guarda en una **transacción**: se registra todo o no se registra nada.

## Tecnologías
Java 17 · Maven (con Maven Wrapper) · Microsoft SQL Server · JDBC (`mssql-jdbc`) · JUnit 5 · Git y GitHub

## Diagrama de clases
```mermaid
classDiagram
    class Persona {
        <<abstract>>
        -int id
        -String nombre
        -String email
        +tipo()* String
    }
    class Cliente {
        -String dni
    }
    class Descontable {
        <<interface>>
        +calcularDescuento() double
    }
    class Producto {
        -String nombre
        -double precio
        -int stock
        +precioFinal() double
        +sePuedeVender() boolean
    }
    class ProductoPerecible {
        -LocalDate fechaVencimiento
        +calcularDescuento() double
        +sePuedeVender() boolean
    }
    class Venta {
        -LocalDate fecha
        +agregarDetalle(d)
        +total() double
    }
    class DetalleVenta {
        -int cantidad
        +getSubtotal() double
    }
    Persona <|-- Cliente
    Descontable <|.. Producto
    Producto <|-- ProductoPerecible
    Cliente "1" <-- "*" Venta
    Venta "1" *-- "*" DetalleVenta
    DetalleVenta --> Producto
```

## Estructura del proyecto
```
├── pom.xml, mvnw.cmd          Maven (no hace falta instalarlo)
├── ejecutar.ps1               ejecutar, crear la BD, probar y generar evidencia
├── db.properties.example      plantilla de la configuración de conexión
├── sql/script_bd.sql          crea la base VentasISIL con datos de ejemplo
├── docs/                      entradas de la demostración y evidencias
└── src
    ├── main/java/com/isil/ventas
    │   ├── Main.java          punto de entrada y menú
    │   ├── vista              entrada y salida por consola
    │   ├── modelo             clases del negocio
    │   ├── dao                persistencia con JDBC
    │   └── util               cálculos (Math) y validaciones (String)
    └── test/java              pruebas unitarias
```

## Cómo cumple la consigna
| Requisito | Dónde se aplica |
|---|---|
| Clases, atributos, constructores, métodos | Paquete `modelo` (constructores parametrizados y sobrecargados) |
| Estructuras selectivas y repetitivas | `if/else`, `switch`, `do-while`, `while`, `for` en `Main`, `vista` y `modelo` |
| Métodos de `Math` | `Calculos`: `round`, `abs`, `random`, `floor` |
| Métodos de `String` | `Validador`: `length`, `trim`, `substring`, `toUpperCase`, `toLowerCase`, `indexOf`, `contains`, `split`, `toCharArray` |
| Colecciones | `ArrayList`, `HashSet`, `HashMap`, `Iterator.remove()`, `Comparator`, `Collections.max/min` |
| Herencia, clase abstracta, interfaz | `Persona` → `Cliente`; `Descontable` → `Producto` → `ProductoPerecible` |
| Encapsulamiento | Atributos `private` con métodos de acceso |
| Sobrescritura y polimorfismo | `calcularDescuento()`, `sePuedeVender()`, `tipo()` |
| Persistencia | Paquete `dao` con `PreparedStatement` y transacciones |
| Interfaz | Consola con menú por módulos |

## Instrucciones de ejecución

### Requisitos
- JDK 17 o superior.
- Microsoft SQL Server (Developer o Express). `sqlcmd` o SSMS para crear la base.
- Internet la primera vez (se descargan Maven y las dependencias).

### Opción A: PowerShell (recomendada)
```powershell
git clone https://github.com/cesarjl2312-svg/curso-poo-ei.git
cd curso-poo-ei
powershell -ExecutionPolicy Bypass -File .\ejecutar.ps1 -Clave "TU_CLAVE" -CrearBD
```
`-CrearBD` borra y vuelve a crear las tablas. Para las siguientes ejecuciones se quita ese parámetro.
Si usas una instancia Express, fija su puerto TCP en 1433 (ver abajo).

### Opción B: IntelliJ IDEA
1. Ejecutar `sql/script_bd.sql` en SSMS (F5).
2. Copiar `db.properties.example` como `db.properties` y escribir la clave.
3. Abrir la carpeta del proyecto, cargar Maven y ejecutar `Main`.

### Pruebas y evidencia
```powershell
powershell -ExecutionPolicy Bypass -File .\ejecutar.ps1 -Clave "TU_CLAVE" -Pruebas
powershell -ExecutionPolicy Bypass -File .\ejecutar.ps1 -Clave "TU_CLAVE" -CrearBD -Evidencia
```
El segundo comando recorre el menú y guarda la salida real en
[`docs/evidencias/ejecucion.txt`](docs/evidencias/ejecucion.txt).

### Si aparece "Connection refused" en el puerto 1433
1. Abrir **SQL Server Configuration Manager** (`Win + R`, `SQLServerManager16.msc`; 15 para SQL Server 2019).
2. En *Protocols*, habilitar **TCP/IP**; en *IP Addresses > IPAll*, dejar vacío *TCP Dynamic Ports* y poner `1433` en *TCP Port*.
3. Reiniciar el servicio de SQL Server.
4. En SSMS, activar *SQL Server and Windows Authentication mode* y habilitar el usuario `sa` con su clave.
