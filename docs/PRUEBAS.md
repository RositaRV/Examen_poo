# LuzEscena · Batería de pruebas (Día 4)

- **Proyecto:** LuzEscena, gestión de reservas de iluminación para eventos
- **Variantes:** R1 (avance secuencial de estado y bloqueo de Finalizada) e I2 (estilo por estado en las filas)
- **Entorno:** Windows, Java 21, JavaFX 21, Maven, MySQL 8, IntelliJ IDEA
- **Ejecutó y registró:** Rafael
- **Fecha:** 04/12/2026

Instrucción: marcar `[x] OK` o `[x] Falla` en cada prueba. Si falla, escribir en "Observación" qué ocurrió y qué archivo se corrige.

## 1. Cálculos oficiales del enunciado (C2)

| ID | Prueba | Datos | Resultado esperado | Resultado | Observación |
| --- | --- | --- | --- | --- | --- |
| P01 | Valor de LUZ-0001 en la tabla | FocoLED, 2 jornadas, 10 W, Reforzado | $3.000 (2 × 10 × 150) | [x] OK [ ] Falla | |
| P02 | Valor de LUZ-0002 en la tabla | Proyector, 3 jornadas, Full HD, Trípode | $12.000 (3 × (3.500 + 500)) | [x] OK [ ] Falla | |
| P03 | Registrar LUZ-0010 igual a LUZ-0001 | FocoLED, 2, 10 W, Reforzado, ENT-0001 | Se guarda en Pendiente con $3.000 | [x] OK [ ] Falla | |
| P04 | Registrar LUZ-0011 igual a LUZ-0002 | Proyector, 3, Full HD, Trípode, ENT-0002 | Se guarda en Pendiente con $12.000 | [x] OK [ ] Falla | |
| P05 | Valores mínimos y máximos | FocoLED LUZ-0012, 100 jornadas, 500 W, Reforzado | Se guarda con $7.500.000 | [x] OK [ ] Falla | |

## 2. Códigos duplicados y formato (C5, C7)

| ID | Prueba | Datos | Resultado esperado | Resultado | Observación |
| --- | --- | --- | --- | --- | --- |
| P06 | Código duplicado | Nueva reserva con LUZ-0001 | Alerta: "El código LUZ-0001 ya existe." | [x] OK [ ] Falla | |
| P07 | Duplicado en minúsculas | luz-0002 | Misma alerta con LUZ-0002 (el código se normaliza) | [x] OK [ ] Falla | |
| P08 | Duplicado entre tipos | Proyector con LUZ-0001 (que es FocoLED) | Misma alerta: el código es único entre tipos | [x] OK [ ] Falla | |
| P09 | Formato inválido | LUZ-1 | Alerta: "El código debe ser LUZ-0000." | [x] OK [ ] Falla | |
| P10 | Organizador duplicado | Registrar nuevo organizador ENT-0001 | Alerta: "El organizador ENT-0001 ya existe." | [x] OK [ ] Falla | |
| P11 | Código bloqueado al editar | Editar LUZ-0001 | Campo código gris, no editable | [x] OK [ ] Falla | |

## 3. Campos vacíos y rangos (C7, RF6)

| ID | Prueba | Datos | Resultado esperado | Resultado | Observación |
| --- | --- | --- | --- | --- | --- |
| P12 | Código vacío | Resto válido | "Falta el código de la reserva." | [x] OK [ ] Falla | |
| P13 | Descripción solo espacios | "   " | "Falta la descripción." | [x] OK [ ] Falla | |
| P14 | Jornadas vacías | (vacío) | "La cantidad de jornadas es obligatoria." | [x] OK [ ] Falla | |
| P15 | Jornadas con letras | abc | "La cantidad de jornadas debe ser un número." | [x] OK [ ] Falla | |
| P16 | Jornadas fuera de rango | 0 y luego 101 | "Las jornadas deben ser entre 1 y 100." | [x] OK [ ] Falla | |
| P17 | Tipo sin elegir | Tipo vacío | "Seleccione el tipo de reserva." | [x] OK [ ] Falla | |
| P18 | Potencia fuera de rango | 600 W | "La potencia debe estar entre 1 y 500 watts." | [x] OK [ ] Falla | |
| P19 | Montaje sin elegir | FocoLED sin montaje | "Falta el montaje." | [x] OK [ ] Falla | |
| P20 | Resolución sin elegir | Proyector sin resolución | "Falta la resolución." | [x] OK [ ] Falla | |
| P21 | Organizador sin elegir | Sin organizador y sin casilla | "Seleccione un organizador." | [x] OK [ ] Falla | |
| P22 | Correo inválido | Nuevo organizador con correo-malo | "El correo no es válido." | [x] OK [ ] Falla | |
| P23 | Nombre de organizador vacío | Nuevo organizador sin nombre | "Falta el nombre del organizador." | [x] OK [ ] Falla | |
| P24 | Campos deshabilitados no se procesan | Escribir 50 W, cambiar a Proyector HD + Mesa y guardar LUZ-0013 | Se guarda como Proyector; en MySQL potencia_watts y montaje quedan NULL | [x] OK [ ] Falla | |

## 4. Regla R1 y estados (C6)

