# LuzEscena

Aplicación de escritorio para gestionar reservas de iluminación para eventos (FocoLED y Proyector), con cálculo automático del costo, control de estados y persistencia en MySQL.

- **Integrantes:** Rosita Rivera y Rafael Valero
- **Repositorio:** https://github.com/USUARIO/luzescena
- **Variantes asignadas:** R1 (avance secuencial de estado y bloqueo de reservas Finalizadas) e I2 (estilo distinto por estado en las filas de la tabla)

## Tecnologías

- Java 21
- JavaFX 21 (controls y fxml)
- Maven
- MySQL 8 con MySQL Connector/J 9.2.0 (JDBC)
- IntelliJ IDEA y MySQL Workbench en Windows

## Reglas de negocio principales

| Regla | Descripción |
| --- | --- |
| Códigos | Reservas `LUZ-0000` y organizadores `ENT-0000`, únicos e inmutables |
| FocoLED | Jornadas × potencia (1–500 W) × tarifa (Básico $50, Reforzado $150) |
| Proyector | Jornadas × (resolución + soporte): HD $2.000, Full HD $3.500, Mesa $0, Trípode $500 |
| Estados | Pendiente → En proceso → Finalizada. Toda reserva nueva inicia en Pendiente |
| R1 | Solo se avanza al estado siguiente; una reserva Finalizada no se edita ni se elimina |
| I2 | Filas amarillas (Pendiente), azules en negrita (En proceso) y verdes en cursiva (Finalizada) |

Ejemplos oficiales: LUZ-0001 = $3.000 y LUZ-0002 = $12.000.

## Arquitectura

```
Vistas FXML + CSS -> Controladores -> ReservaRepository -> IReservaDAO / IOrganizadorDAO
                                                        -> ReservaMySQLDAO / OrganizadorMySQLDAO
                                                        -> ConexionBD -> MySQL (luzescena)
```

- Los controladores solo usan `ReservaRepository`; nunca usan DAO, SQL ni la conexión.
- `ReservaRepository` recibe los DAO por su interfaz y aplica las reglas de negocio y R1.
- Todo el SQL está en el paquete `dao`, con `PreparedStatement` y `try-with-resources`.
- `ConexionBD` es la única clase con URL, usuario y contraseña.
- `App` es el punto de ensamblaje: crea los DAO MySQL, el Repository y lo entrega al controlador.

| Paquete o carpeta | Contenido |
| --- | --- |
| `app` | `App` (inicio), `PruebaModelo`, `PruebaConexion`, `PruebaRepositorio` |
| `model` | `Organizador`, `Resumible`, `EstadoReserva`, `ValidacionException`, `ReservaIluminacion`, `FocoLED`, `Proyector` |
| `dao` | `PersistenciaException`, `IOrganizadorDAO`, `IReservaDAO`, `OrganizadorMySQLDAO`, `ReservaMySQLDAO` |
| `conexion` | `ConexionBD` |
| `repository` | `ReservaRepository` |
| `controller` | `MainController`, `FormularioController` |
| `src/main/resources/view` | `main-view.fxml`, `formulario-view.fxml`, `estilos.css` |
| `sql` | `luzescena.sql`, `crear_usuario.sql`, `MER_LuzEscena.mwb`, `MER_LuzEscena.png` |
| `docs` | `PRUEBAS.md` |

## Cómo ejecutar en Windows

1. Iniciar el servicio `MySQL80` (Servicios de Windows).
2. En MySQL Workbench, con una conexión administrativa: `File` → `Open SQL Script…` → `sql/luzescena.sql` → Ejecutar. Luego lo mismo con `sql/crear_usuario.sql`.
3. Abrir la carpeta del proyecto en IntelliJ IDEA (`File` → `Open…`) y comprobar `File` → `Project Structure…` → SDK 21.
4. Si la contraseña de `alumno_java` es distinta, cambiarla en `src/main/java/conexion/ConexionBD.java`.
5. Ejecutar desde la ventana Maven: `Plugins` → `javafx` → `javafx:run`.

## Pruebas

- `app/PruebaModelo`: cálculos, polimorfismo y validaciones (sin base de datos).
- `app/PruebaConexion`: conexión JDBC con MySQL.
- `app/PruebaRepositorio`: CRUD completo y regla R1 contra MySQL.
- `docs/PRUEBAS.md`: batería de 45 pruebas manuales de la interfaz y 5 revisiones de arquitectura.

## Datos de prueba

Todos los datos son ficticios: 3 organizadores (ENT-0001 a ENT-0003) y 4 reservas (LUZ-0001 a LUZ-0004) que cubren ambos tipos y los tres estados.

## Nota de seguridad

La contraseña de `ConexionBD` se usa solo en este ejercicio local con datos ficticios. En un proyecto real se debe leer desde variables de entorno o configuración externa protegida.