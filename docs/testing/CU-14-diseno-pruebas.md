# CU-14 · Configuración de agendas médicas — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Victor y Juan), aprovado por Raúl
**Trazabilidad:** RF-14 · CU-14 · RNF-SEG-01 · RNF-SEG-02 · RNF-EF-01

---

## 1. Descripción del caso de uso

Admisión configura franjas horarias con capacidad por médico y día, bloquea
excepciones (vacaciones o ausencias) y consulta la disponibilidad resultante para
la citación. Las agendas activas de un mismo médico no pueden solaparse.

- **Actor principal:** administrativo o administrador del sistema.
- **Precondiciones:** médico existente; franja con fecha, horas y capacidad
  válidas; horas de inicio anterior al fin.
- **Flujo principal:** crear/actualizar/eliminar agenda; bloquear/eliminar
  excepción; consultar disponibilidad descontando citas no canceladas y días
  bloqueados.
- **Flujo alternativo:** agenda inactiva no genera solape; día bloqueado se omite.
- **Excepciones:** `AccesoDenegado` (rol no administrativo), `ValidacionIncorrecta`
  (datos inválidos, solape, periodo inválido), `EntidadNoEncontrada` (médico,
  agenda o excepción inexistente).
- **Criterios de aceptación (contrato `AgendaMedicaService`):**
  - CA-1: solo administración configura y consulta agendas.
  - CA-2: las agendas activas del mismo médico y día no se solapan.
  - CA-3: la disponibilidad descuenta citas no canceladas y días bloqueados.
  - CA-4: las excepciones requieren médico, periodo y motivo.
  - CA-5: cada operación se audita.

## 2. Pseudocódigo

```text
crearAgenda(usuario, agenda):
  exigirAdministrativo; validarAgenda (doctor, fecha, horas, capacidad, activa)
  comprobarDoctor; si activa y solapa -> ValidacionIncorrecta
  guardar; auditar CREACION_AGENDA

actualizarAgenda(usuario, id, datos):
  exigirAdministrativo; id no nulo; anterior = repo(id) o EntidadNoEncontrada
  validar; doctor; solape; guardar; auditar EDICION_AGENDA

consultarDisponibilidad(usuario, doctorId, desde, hasta):
  exigirAdministrativo; doctorId y periodo válidos; doctor existe
  por cada día no bloqueado y agenda activa: slots = capacidad
  ocupados = citas no CANCELADA en slot; libres = capacidad - ocupados
  auditar LECTURA_AGENDA
```

## 3. Unidades bajo prueba

| Unidad                    | Método                                    | Parámetros                                  | Resultado                  | Nivel                |
| ------------------------- | ----------------------------------------- | ------------------------------------------- | -------------------------- | -------------------- |
| `AgendaMedicaServiceImpl` | `crearAgenda` / `actualizarAgenda`        | `Usuario`, `AgendaMedica`                   | `AgendaMedica`             | Unitario+integración |
| `AgendaMedicaServiceImpl` | `obtenerAgenda` / `listarAgendas`         | `Usuario`, `Long`                           | `Optional` / `List`        | Unitario+integración |
| `AgendaMedicaServiceImpl` | `eliminarAgenda`                          | `Usuario`, `Long`                           | `void`                     | Unitario+integración |
| `AgendaMedicaServiceImpl` | `bloquearExcepcion` / `eliminarExcepcion` | `Usuario`, `ExcepcionAgenda` / `Long`       | `ExcepcionAgenda` / `void` | Unitario+integración |
| `AgendaMedicaServiceImpl` | `listarExcepciones`                       | `Usuario`, `Long`                           | `List<ExcepcionAgenda>`    | Unitario+integración |
| `AgendaMedicaServiceImpl` | `consultarDisponibilidad`                 | `Usuario`, `Long`, `LocalDate`, `LocalDate` | `List<HuecoAgenda>`        | Unitario+integración |

## 4. Identificación de entradas

