# DepotControl · Depósito de contenedores
Evaluación Final Transversal · DSY1102 Programación Orientada a Objetos · Duoc UC.



**DepotControl**

Aplicación de escritorio en Java 21 + JavaFX para que el encargado de un depósito de contenedores registre qué contenedores tiene en el patio, de quién son (una naviera o un cliente), desde qué fecha están y cuánto se cobra de almacenaje. Los datos se guardan en MySQL.

**Problema que resuelve:** el encargado del depósito necesita saber qué contenedores tiene en el patio, de quién son, cuántos días llevan y cuánto cobrar de almacenaje, porque hoy lo lleva en planillas Excel y cuenta los días y calcula los cobros a mano.

## Funcionalidades

- **CRUD completo de contenedores:** registrar el ingreso, consultar, editar y registrar la salida (con confirmación).
- **Propietario naviera o cliente:** las 6 navieras vienen cargadas (CMA CGM, COSCO, HAPAG-LLOYD, MAERSK, MSC, OOCL); los clientes se registran con RUT, nombre y teléfono desde una ventana secundaria.
- **Fecha de ingreso con calendario:** los días en el patio se calculan solos contra la fecha de hoy (el día de ingreso cuenta como día 1).
- **Búsqueda en tiempo real** por código, propietario, RUT, tipo o tamaño, combinable con un filtro por tipo.
- **Costo de almacenaje polimórfico:** Dry y Reefer calculan su costo con reglas distintas.
- **Resumen:** cantidad por tipo, total de almacenaje y total de energía de los reefer.
- **Mensajes claros** ante datos inválidos, código o RUT repetido, o falta de conexión.

## Reglas del negocio

| Regla | Dónde se aplica |
|---|---|
| Tarifa diaria: 20 pies $5.000, 40 pies $8.000 | `Contenedor.getTarifaDiaria()` |
| Dry: días × tarifa | `ContenedorDry.calcularCostoAlmacenaje(int)` |
| Reefer: días × tarifa + $12.000 diarios de energía | `ContenedorReefer.calcularCostoAlmacenaje(int)` y `calcularCargoEnergia(int)` |
| Código obligatorio y único: 4 letras y 7 números (ej. MSCU1234567) | `Contenedor`, formulario y `UNIQUE` en la base |
| Días en patio = días entre la fecha de ingreso y hoy + 1 (no se guardan) | `Contenedor.getDiasEnPatio()` |
| Fecha de ingreso: no futura; al registrar o editar, de máximo 365 días atrás | `Contenedor.setFechaIngreso()` (no futura) y `Contenedor.esFechaIngresoValida()` en el formulario |
| Tamaño 20 o 40 pies | `Contenedor`, formulario y `CHECK` en la base |
| Propietario obligatorio: naviera o cliente | `Contenedor.setPropietario()`, formulario y FK en la base |
| RUT del cliente: números, guion y dígito final; se guarda con puntos (12345678-5 → 12.345.678-5); único | `Cliente`, formulario de cliente y `UNIQUE` en la base |
| Nombre del cliente con mayúscula inicial (aQUILES bailO → Aquiles Bailo); teléfono opcional de 8 a 12 dígitos | `Cliente` |
| Temperatura del reefer entre -30 y 30 °C | `ContenedorReefer`, formulario y `CHECK` en la base |

## Requisitos

- JDK 21
- IntelliJ IDEA (o Maven 3.9+)
- XAMPP con MySQL/MariaDB iniciado

## Cómo ejecutar

1. **Base de datos:** en XAMPP inicia MySQL, abre phpMyAdmin, ve a la pestaña **SQL**, pega el contenido de `sql/depotcontrol.sql` y presiona **Continuar**. Se crea la base `depotcontrol` con las 6 navieras, 2 clientes y 7 contenedores de ejemplo. Las fechas de ingreso de ejemplo son relativas al día en que se carga el script.
2. **Conexión:** en `src/main/resources/` copia `db.properties.example` con el nombre `db.properties`. Con XAMPP por defecto (usuario `root` sin contraseña) no hay que cambiar nada.
3. **Abrir el proyecto:** en IntelliJ, *File > Open* y selecciona la carpeta del proyecto (se abre como proyecto Maven). Verifica que el JDK sea 21.
4. **Ejecutar:** corre la clase `cl.duoc.depotcontrol.App`, o desde la terminal: `mvn clean javafx:run`.

## Estructura (MVC + capas)

