# Sistema de Ventas - Evaluación Integral Final de POO

## Datos del curso
- **Institución:** ISIL
- **Curso:** Programación Orientada a Objetos (código 3663)
- **Docente:** Wilder Julio Espinoza Bravo
- **Fecha:** 15/12/2026

## Integrantes
- Ángel Fernando Reyes Moreno
- César Augusto Maguiña Robles

## Propósito
Aplicación de consola en Java para gestionar **clientes, productos y ventas** de un comercio.
Integra los temas del curso: clases y objetos, estructuras de control, `Math` y `String`,
colecciones, herencia, clase abstracta, interfaz, encapsulamiento, polimorfismo y persistencia con **JDBC** sobre **SQL Server**.

## Tecnologías
- Java 17 o superior
- Maven (gestión de dependencias)
- Microsoft SQL Server + SQL Server Management Studio (SSMS)
- Driver `mssql-jdbc`
- IntelliJ IDEA 2026.2.3

## Estructura del proyecto
```
SistemaVentasPOO
├── pom.xml
├── sql/script_bd.sql                      <- crea la base de datos VentasISIL
└── src/main/java/com/isil/ventas
    ├── Main.java                          <- menú de consola (punto de entrada)
    ├── modelo
    │   ├── Persona.java                   <- clase abstracta (encapsulamiento)
    │   ├── Cliente.java                   <- herencia (extends Persona, super())
    │   ├── Descontable.java               <- interfaz
    │   ├── Producto.java                  <- implementa Descontable
    │   ├── ProductoPerecible.java         <- herencia + sobrescritura (polimorfismo)
    │   ├── DetalleVenta.java
    │   └── Venta.java                     <- relación Cliente + lista de detalles
    ├── dao                                <- persistencia JDBC
    │   ├── Conexion.java
    │   ├── ClienteDAO.java
    │   ├── ProductoDAO.java
    │   └── VentaDAO.java                  <- transacción commit/rollback
    └── util
        ├── Calculos.java                  <- clase Math
        └── Validador.java                 <- clase String
```

## Cómo cumple la consigna
| Requisito | Dónde se aplica |
|---|---|
| Clases, atributos, constructores, métodos | Paquete `modelo` (constructores parametrizados y sobrecargados) |
| Estructuras selectivas y repetitivas | `if/else`, `switch`, `do-while`, `while`, `for each` en `Main`, `ProductoPerecible`, `Venta` |
| Métodos de `Math` | `Calculos`: `round`, `abs`, `random`, `floor` |
| Métodos de `String` | `Validador`: `length`, `trim`, `substring`, `toUpperCase`, `toLowerCase`, `indexOf`, `contains`, `split`, `toCharArray` |
| Colecciones | `ArrayList`, `HashSet` (DNI únicos), `Collections.sort/max/min`, `Iterator.remove()`, `Comparator` |
| Herencia, clase abstracta, interfaz | `Persona` (abstracta) -> `Cliente`; `Descontable` -> `Producto` -> `ProductoPerecible` |
| Encapsulamiento | Atributos `private` con getters/setters |
| Sobrescritura / polimorfismo | `calcularDescuento()`, `tipo()` y `toString()` según el tipo real del producto |
| Persistencia JDBC | Paquete `dao` con `PreparedStatement` y transacciones |
| Interfaz | Consola con menú de 9 opciones |

## Requisitos previos
- JDK 17 o superior instalado.
- Microsoft SQL Server (Developer o Express) y SQL Server Management Studio (SSMS).
- IntelliJ IDEA con conexión a internet (Maven descarga el driver JDBC la primera vez).

## Instrucciones de ejecución

### Paso 1. Configurar SQL Server (una sola vez)
Si al ejecutar aparece el error *"No se pudo realizar la conexión TCP/IP al host localhost, puerto 1433 ... Connection refused"*,
SQL Server no está aceptando conexiones TCP. Se soluciona así:

**1.1. Abrir SQL Server Configuration Manager.**
Buscarlo en el menú Inicio de Windows. Si no aparece, presionar `Win + R`, escribir `SQLServerManager16.msc` y Enter
(el número cambia según la versión: `15` para SQL Server 2019, `16` para SQL Server 2022).

