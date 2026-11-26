# NóminaLibre

Parcial del tercer corte — Programación 1 — Universidad Libre

- **Estudiante:** Juan David Aguilera
- **Variante:** 3 — Nómina NóminaLibre
- **Patrón de diseño:** Observer
- **Motor de base de datos:** MySQL de XAMPP (MariaDB), JDBC con `com.mysql:mysql-connector-j`
- **Interfaz gráfica:** Java Swing

## Cómo ejecutar

Requisitos: JDK 17 o superior, Maven (NetBeans ya lo trae) y XAMPP.

1. Abrir el panel de XAMPP y pulsar **Start** en **MySQL** (Apache solo hace falta si va a usar phpMyAdmin).
2. Crear la base de datos. Hay dos opciones:
   - **Automática:** al iniciar, la aplicación ejecuta `database/nominalibre.sql`, que crea la base `nominalibre` y sus tablas si no existen.
   - **Manual:** en phpMyAdmin (`http://localhost/phpmyadmin`) ir a la pestaña *SQL*, pegar el contenido de `database/nominalibre.sql` y ejecutarlo.
3. Ejecutar la aplicación:
   - **NetBeans:** `File > Open Project`, seleccionar la carpeta `NominaLibre` y pulsar *Run Project* (F6). La primera vez Maven descarga el driver de MySQL.
   - **Consola:**
     ```bash
     mvn clean package
     java -jar target/NominaLibre-1.0-jar-with-dependencies.jar
     ```

### Datos de conexión

Están en `src/main/resources/db.properties`. Por defecto son los de XAMPP:

```properties
db.host=localhost
db.puerto=3306
db.nombre=nominalibre
db.usuario=root
db.clave=
```

Si su MySQL tiene contraseña u otro puerto, cámbielos ahí (o ponga un `db.properties` en la carpeta desde donde se ejecuta, que tiene prioridad).
Si MySQL está apagado, la aplicación no se cierra: muestra un mensaje pidiendo iniciarlo en XAMPP.

## Base de datos

Script: [`database/nominalibre.sql`](database/nominalibre.sql) (2 tablas, motor InnoDB).

| Tabla | Contenido |
|---|---|
| `trabajador` | `documento` (PK), nombre, fecha de ingreso, tipo (`ENUM`), valor base (salario, contrato o valor hora) y horas del mes |
| `liquidacion` | pago de un trabajador en un mes (`periodo` AAAA-MM), FK a `trabajador` con `ON DELETE CASCADE`, el valor base y las horas con que se liquidó, pago, bono y total. Un pago por trabajador y mes (`UNIQUE`): si se liquida de nuevo el mismo mes, se reemplaza (`ON DUPLICATE KEY UPDATE`) |

## Estructura

```
com.gitb.juandaaguilera.nominalibre
├── NominaLibre.java           punto de entrada
├── modelo/                    Trabajador (abstracta), EmpleadoPlanta, Contratista, EmpleadoPorHoras,
│                              Bonificable (interface), TipoTrabajador, Liquidacion
├── excepciones/               NominaException, DocumentoInvalidoException, SalarioInvalidoException,
│                              HorasInvalidasException, DatoInvalidoException, PersistenciaException
├── persistencia/              ConfiguracionBD (lee db.properties), ConexionBD (vinculación con MySQL),
│                              InicializadorBD (ejecuta el script), TrabajadorDAO + TrabajadorDAOJdbc,
│                              LiquidacionDAO + LiquidacionDAOJdbc, ResumenNomina
├── patron/                    Liquidador (sujeto), LiquidacionObserver, ContabilidadObserver,
│                              AlertaObserver, Notificador
├── servicio/                  GestorNomina (reglas que usan la base de datos)
└── vista/                     VentanaPrincipal, PanelTrabajadores, PanelLiquidacion, PanelConsultas
```

## Diseño

- **Herencia y polimorfismo:** `Trabajador` es abstracta y cada subclase implementa `calcularPago()`.
  El total es `calcularPago() + calcularBono(fecha)`; no se usa `instanceof` ni `switch` sobre el tipo.
- **Interface `Bonificable`:** la implementan solo `EmpleadoPlanta` y `EmpleadoPorHoras`
  (1 % del pago por año completo a la fecha de liquidación, máximo 10 %). `Contratista` hereda el bono 0.
- **Encapsulamiento:** atributos privados; los setters validan antes de modificar el objeto y lanzan la excepción propia.
- **Reconstrucción:** al leer de la base, `TipoTrabajador.valueOf(tipo).crear(...)` crea la subclase correcta.
  Cada pago guarda el valor base y las horas con que se liquidó, así el cálculo da lo mismo al reabrir.
- **Observer:** `Liquidador` liquida, guarda y notifica a una lista de `LiquidacionObserver` sin conocer las clases concretas.
  `ContabilidadObserver` acumula el total de la sesión (se ve en la pestaña de liquidación y se muestra al cerrar la ventana).
  `AlertaObserver` avisa cuando un pago supera $8.000.000. La casilla *Alerta…* de la ventana quita y vuelve a agregar el observador.

## Uso

1. **Trabajadores:** elegir el tipo (se habilitan solo sus campos), llenar el formulario y *Guardar*.
   Para editar, seleccionar la fila, modificar y *Guardar*. *Eliminar seleccionado* pide confirmación.
2. **Liquidación y pagos:** elegir trabajador, mes, año y fecha de liquidación (por defecto el último día del mes).
   Para los empleados por horas se pueden indicar las horas del mes. La tabla muestra todos los pagos con pago, bono y total.
3. **Consultas:** elegir mes y año y pulsar
   a) *Total de la nómina por tipo* o b) *Trabajadores sin pago en el mes*.

## Casos de prueba (noviembre de 2026, fecha 2026-11-30)

| # | Caso | Resultado esperado |
|---|---|---|
| 1 | Planta 1012345678, ingreso 2019-03-15, salario $2.700.000 | pago $2.900.000 (incluye auxilio), bono 7 % $203.000, total $3.103.000 |
| 2 | Planta 52123456, ingreso 2024-12-01, salario $2.900.000 | pago $2.900.000 (sin auxilio), bono 1 % $29.000, total $2.929.000 |
| 3 | Contratista 80765432, ingreso 2025-01-10, contrato $9.500.000 | pago $8.455.000, bono $0, total $8.455.000 → **alerta** |
| 4 | Por horas 1033221100, ingreso 2014-06-30, 182 h a $22.000 | pago $4.125.000, bono 10 % (máximo) $412.500, total $4.537.500 |
| 5 | Contratista con contrato $1.200.000 | `SalarioInvalidoException` |
| 6 | Documento ya existente | `DocumentoInvalidoException` |
| 7 | Liquidar 320 horas | `HorasInvalidasException` |
| 8 | Quitar la alerta y liquidar el contratista en diciembre | se guarda el pago de $8.455.000 sin alerta |
| 9 | Cerrar y volver a abrir | la tabla de pagos muestra los mismos pago, bono y total |