```
src/main/java/
├── module-info.java                  Descriptor del módulo (requires, opens, exports)
└── cl/duoc/depotcontrol/
    ├── App.java                      Clase de inicio JavaFX: arma los Repository y abre la vista principal
    ├── model/                        MODELO: entidades y reglas del negocio
    │   ├── Contenedor.java           Clase abstracta (padre de Dry y Reefer)
    │   ├── ContenedorDry.java        Hereda de Contenedor
    │   ├── ContenedorReefer.java     Hereda de Contenedor e implementa Refrigerable
    │   ├── Refrigerable.java         Interfaz de los contenedores con frío
    │   ├── Propietario.java          Clase abstracta: dueño del contenedor (colaboración)
    │   ├── Naviera.java              Hereda de Propietario
    │   ├── Cliente.java              Hereda de Propietario: RUT, nombre y teléfono
    │   └── ResumenDeposito.java      Reporte: cantidad por tipo y totales
    ├── controller/                   CONTROLADOR: eventos, validación y actualización de la vista
    │   ├── MainController.java
    │   ├── ContenedorFormController.java
    │   └── ClienteFormController.java
    ├── repository/                   Centraliza las operaciones; usa la interfaz DAO
    │   ├── ContenedorRepository.java
    │   └── PropietarioRepository.java
    ├── dao/                          ACCESO A DATOS
    │   ├── ContenedorDAO.java / PropietarioDAO.java                        Interfaces (contrato)
    │   ├── ContenedorBaseDatosDAO.java / PropietarioBaseDatosDAO.java      Implementación MySQL
    │   └── PersistenciaException.java / DatoDuplicadoException.java    Excepciones propias
    └── conexion/
        └── ConexionBD.java           Única clase que conoce la conexión (lee db.properties)

src/main/resources/
├── db.properties.example             Plantilla de conexión (db.properties no se sube a Git)
└── cl/duoc/depotcontrol/view/        VISTA: archivos FXML (Scene Builder) y estilos
    ├── main-view.fxml
    ├── contenedor-form-view.fxml
    ├── cliente-form-view.fxml
    └── styles.css

sql/depotcontrol.sql                  Script de la base de datos
docs/MER_Barker.png                   Modelo entidad-relación (notación Barker)
docs/MER_Relacional.png               Modelo relacional con PK y FK
```

## Recorrido de una operación (botón Registrar ingreso)

Vista (`contenedor-form-view.fxml`) → `ContenedorFormController.onGuardar()` valida el formulario → `ContenedorRepository.guardar()` → `ContenedorDAO.insertar()` (implementado por `ContenedorBaseDatosDAO`, con `PreparedStatement` y transacción) → MySQL → el formulario se cierra y devuelve el contenedor → `MainController` actualiza la `ObservableList` → la `TableView` muestra el cambio.

## Datos de ejemplo

Días y costo contados el mismo día en que se carga el script:

| Código | Tipo | Tamaño | Propietario | Días | Costo |
|---|---|---|---|---|---|
| CMAU9998887 | Dry | 20 | CMA CGM (naviera) | 1 | $5.000 |
| CSNU5554443 | Dry | 40 | COSCO (naviera) | 7 | $56.000 |
| FRVU2223334 | Reefer (2,0 °C) | 40 | Frutícola del Valle Ltda (cliente) | 4 | $80.000 |
| HLXU4445556 | Reefer (4,5 °C) | 20 | HAPAG-LLOYD (naviera) | 2 | $34.000 |
| MAEU1112223 | Dry | 20 | MAERSK (naviera) | 10 | $50.000 |
| MSCU1234567 | Dry | 40 | MSC (naviera) | 5 | $40.000 |
| OOLU7654321 | Reefer (-18 °C) | 40 | OOCL (naviera) | 3 | $60.000 |

Total almacenaje: $325.000 (energía reefer: $108.000). Los días aumentan solos con el paso de los días; para volver a estos valores, carga de nuevo el script.

## Notas de mantenimiento

- **Formato del código:** se valida solo el formato (4 letras y 7 números), no el dígito verificador de la norma ISO 6346. Si se quisiera validar, iría en `Contenedor.esCodigoValido()`.
- **Tarifas:** están como constantes en `Contenedor` y `ContenedorReefer`; si cambian, se actualizan ahí.
- **Navieras:** las 6 navieras se cargan en el script. Si el depósito empieza a trabajar con otra, se agrega con un `INSERT` en la tabla `propietario` con tipo `NAVIERA`.
- **Formato del RUT:** solo se valida la forma general (números, guion y dígito final), no el dígito verificador, para poder probar con RUT de ejemplo. Si la normativa o el negocio exige validarlo, se agrega en `Cliente.esRutValido()`. Lo mismo con el formato del teléfono si cambia la numeración en Chile.
- **Fecha de hoy:** los días en patio dependen del reloj del computador. Si la fecha del equipo está mal, los días y costos también lo estarán.
