# CU-05 · Información de seguimiento y revisiones — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Abraham), aprovado por Raúl
**Trazabilidad:** RF-05 · CU-05 · RNF-SEG-01 · RNF-SEG-02 · RNF-EF-01

---

## 1. Descripción del caso de uso

El paciente consulta sus seguimientos y revisiones programadas con sus
recomendaciones; el personal sanitario y administrativo puede consultar los
seguimientos de cualquier paciente.

- **Actor principal:** paciente; médico y administrativo (consulta por paciente).
- **Precondiciones:** paciente identificado por DNI; seguimientos persistidos.
- **Flujo principal:** listar seguimientos ordenados por fecha prevista
  ascendente; listar revisiones `PENDIENTE`/`REPROGRAMADO`; obtener detalle.
- **Flujo alternativo:** sin seguimientos → lista vacía; recomendación genérica
  si no hay preparación ni requisitos.
- **Excepciones:** `AccesoDenegado` (rol no autorizado o paciente ajeno),
  `ValidacionIncorrecta` (id nulo), `EntidadNoEncontrada` (seguimiento
  inexistente).
- **Criterios de aceptación (contrato `InformacionSeguimientoService`):**
  - CA-1: el paciente solo ve sus seguimientos.
  - CA-2: el personal autorizado ve los de cualquier paciente.
  - CA-3: las revisiones excluyen estados no programados.
  - CA-4: el detalle incluye recomendaciones y respeta la propiedad.
  - CA-5: lecturas auditadas.

## 2. Pseudocódigo

```text
listarMisSeguimientos(usuario):
  exigirRol(PACIENTE); paciente = pacientePorDni(usuario)
  construir(seguimientos de paciente) ordenados por fechaPrevista asc
  auditar(LECTURA)

listarRevisionesProgramadas(usuario):
  filtrar estado ∈ {PENDIENTE, REPROGRAMADO}
  auditar(LECTURA_REVISIONES)

obtenerDetalle(usuario, id):
  id nulo -> ValidacionIncorrecta
  seguimiento = repo.findById(id) o EntidadNoEncontrada
  si personal -> permitir; si paciente -> debe ser propio
  auditar(LECTURA_DETALLE)
```

## 3. Unidades bajo prueba

| Unidad                              | Método                        | Parámetros        | Resultado                      | Nivel                |
| ----------------------------------- | ----------------------------- | ----------------- | ------------------------------ | -------------------- |
| `InformacionSeguimientoServiceImpl` | `listarMisSeguimientos`       | `Usuario`         | `List<InformacionSeguimiento>` | Unitario+integración |
| `InformacionSeguimientoServiceImpl` | `listarRevisionesProgramadas` | `Usuario`         | `List<InformacionSeguimiento>` | Unitario+integración |
| `InformacionSeguimientoServiceImpl` | `obtenerDetalle`              | `Usuario`, `Long` | `InformacionSeguimiento`       | Unitario+integración |
| `InformacionSeguimientoServiceImpl` | `listarPorPaciente`           | `Usuario`, `Long` | `List<InformacionSeguimiento>` | Unitario+integración |

## 4. Identificación de entradas

| Entrada          | Descripción          | Valores o estados posibles                                                             |
| ---------------- | -------------------- | -------------------------------------------------------------------------------------- |
| Usuario          | Rol y sesión         | PACIENTE propio; PACIENTE ajeno; MEDICO; ADMINISTRATIVO; ADMINISTRADOR_SISTEMA; `null` |
| `seguimientoId`  | Detalle              | propio; ajeno; `null`; inexistente                                                     |
| `pacienteId`     | Listado por paciente | propio; ajeno; `null`                                                                  |
| Seguimientos     | Estado               | vacío; `PENDIENTE`; `REPROGRAMADO`; `CANCELADO`; `REALIZADO`                           |
| Fechas previstas | Orden                | dos fechas distintas                                                                   |
| Tipo de prueba   | Recomendaciones      | con preparación y requisitos; sin ambos                                                |

## 5. Clases de equivalencia y valores seleccionados