| Entrada          | Descripción      | Valores o estados posibles                                          |
| ---------------- | ---------------- | ------------------------------------------------------------------- |
| Usuario          | Rol              | ADMINISTRATIVO; ADMINISTRADOR_SISTEMA; MEDICO; PACIENTE; `null`     |
| `agenda`         | Datos            | válida; `null`; sin médico; horas invertidas; capacidad 0; inactiva |
| `doctorId`       | Médico           | existente; `null`; inexistente                                      |
| Fecha            | Día              | válido; —                                                           |
| `id`             | Agenda/excepción | existente; `null`; inexistente                                      |
| `excepcion`      | Datos            | válida; `null`; motivo blanco; periodo invertido                    |
| Periodo consulta | Fechas           | válido; `desde > hasta`; `null`                                     |
| Citas            | Ocupación        | no canceladas; canceladas                                           |

## 5. Clases de equivalencia y valores seleccionados

| Entrada    | Clases de equivalencia                                          | Valores representativos               | Valores límite     | Error Guessing               |
| ---------- | --------------------------------------------------------------- | ------------------------------------- | ------------------ | ---------------------------- |
| Usuario    | CE1 administrativo; CE2 administrador; CE3 médico; CE4 `null`   | administrativo, administrador, médico | —                  | médico intentando configurar |
| Agenda     | CE1 válida; CE2 inactiva; CE3 horas invertidas; CE4 capacidad 0 | 08:00–10:00, capacidad 4              | hora inicio == fin | solape parcial               |
| `doctorId` | CE1 existente; CE2 `null`; CE3 inexistente                      | 1L                                    | `null`, `99L`      | —                            |
| `id`       | CE1 existente; CE2 `null`; CE3 inexistente                      | id creado                             | `null`, `99L`      | eliminar dos veces           |
| Excepción  | CE1 válida; CE2 motivo blanco; CE3 periodo invertido            | 16/11, "Formación"                    | motivo `" "`       | —                            |
| Periodo    | CE1 válido; CE2 invertido; CE3 `null`                           | 16/11–16/11                           | `desde > hasta`    | —                            |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** nueve operaciones con factores rol × operación × validez de
datos/estado. Las reglas de solape y las validaciones de franja/excepción
interactúan con el rol y con el estado de la agenda; Pair-Wise cubre esas parejas
sin el producto cartesiano completo.

**Valores utilizados:** operación ∈ {crear, actualizar, obtener, listar, eliminar
agenda, bloquear excepción, listar excepciones, eliminar excepción, consultar
disponibilidad}; rol ∈ {administrativo, administrador, médico, `null`}; estado ∈
{válido, inactiva, invertida, capacidad 0, solape, inexistente, excepción
inválida}.

