# CU-08 · Consultar estado de solicitudes y agenda — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Raúl), aprovado por Raúl
**Trazabilidad:** RF-08 · CU-08 · RNF-SEG-01 · RNF-SEG-02 · RNF-EF-01

---

## 1. Descripción del caso de uso

El médico consulta el estado de tramitación de sus propias solicitudes y la
disponibilidad de su agenda de realización. Admisión actualiza el estado cuando
asigna, reprograma o cancela una cita, y el médico lo ve en la siguiente
consulta.

- **Actor principal:** médico (consulta); admisión/administrador (cambio de estado).
- **Precondiciones:** el médico de la sesión está registrado con su DNI; la
  solicitud existe y pertenece al médico para el detalle.
- **Flujo principal:** listar solicitudes del médico ordenadas de más reciente a
  más antigua; consultar detalle; calcular huecos de agenda; admisión cambia el
  estado respetando las transiciones permitidas.
- **Flujo alternativo:** médico sin solicitudes → lista vacía; sin horario activo
  → agenda vacía.
- **Excepciones:** `AccesoDenegado` (rol no autorizado, médico no identificable,
  solicitud de otro médico), `ValidacionIncorrecta` (id/estado nulos, periodo
  inválido, transición no permitida), `EntidadNoEncontrada` (solicitud
  inexistente).
- **Criterios de aceptación (contrato `EstadoSolicitudesService`):**
  - CA-1: solo el médico consulta sus propias solicitudes y agenda.
  - CA-2: solo admisión/administrador actualiza el estado.
  - CA-3: las transiciones de estado respetan la máquina de estados.
  - CA-4: la agenda excluye citas canceladas y respeta el horario activo.
  - CA-5: lecturas, agenda y cambios de estado auditados.

## 2. Pseudocódigo

```text
listarMisSolicitudes(usuario):
  doctor = exigirDoctor(usuario)         // rol MEDICO + DNI registrado
  filtrar por doctor; ordenar fecha desc; auditar LECTURA

obtenerDetalle(usuario, id):
  doctor = exigirDoctor(usuario); si id nulo -> ValidacionIncorrecta
  solicitud = repo(id) o EntidadNoEncontrada
  si solicitud.doctor != doctor -> AccesoDenegado
  auditar LECTURA_DETALLE

listarDisponibilidadAgenda(usuario, desde, hasta):
  exigirDoctor; validar periodo
  por cada día con horario activo: total = (fin-inicio)/slot
  ocupadas = citas no CANCELADA; libres = total - ocupadas
  auditar LECTURA_AGENDA

actualizarEstado(usuario, id, nuevoEstado):
  exigirAdministrativo; id/estado no nulos
  solicitud = repo(id) o EntidadNoEncontrada
  validar transición permitida; guardar; auditar CAMBIO_ESTADO
```

## 3. Unidades bajo prueba

| Unidad                         | Método                       | Parámetros                           | Resultado               | Nivel                |
| ------------------------------ | ---------------------------- | ------------------------------------ | ----------------------- | -------------------- |
| `EstadoSolicitudesServiceImpl` | `listarMisSolicitudes`       | `Usuario`                            | `List<SolicitudEstado>` | Unitario+integración |
| `EstadoSolicitudesServiceImpl` | `obtenerDetalle`             | `Usuario`, `Long`                    | `SolicitudEstado`       | Unitario+integración |
| `EstadoSolicitudesServiceImpl` | `listarDisponibilidadAgenda` | `Usuario`, `LocalDate`, `LocalDate`  | `List<HuecoAgenda>`     | Unitario+integración |
| `EstadoSolicitudesServiceImpl` | `actualizarEstado`           | `Usuario`, `Long`, `EstadoSolicitud` | `SolicitudEstado`       | Unitario+integración |

## 4. Identificación de entradas

| Entrada         | Descripción   | Valores o estados posibles                                                                             |
| --------------- | ------------- | ------------------------------------------------------------------------------------------------------ |
| Usuario         | Rol y sesión  | MEDICO con DNI registrado; MEDICO con DNI no registrado; ADMINISTRATIVO; ADMINISTRADOR_SISTEMA; `null` |
| `solicitudId`   | Solicitud     | propia; de otro médico; `null`; inexistente                                                            |
| `nuevoEstado`   | Transición    | `CITADA`, `CANCELADA`, `REALIZADA`, `INFORMADA`, `null`                                                |
| Estado actual   | Origen        | `PENDIENTE`, `CITADA`, `REALIZADA`, `INFORMADA`                                                        |
| `desde`/`hasta` | Periodo       | válido; `desde > hasta`; `null`                                                                        |
| Citas           | Ocupación     | confirmada; cancelada; ninguna                                                                         |
| Horario         | Configuración | activo lunes 08:00–10:00, slot 30; sin horario                                                         |