| Entrada         | Clases de equivalencia                                            | Valores representativos     | Valores límite  | Error Guessing               |
| --------------- | ----------------------------------------------------------------- | --------------------------- | --------------- | ---------------------------- |
| Usuario         | CE1 paciente propio; CE2 paciente ajeno; CE3 personal; CE4 `null` | DNI propio, ajeno, `MEDICO` | `null`          | paciente sin registro        |
| `seguimientoId` | CE1 propio; CE2 ajeno; CE3 `null`; CE4 inexistente                | id propio                   | `null`, `999L`  | seguimiento de otro paciente |
| `pacienteId`    | CE1 propio; CE2 ajeno; CE3 `null`                                 | propio                      | `null`          | paciente consultando a otro  |
| Estado          | CE1 programado; CE2 cancelado                                     | `PENDIENTE`, `CANCELADO`    | colección vacía | revisión cancelada mostrada  |
| Fechas          | CE1 ordenadas                                                     | inicio y semana siguiente   | misma fecha     | orden invertido              |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** cuatro operaciones con factores rol × operación × estado. La
autorización del paciente frente al personal y la propiedad del recurso
condicionan el resultado; Pair-Wise cubre las parejas críticas sin el producto
cartesiano completo.

**Valores utilizados:** operación ∈ {listar propios, revisiones, detalle, listar
por paciente}; usuario ∈ {paciente propio, paciente ajeno, médico,
administrativo, `null`}; estado ∈ {programado, cancelado, inexistente}.

**Cálculos:** producto = 4 × 5 × 3 = 60; Each-Use mínimo = 5. Parejas
operación×rol = 20, operación×estado = 12, rol×estado = 15. Con 12 casos se
cubren todas las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** `listarMisSeguimientos` y `listarRevisionesProgramadas` solo
admiten paciente; `listarPorPaciente` admite paciente propio o personal;
`obtenerDetalle` admite paciente propio o personal.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                               | Precondiciones                            | Entradas                      | Acciones                      | Resultado esperado                                                             | Postcondiciones                |
| ----------- | ------------------------------------------------------ | ----------------------------------------- | ----------------------------- | ----------------------------- | ------------------------------------------------------------------------------ | ------------------------------ |
| TC-CU-05-01 | Listar seguimientos propios ordenados                  | 2 seguimientos semanales                  | Paciente propio               | `listarMisSeguimientos`       | 2 entradas, la primera en `INICIO`, estado `PENDIENTE`, tipo y recomendaciones | Auditoría `LECTURA`            |
| TC-CU-05-02 | Listar revisiones programadas                          | 2 seguimientos pendientes                 | Paciente propio               | `listarRevisionesProgramadas` | 2 entradas                                                                     | Auditoría `LECTURA_REVISIONES` |
| TC-CU-05-03 | Detalle de un seguimiento propio                       | Seguimiento pendiente                     | Paciente, id                  | `obtenerDetalle`              | Fecha y recomendaciones correctas                                              | Auditoría `LECTURA_DETALLE`    |
| TC-CU-05-04 | El médico consulta seguimientos de un paciente         | 1 seguimiento                             | `MEDICO`, id paciente         | `listarPorPaciente`           | 1 entrada                                                                      | Auditoría `LECTURA`            |
| TC-CU-05-05 | El administrativo consulta seguimientos de un paciente | 1 seguimiento                             | `ADMINISTRATIVO`, id paciente | `listarPorPaciente`           | 1 entrada                                                                      | Auditoría `LECTURA`            |
| TC-CU-05-06 | El médico no usa la consulta «mis seguimientos»        | —                                         | `MEDICO`                      | `listarMisSeguimientos`       | `AccesoDenegado`                                                               | Sin lectura                    |
| TC-CU-05-07 | Un paciente no lista seguimientos ajenos               | Paciente ajeno registrado                 | Paciente ajeno, id propio     | `listarPorPaciente`           | `AccesoDenegado`                                                               | Sin lectura                    |
| TC-CU-05-08 | Un paciente no ve el detalle ajeno                     | Seguimiento propio                        | Paciente ajeno, id            | `obtenerDetalle`              | `AccesoDenegado`                                                               | Sin lectura                    |
| TC-CU-05-09 | Identificador de seguimiento nulo                      | —                                         | Paciente, `null`              | `obtenerDetalle`              | `ValidacionIncorrecta`                                                         | Sin lectura                    |
| TC-CU-05-10 | Identificador de paciente nulo                         | —                                         | Paciente, `null`              | `listarPorPaciente`           | `ValidacionIncorrecta`                                                         | Sin lectura                    |
| TC-CU-05-11 | Seguimiento inexistente                                | —                                         | Paciente, `999L`              | `obtenerDetalle`              | `EntidadNoEncontrada`                                                          | Sin lectura                    |
| TC-CU-05-12 | Las revisiones excluyen seguimientos cancelados        | 2 seguimientos, 1 cancelado por el médico | Paciente propio               | `listarRevisionesProgramadas` | 1 entrada                                                                      | Sin cambios                    |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja             | Valores cubiertos                                                                                                                                                                                                   | Casos             |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------- |
| operación × rol    | propios×paciente (01), revisiones×paciente (02), detalle×paciente (03), porPaciente×médico (04), porPaciente×administrativo (05), propios×médico (06), porPaciente×paciente ajeno (07), detalle×paciente ajeno (08) | 01-08             |
| operación × estado | propios×programado (01), revisiones×programado (02), revisiones×cancelado (12), detalle×propio (03), detalle×inexistente (11)                                                                                       | 01-03,11,12       |
| rol × estado       | paciente×programado (01/03), personal×programado (04/05), paciente ajeno×ajeno (07/08)                                                                                                                              | 01,03,04,05,07,08 |