**1.2. Activar TCP/IP.**
- Ir a *SQL Server Network Configuration > Protocols for ...* (puede decir `MSSQLSERVER` o `SQLEXPRESS`).
- Clic derecho en **TCP/IP** y elegir **Enable**.

**1.3. Fijar el puerto 1433.**
- Doble clic en **TCP/IP**, pestaña **IP Addresses**.
- Bajar hasta la sección **IPAll**.
- Dejar **TCP Dynamic Ports** vacío.
- En **TCP Port** escribir `1433`.
- Aceptar.

**1.4. Reiniciar el servicio.**
En *SQL Server Services*, clic derecho en *SQL Server (...)* y elegir **Restart**.

**1.5. Verificar la autenticación y el usuario `sa`.**
- En SSMS, clic derecho sobre el nombre del servidor > **Properties** > **Security**, y marcar
  **SQL Server and Windows Authentication mode**. Aceptar y reiniciar el servicio otra vez.
- En el Explorador de objetos: *(servidor) > Security > Logins > sa* (doble clic).
  - Página **General**: elegir *SQL Server authentication* y escribir una clave.
  - Página **Status** (lista "Select a page" a la izquierda): *Permission to connect* = **Grant** y *Login* = **Enabled**.

### Paso 2. Crear la base de datos
Abrir `sql/script_bd.sql` en SSMS y ejecutarlo completo con F5 (crea la base `VentasISIL`, las tablas y datos de ejemplo).

### Paso 3. Configurar las credenciales
El usuario y la clave por defecto están en `src/main/java/com/isil/ventas/dao/Conexion.java` (`sa` / `TuClave123`).
Cambiar la clave por la propia, o definir las variables de entorno `DB_URL`, `DB_USER` y `DB_PASS`
(en IntelliJ: *Run > Edit Configurations > Environment variables*).

Si se usa una instancia con nombre (por ejemplo `SQLEXPRESS`) sin fijar el puerto 1433, la URL puede ser:
`jdbc:sqlserver://localhost;instanceName=SQLEXPRESS;databaseName=VentasISIL;encrypt=true;trustServerCertificate=true`
(requiere el servicio *SQL Server Browser* iniciado).

### Paso 4. Abrir y ejecutar en IntelliJ IDEA
1. *File > Open* y seleccionar la carpeta del proyecto (detecta `pom.xml`). Elegir **Trust Project**.
2. Clic en **Load Maven Project** y esperar a que termine la descarga del driver.
3. Si lo pide, configurar un JDK 17 o superior (*Setup SDK*).
4. Abrir `src/main/java/com/isil/ventas/Main.java` y presionar el triángulo verde junto a `main` > **Run 'Main.main()'**.
5. Usar el menú en la consola escribiendo el número de la opción.

### Errores frecuentes
| Mensaje | Causa y solución |
|---|---|
| `Connection refused ... puerto 1433` | TCP/IP desactivado o sin puerto fijo. Repetir el Paso 1 (1.2 a 1.4). |
| `Login failed for user 'sa'` | Clave incorrecta, `sa` deshabilitado o falta el modo mixto. Revisar 1.5 y `Conexion.java`. |
| `Cannot open database "VentasISIL"` | No se ejecutó `sql/script_bd.sql`. Hacer el Paso 2. |
| `Project JDK is not defined` | Configurar un JDK 17+ en IntelliJ (*File > Project Structure > SDK*). |

## Flujo de uso sugerido
1. Opción 4: ver productos de ejemplo.
2. Opción 1: registrar un cliente.
3. Opción 7: registrar una venta (se calcula subtotal, IGV 18 % y total; el stock se descuenta).
4. Opciones 8 y 9: ver ventas y reporte.

## Evidencia de funcionamiento
Capturas de pantalla en la carpeta `capturas/` (agregar antes de entregar).

## Video de exposición
YouTube: **PEGAR_AQUI_EL_ENLACE_DEL_VIDEO** (exposición con cámaras encendidas)