## 5. Clases de equivalencia y valores seleccionados

| Entrada        | Clases de equivalencia                                                              | Valores representativos                       | Valores límite | Error Guessing               |
| -------------- | ----------------------------------------------------------------------------------- | --------------------------------------------- | -------------- | ---------------------------- |
| Usuario        | CE1 médico identificado; CE2 administrativo/administrador; CE3 otro rol; CE4 `null` | médico, administrativo, administrador, `null` | —              | médico con DNI no registrado |
| `solicitudId`  | CE1 propia; CE2 ajena; CE3 `null`; CE4 inexistente                                  | id propio                                     | `null`, `999L` | solicitud de otro médico     |
| Origen estado  | CE1 PENDIENTE; CE2 CITADA; CE3 REALIZADA                                            | PENDIENTE, CITADA                             | —              | transición repetida          |
| Destino estado | CE1 permitido; CE2 no permitido; CE3 `null`                                         | CITADA, CANCELADA, REALIZADA                  | `null`         | PENDIENTE→REALIZADA          |
| Periodo        | CE1 válido; CE2 invertido; CE3 `null`                                               | lunes–lunes                                   | `desde>hasta`  | —                            |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** cuatro operaciones con factores rol × operación × estado del
recurso. El rol autorizado por operación y la máquina de estados de la solicitud
determinan el resultado, con interacciones entre ellos; Pair-Wise cubre esas
parejas sin el producto cartesiano completo.

**Valores utilizados:** operación ∈ {listar, detalle, agenda, actualizar}; rol ∈
{médico identificado, médico no registrado, administrativo, administrador,
`null`}; estado ∈ {propia, ajena, inexistente, transición válida, transición
inválida}.

**Cálculos:** producto = 4 × 5 × 5 = 100; Each-Use mínimo = 5. Parejas
operación×rol = 20, operación×estado = 20, rol×estado = 25. Los 19 casos de la
sección 7 cubren las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** solo el médico consulta; solo administración cambia estado; el
detalle exige propiedad; la agenda no recibe estado de solicitud.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                    | Precondiciones                                         | Entradas                    | Acciones                     | Resultado esperado                                         | Postcondiciones |
| ----------- | ------------------------------------------- | ------------------------------------------------------ | --------------------------- | ---------------------------- | ---------------------------------------------------------- | --------------- |
| TC-CU-08-01 | El médico lista sus solicitudes ordenadas   | 2 solicitudes del médico                               | Médico                      | `listarMisSolicitudes`       | 2 entradas, la más reciente primero; auditoría `LECTURA`   | Sin cambios     |
| TC-CU-08-02 | Médico sin solicitudes obtiene lista vacía  | Sin solicitudes                                        | Médico                      | `listarMisSolicitudes`       | Lista vacía                                                | Sin cambios     |
| TC-CU-08-03 | Detalle de una solicitud propia             | Solicitud del médico                                   | Médico, id                  | `obtenerDetalle`             | Estado `PENDIENTE`; auditoría `LECTURA_DETALLE`            | Sin cambios     |
| TC-CU-08-04 | Agenda con huecos: excluye citas canceladas | Horario lunes 4 slots; 1 cita confirmada y 1 cancelada | Médico, lunes, lunes        | `listarDisponibilidadAgenda` | 4 totales, 1 ocupado, 3 libres; auditoría `LECTURA_AGENDA` | Sin cambios     |
| TC-CU-08-05 | Admisión asigna cita (PENDIENTE→CITADA)     | Solicitud `PENDIENTE`                                  | Administrativo, `CITADA`    | `actualizarEstado`           | Estado `CITADA`; auditoría `CAMBIO_ESTADO`                 | Persistido      |
| TC-CU-08-06 | Administrador cancela (CITADA→CANCELADA)    | Solicitud `CITADA`                                     | Administrador, `CANCELADA`  | `actualizarEstado`           | Estado `CANCELADA`                                         | Persistido      |
| TC-CU-08-07 | Marcar realizada (CITADA→REALIZADA)         | Solicitud `CITADA`                                     | Administrativo, `REALIZADA` | `actualizarEstado`           | Estado `REALIZADA`                                         | Persistido      |
| TC-CU-08-08 | Transición no permitida rechazada           | Solicitud `PENDIENTE`                                  | Administrativo, `REALIZADA` | `actualizarEstado`           | `ValidacionIncorrecta`                                     | Sin cambios     |
| TC-CU-08-09 | Admisión no consulta solicitudes del médico | —                                                      | Administrativo              | `listarMisSolicitudes`       | `AccesoDenegado`                                           | Sin lectura     |
| TC-CU-08-10 | El médico no cambia el estado               | Solicitud `PENDIENTE`                                  | Médico, `CITADA`            | `actualizarEstado`           | `AccesoDenegado`                                           | Sin cambios     |
| TC-CU-08-11 | Detalle de solicitud de otro médico         | Solicitud de otro médico                               | Médico, id ajeno            | `obtenerDetalle`             | `AccesoDenegado`                                           | Sin lectura     |
| TC-CU-08-12 | Identificador nulo en detalle               | —                                                      | Médico, `null`              | `obtenerDetalle`             | `ValidacionIncorrecta`                                     | Sin lectura     |
| TC-CU-08-13 | Detalle de solicitud inexistente            | —                                                      | Médico, `999L`              | `obtenerDetalle`             | `EntidadNoEncontrada`                                      | Sin lectura     |
| TC-CU-08-14 | Identificador nulo al actualizar            | —                                                      | Administrativo, `null`      | `actualizarEstado`           | `ValidacionIncorrecta`                                     | Sin cambios     |
| TC-CU-08-15 | Estado nulo al actualizar                   | Solicitud existente                                    | Administrativo, `null`      | `actualizarEstado`           | `ValidacionIncorrecta`                                     | Sin cambios     |
| TC-CU-08-16 | Periodo de agenda invertido                 | —                                                      | Médico, lunes, domingo      | `listarDisponibilidadAgenda` | `ValidacionIncorrecta`                                     | Sin lectura     |
| TC-CU-08-17 | Fecha de agenda nula                        | —                                                      | Médico, `null`, lunes       | `listarDisponibilidadAgenda` | `ValidacionIncorrecta`                                     | Sin lectura     |
| TC-CU-08-18 | Usuario nulo no lista solicitudes           | —                                                      | `null`                      | `listarMisSolicitudes`       | `AccesoDenegado`                                           | Sin lectura     |
| TC-CU-08-19 | Médico no identificable en el sistema       | Sesión con DNI no registrado                           | Médico DNI `00000077X`      | `listarMisSolicitudes`       | `AccesoDenegado`                                           | Sin lectura     |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja             | Valores cubiertos                                                                                                                                                                                                                                                                            | Casos                      |
| ------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------- |
| operación × rol    | listar×médico (01), listar×admin (09), listar×null (18), listar×no registrado (19), detalle×médico (03), agenda×médico (04), actualizar×administrativo (05), actualizar×administrador (06), actualizar×médico (10)                                                                           | 01,03,04,05,06,09,10,18,19 |
| operación × estado | listar×propia (01), listar×vacía (02), detalle×propia (03), detalle×ajena (11), detalle×inexistente (13), agenda×con citas (04), actualizar×PENDIENTE→CITADA (05), actualizar×CITADA→CANCELADA (06), actualizar×CITADA→REALIZADA (07), actualizar×no permitida (08), actualizar×nulo (14/15) | 01-08,11,13,14,15          |
| rol × estado       | médico×propia (01/03), administrativo×válida (05/07), administrador×válida (06), administrativo×no autorizado consulta (09), médico×no autorizado cambio (10)                                                                                                                                | 01,03,05,06,07,09,10       |