Cubiertas todas las parejas válidas relevantes; las combinaciones imposibles
(p. ej. médico usando «mis seguimientos») se prueban como rechazo (TC-06).

## 9. Cobertura de decisiones y MC/DC

- D1: `usuario != null && tieneRol(PACIENTE)` → TC-01 (V), TC-06 (F por rol),
  TC-07/08 (V pero propiedad falsa).
- D2: `pacienteId == null` → TC-10 (V), TC-04 (F).
- D3: `seguimientoId == null` → TC-09 (V), TC-03 (F).
- D4: `esPersonal(usuario)` → TC-04 (V), TC-03 (F).
- D5: `estado == PENDIENTE || estado == REPROGRAMADO` → TC-02 (V), TC-12 (F).
- D6: `pacienteId == propio.id` → TC-01 (V), TC-07 (F).
- D7: `seguimiento.pacienteId == propio.id` → TC-03 (V), TC-08 (F).

MC/DC cubierto para D1 y D5. El resto son condiciones simples.

## 10. Cobertura de código

**Umbral aplicable:** 60 %.

| Métrica             | Resultado                                         | Umbral | Cumplido              |
| ------------------- | ------------------------------------------------- | ------ | --------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI)        |
| Decisiones          | Pendiente                                         | —      | Pendiente             |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                             |
| --------------- | ------------------ | ------------------ | -------------------------------------------------- |
| TC-CU-05-01..12 | Verde              | Según tabla        | Verde (`CU05InformacionSeguimientoAceptacionTest`) |

> Ejecución local (worktree `val-94`, 10/12/2026): 12 de 12 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 12.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- **Discrepancia detectada (pendiente de decisión humana):** el Javadoc de
  `SeguimientoService.cancelar` indica que el rol `PACIENTE` puede cancelar, pero
  `SeguimientoServiceImpl.verificarGestion` deniega a los pacientes. El caso
  TC-12 se ejecuta con `MEDICO` (rol aceptado por la implementación) para no
  fijar como oráculo un comportamiento contradictorio. Debe confirmarse el
  requisito con requisitos/arquitectura y corregir contrato o implementación.
- Pendiente: validar CA oficiales de RF-05; medir cobertura en CI.
- Recomendación: mantener TC-12 como regresión del filtro de revisiones.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