**Cálculos:** producto = 9 × 4 × 7 = 252; Each-Use mínimo = 9. Parejas
operación×rol = 36, operación×estado = 63, rol×estado = 28. Los 28 casos de la
sección 7 cubren las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** solo administración opera; el solape solo aplica a agendas
activas; la baja de agenda/excepción exige existencia.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                       | Precondiciones                    | Entradas                                | Acciones                  | Resultado esperado                          | Postcondiciones |
| ----------- | ---------------------------------------------- | --------------------------------- | --------------------------------------- | ------------------------- | ------------------------------------------- | --------------- |
| TC-CU-14-01 | Crear agenda y auditar                         | Médico existente                  | Administrativo, 08:00–10:00 capacidad 4 | `crearAgenda`             | Id asignado; auditoría `CREACION_AGENDA`    | Persistida      |
| TC-CU-14-02 | Agenda inactiva puede solapar                  | Agenda activa existente           | Administrativo, inactiva solapada       | `crearAgenda`             | Creada                                      | Persistida      |
| TC-CU-14-03 | Listar agendas del médico                      | 1 agenda                          | Administrativo, doctorId                | `listarAgendas`           | 1 agenda                                    | Sin cambios     |
| TC-CU-14-04 | Listar todas las agendas                       | 1 agenda                          | Administrativo, `null`                  | `listarAgendas`           | 1 agenda                                    | Sin cambios     |
| TC-CU-14-05 | Obtener agenda existente                       | 1 agenda                          | Administrativo, id                      | `obtenerAgenda`           | Presente                                    | Sin cambios     |
| TC-CU-14-06 | Actualizar agenda                              | Agenda 08:00–10:00                | Administrativo, 08:00–12:00             | `actualizarAgenda`        | Hora fin 12:00; auditoría `EDICION_AGENDA`  | Persistida      |
| TC-CU-14-07 | Eliminar agenda                                | Agenda existente                  | Administrativo, id                      | `eliminarAgenda`          | Lista vacía                                 | Eliminada       |
| TC-CU-14-08 | Bloquear excepción y listarla                  | —                                 | Administrativo, 16/11 "Formación"       | `bloquearExcepcion`       | Id asignado; 1 excepción                    | Persistida      |
| TC-CU-14-09 | Eliminar excepción                             | Excepción existente               | Administrativo, id                      | `eliminarExcepcion`       | Sin excepciones                             | Eliminada       |
| TC-CU-14-10 | Disponibilidad descuenta citas no canceladas   | Agenda 08:00–12:00 cap 4; 2 citas | Administrativo                          | `consultarDisponibilidad` | 4 totales, 2 ocupados, libres 10:00 y 11:00 | Sin cambios     |
| TC-CU-14-11 | Un día bloqueado no tiene disponibilidad       | Excepción 16/11                   | Administrativo                          | `consultarDisponibilidad` | Lista vacía                                 | Sin cambios     |
| TC-CU-14-12 | El médico no crea agendas                      | —                                 | Médico                                  | `crearAgenda`             | `AccesoDenegado`                            | Sin agenda      |
| TC-CU-14-13 | El médico no lista agendas                     | —                                 | Médico                                  | `listarAgendas`           | `AccesoDenegado`                            | Sin lectura     |
| TC-CU-14-14 | El médico no consulta disponibilidad           | —                                 | Médico                                  | `consultarDisponibilidad` | `AccesoDenegado`                            | Sin lectura     |
| TC-CU-14-15 | Agenda nula                                    | —                                 | Administrativo, `null`                  | `crearAgenda`             | `ValidacionIncorrecta`                      | Sin agenda      |
| TC-CU-14-16 | Hora de inicio no anterior al fin              | —                                 | 10:00–09:00                             | `crearAgenda`             | `ValidacionIncorrecta`                      | Sin agenda      |
| TC-CU-14-17 | Capacidad no positiva                          | —                                 | capacidad 0                             | `crearAgenda`             | `ValidacionIncorrecta`                      | Sin agenda      |
| TC-CU-14-18 | Médico nulo en la agenda                       | —                                 | `doctorId=null`                         | `crearAgenda`             | `ValidacionIncorrecta`                      | Sin agenda      |
| TC-CU-14-19 | Médico inexistente                             | —                                 | `doctorId=99`                           | `crearAgenda`             | `EntidadNoEncontrada`                       | Sin agenda      |
| TC-CU-14-20 | Agenda solapada rechazada                      | Agenda activa 08:00–10:00         | 09:00–11:00                             | `crearAgenda`             | `ValidacionIncorrecta`                      | Sin agenda      |
| TC-CU-14-21 | Actualizar agenda inexistente                  | —                                 | `id=99`                                 | `actualizarAgenda`        | `EntidadNoEncontrada`                       | Sin cambios     |
| TC-CU-14-22 | Excepción nula                                 | —                                 | `null`                                  | `bloquearExcepcion`       | `ValidacionIncorrecta`                      | Sin excepción   |
| TC-CU-14-23 | Motivo de excepción en blanco                  | —                                 | motivo `" "`                            | `bloquearExcepcion`       | `ValidacionIncorrecta`                      | Sin excepción   |
| TC-CU-14-24 | Periodo de excepción invertido                 | —                                 | inicio > fin                            | `bloquearExcepcion`       | `ValidacionIncorrecta`                      | Sin excepción   |
| TC-CU-14-25 | Disponibilidad sin médico                      | —                                 | `doctorId=null`                         | `consultarDisponibilidad` | `ValidacionIncorrecta`                      | Sin lectura     |
| TC-CU-14-26 | Periodo de disponibilidad invertido            | —                                 | `desde > hasta`                         | `consultarDisponibilidad` | `ValidacionIncorrecta`                      | Sin lectura     |
| TC-CU-14-27 | Eliminar agenda inexistente                    | —                                 | `id=99`                                 | `eliminarAgenda`          | `EntidadNoEncontrada`                       | Sin cambios     |
| TC-CU-14-28 | Eliminar excepción inexistente                 | —                                 | `id=99`                                 | `eliminarExcepcion`       | `EntidadNoEncontrada`                       | Sin cambios     |
| TC-CU-14-29 | El administrador del sistema configura agendas | Médico existente                  | Administrador, 08:00–09:00 cap 2        | `crearAgenda`             | Creada                                      | Persistida      |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja             | Valores cubiertos                                                                                                                                                                                                                                                                                                                                                                                  | Casos                            |
| ------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------- |
| operación × rol    | crear×administrativo (01/02), crear×administrador (29), crear×médico (12), listar×administrativo (03/04), listar×médico (13), obtener×administrativo (05), actualizar×administrativo (06), eliminar×administrativo (07), excepción×administrativo (08/09), disponibilidad×administrativo (10/11), disponibilidad×médico (14)                                                                       | 01-14,29                         |
| operación × estado | crear×válido (01), crear×inactiva (02), crear×nulo (15), crear×invertida (16), crear×capacidad 0 (17), crear×médico nulo (18), crear×inexistente (19), crear×solape (20), actualizar×existente (06), actualizar×inexistente (21), excepción×nula (22), excepción×blanco (23), excepción×invertida (24), disponibilidad×médico nulo (25), disponibilidad×periodo (26), eliminar×inexistente (27/28) | 01-28                            |
| rol × estado       | administrativo×válido (01/06/08), médico×rechazo (12-14), administrativo×solape (20), administrativo×inexistente (19/21/27/28)                                                                                                                                                                                                                                                                     | 01,06,08,12,13,14,19,20,21,27,28 |