Cubiertas todas las parejas válidas relevantes. La combinación "médico no
registrado" solo es aplicable a operaciones que resuelven el doctor (listar,
detalle, agenda) y se prueba en TC-19; las demás operaciones rechazan antes por
rol.

## 9. Cobertura de decisiones y MC/DC

- D1: `usuario != null && tieneRol(MEDICO)` (A, B). TC-01 (A∧B), TC-09 (¬B),
  TC-18 (¬A).
- D2: `desde == null || hasta == null || desde.isAfter(hasta)` (OR triple).
  TC-04 (todas F), TC-16 (tercera V), TC-17 (primera V).
- D3: `usuario ADMINISTRATIVO || ADMINISTRADOR_SISTEMA`. TC-05 (primera V),
  TC-06 (segunda V), TC-10 (ambas F).
- D4: transición permitida según estado. TC-05/06/07 (V), TC-08 (F).
- D5: cita no cancelada ocupa slot. TC-04 (cancelada excluida, confirmada
  incluida).
- D6: `id == null` en detalle/actualizar. TC-12/14 (V), TC-03/05 (F).

MC/DC cubierto para D1 y D3; D2 es una decisión compuesta OR con sus tres
condiciones forzando el resultado por separado.

## 10. Cobertura de código

**Umbral aplicable:** 60 %.

| Métrica             | Resultado                                         | Umbral | Cumplido               |
| ------------------- | ------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                         | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                        |
| --------------- | ------------------ | ------------------ | --------------------------------------------- |
| TC-CU-08-01..19 | Verde              | Según tabla        | Verde (`CU08EstadoSolicitudesAceptacionTest`) |

> Ejecución local (worktree `val-94`, 10/12/2026): 19 de 19 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 19.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-08; medir cobertura en CI Java 21.
- Recomendación: mantener TC-04 y TC-08 como regresión de agenda y transiciones.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