| ID | Prueba | Datos | Resultado esperado | Resultado | Observación |
| --- | --- | --- | --- | --- | --- |
| P25 | Reserva nueva inicia en Pendiente | LUZ-0010 | Estado Pendiente, fila amarilla | [x] OK [ ] Falla | |
| P26 | Avance Pendiente → En proceso | LUZ-0010 → Avanzar → Sí | Estado En proceso, fila azul en negrita | [x] OK [ ] Falla | |
| P27 | Avance En proceso → Finalizada | LUZ-0010 → Avanzar → Sí | Aviso de que ya no podrá editarse; estado Finalizada, fila verde en cursiva | [x] OK [ ] Falla | |
| P28 | Botones bloqueados | Seleccionar LUZ-0003 o LUZ-0010 | Editar, Avanzar estado y Eliminar desactivados | [x] OK [ ] Falla | |
| P29 | Cancelar avance | LUZ-0011 → Avanzar → No | El estado no cambia | [x] OK [ ] Falla | |
| P30 | Edición no cambia estado | Editar LUZ-0002 (En proceso), cambiar descripción, Guardar | Descripción nueva y estado sigue En proceso | [x] OK [ ] Falla | |

## 5. Eliminación, edición y cancelación (RF4, RF5)

| ID | Prueba | Datos | Resultado esperado | Resultado | Observación |
| --- | --- | --- | --- | --- | --- |
| P31 | Eliminar sin selección | Ninguna fila elegida | Alerta "Sin selección" | [x] OK [ ] Falla | |
| P32 | Eliminar y responder No | LUZ-0012 → Eliminar → No | La reserva sigue en la tabla | [x] OK [ ] Falla | |
| P33 | Eliminar y responder Sí | LUZ-0012 → Eliminar → Sí | Desaparece de la tabla y de MySQL | [x] OK [ ] Falla | |
| P34 | Cancelar edición | Editar LUZ-0004, cambiar jornadas a 9, Cancelar | LUZ-0004 sigue con 1 jornada y $2.000 | [x] OK [ ] Falla | |
| P35 | Editar y recalcular | Editar LUZ-0004 a 2 jornadas Full HD + Trípode | Valor $8.000 | [x] OK [ ] Falla | |

## 6. Búsqueda en tiempo real (RF3)

| ID | Prueba | Datos | Resultado esperado | Resultado | Observación |
| --- | --- | --- | --- | --- | --- |
| P36 | Buscar por nombre | aurora | Solo reservas de ENT-0001 | [x] OK [ ] Falla | |
| P37 | Buscar por código | luz-0002 | Solo LUZ-0002 | [x] OK [ ] Falla | |
| P38 | Sin coincidencias | xyz | Tabla vacía, sin error | [x] OK [ ] Falla | |
| P39 | Limpiar | Botón Limpiar | Vuelven todas las reservas | [x] OK [ ] Falla | |
| P40 | Texto malicioso | ' OR 1=1 -- | Tabla vacía, sin error (no hay concatenación de SQL) | [x] OK [ ] Falla | |

## 7. Persistencia y fallos de MySQL (RF8, EA3)

| ID | Prueba | Datos | Resultado esperado | Resultado | Observación |
| --- | --- | --- | --- | --- | --- |
| P41 | Reinicio | Cerrar y abrir la aplicación | Se ven los mismos datos que antes de cerrar | [x] OK [ ] Falla | |
| P42 | Coincidencia con Workbench | SELECT en reservas_iluminacion | Mismas filas y estados que la tabla JavaFX | [x] OK [ ] Falla | |
| P43 | MySQL detenido al abrir | Detener MySQL80 y abrir la app | Alerta "Error de conexión", ventana abierta, tabla vacía | [x] OK [ ] Falla | |
| P44 | Recuperación | Iniciar MySQL80 y pulsar Recargar desde MySQL | Se cargan los datos sin reiniciar la app | [x] OK [ ] Falla | |
| P45 | MySQL detenido al guardar | App abierta, detener MySQL80, intentar registrar LUZ-0014 | Alerta "Error de base de datos"; el formulario sigue abierto; la tabla no muestra éxito falso | [x] OK [ ] Falla | |

## 8. Revisión de arquitectura

| ID | Revisión | Resultado esperado | Resultado |
| --- | --- | --- | --- |
| A1 | Buscar PreparedStatement en todo el proyecto | Solo aparece en el paquete dao | [x] OK [ ] Falla |
| A2 | Buscar MySQLDAO en el paquete controller | 0 coincidencias | [x] OK [ ] Falla |
| A3 | Buscar SELECT, INSERT, UPDATE o DELETE fuera de dao y sql | 0 coincidencias en controller, model y repository | [x] OK [ ] Falla |
| A4 | ReservaRepository depende de IReservaDAO e IOrganizadorDAO | No importa ninguna clase MySQL | [x] OK [ ] Falla |
| A5 | Todas las vistas usan estilos.css | main-view.fxml, formulario-view.fxml y alertas | [x] OK [ ] Falla |

## Resumen

- Pruebas aprobadas: __45__ de 45
- Revisiones de arquitectura aprobadas: __5__ de 5
- Correcciones realizadas (archivo y commit): ______________________________