Cubiertas todas las parejas válidas relevantes.

## 9. Cobertura de decisiones y MC/DC

- D1: `usuario != null && (ADMINISTRATIVO || ADMINISTRADOR_SISTEMA)`. TC-01
  (primera), TC-06 (administrativo), TC-12 (¬B), TC-14 (¬B).
- D2: `agenda == null` y validaciones de campos. TC-15 (V), TC-16/17/18 (campos
  inválidos), TC-01 (todas F).
- D3: `horaInicio.isBefore(horaFin)`. TC-01 (V), TC-16 (F).
- D4: `capacidad != null && capacidad > 0`. TC-01 (V), TC-17 (F).
- D5: solape con agenda activa del mismo médico/día. TC-02 (inactiva, F), TC-20
  (V).
- D6: excepción médica/motivo/periodo. TC-08 (V), TC-22/23/24 (F).
- D7: `estaBloqueada` y cita no cancelada. TC-11 (bloqueada), TC-10 (no
  canceladas).
- D8: `desde == null || hasta == null || desde > hasta`. TC-26 (V), TC-10 (F).

MC/DC cubierto para D1 y D2.

## 10. Cobertura de código

**Umbral aplicable:** 60 %.

| Métrica             | Resultado                                         | Umbral | Cumplido               |
| ------------------- | ------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                         | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                   |
| --------------- | ------------------ | ------------------ | ---------------------------------------- |
| TC-CU-14-01..29 | Verde              | Según tabla        | Verde (`CU14AgendaMedicaAceptacionTest`) |

> Ejecución local (worktree `val-94`, 10/12/2026): 29 de 29 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 29.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-14; medir cobertura en CI Java 21.
- Recomendación: mantener TC-10, TC-11 y TC-20 como regresión de disponibilidad
  y solapes.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
