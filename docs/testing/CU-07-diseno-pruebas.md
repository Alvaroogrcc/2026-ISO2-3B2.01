# CU-07 · Pruebas de seguimiento periódico — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Raúl), aprovado por Raúl
**Trazabilidad:** RF-07 · CU-07 · RNF-SEG-01 · RNF-SEG-02 · RNF-EF-01

---

## 1. Descripción del caso de uso

El médico define una regla de seguimiento a partir de una solicitud y genera
automáticamente citas y seguimientos futuros. El paciente y el personal consultan
los seguimientos; el personal autorizado cancela o reprograma.

- **Actor principal:** médico (programar); paciente y personal (consultar);
  médico/administrativo/administrador (cancelar y reprogramar).
- **Precondiciones:** solicitud con paciente, médico y tipo de prueba válidos;
  periodo y número de seguimientos válidos.
- **Flujo principal:** crear regla `ACTIVA`, generar N citas `PENDIENTE` y N
  seguimientos `PENDIENTE`, auditar el evento `REGLA_SEGUIMIENTO`.
- **Flujos alternativos:** cancelar libera la cita; reprogramar cambia fecha y
  estado a `REPROGRAMADO`.
- **Excepciones:** `AccesoDenegado` (rol no autorizado), `ValidacionIncorrecta`
  (parámetros nulos o no positivos, seguimiento ya cancelado/reprogramado),
  `EntidadNoEncontrada` (solicitud, paciente, médico o tipo inexistente).
- **Criterios de aceptación (contrato `SeguimientoService`):**
  - CA-1: solo el médico programa.
  - CA-2: se generan N citas y N seguimientos coherentes.
  - CA-3: cancelación y reprogramación respetan estados.
  - CA-4: consultas por paciente autorizadas y auditadas.

## 2. Pseudocódigo

```text
programar(medico, solicitudId, periodicidad, n, inicio):
  exigirRol(MEDICO)
  validar solicitudId, periodicidad, inicio y n > 0
  solicitud = repo(id) o EntidadNoEncontrada; validar tipo, paciente y médico
  guardar regla ACTIVA
  para orden 1..n: crear cita PENDIENTE (inicio + (orden-1)*días)
                   crear seguimiento PENDIENTE
  auditar REGLA_SEGUIMIENTO
```

## 3. Unidades bajo prueba

| Unidad                   | Método                                          | Parámetros                                            | Resultado                                      | Nivel                |
| ------------------------ | ----------------------------------------------- | ----------------------------------------------------- | ---------------------------------------------- | -------------------- |
| `SeguimientoServiceImpl` | `programar`                                     | `Usuario`, `Long`, `Periodicidad`, `int`, `LocalDate` | `ReglaSeguimiento`                             | Unitario+integración |
| `SeguimientoServiceImpl` | `listarPorPaciente` / `listarReglasPorPaciente` | `Usuario`, `Long`                                     | `List<Seguimiento>` / `List<ReglaSeguimiento>` | Unitario+integración |
| `SeguimientoServiceImpl` | `cancelar`                                      | `Usuario`, `Long`                                     | `Seguimiento`                                  | Unitario+integración |
| `SeguimientoServiceImpl` | `reprogramar`                                   | `Usuario`, `Long`, `LocalDate`                        | `Seguimiento`                                  | Unitario+integración |

## 4. Identificación de entradas

| Entrada              | Descripción    | Valores o estados posibles                                              |
| -------------------- | -------------- | ----------------------------------------------------------------------- |
| Usuario              | Rol            | MEDICO; PACIENTE; ADMINISTRATIVO; ADMINISTRADOR_SISTEMA; `null`         |
| `solicitudId`        | Origen         | existente; `null`; inexistente                                          |
| `periodicidad`       | Frecuencia     | SEMANAL; `null`                                                         |
| `numeroSeguimientos` | Cantidad       | > 0; 0; negativo                                                        |
| `fechaInicio`        | Primera fecha  | válida; `null`; pasada/futura                                           |
| Solicitud            | Entidades      | tipo/paciente/médico presentes; alguno `null`                           |
| `seguimientoId`      | Gestión        | existente pendiente; ya cancelado; ya reprogramado; `null`; inexistente |
| `nuevaFecha`         | Reprogramación | válida; `null`                                                          |

## 5. Clases de equivalencia y valores seleccionados

| Entrada              | Clases de equivalencia                                           | Valores representativos | Valores límite | Error Guessing              |
| -------------------- | ---------------------------------------------------------------- | ----------------------- | -------------- | --------------------------- |
| Usuario              | CE1 médico; CE2 otros roles; CE3 `null`                          | médico, paciente        | `null`         | administrativo programando  |
| `solicitudId`        | CE1 existente; CE2 `null`; CE3 inexistente                       | id guardado             | `null`, `999L` | solicitud eliminada         |
| `numeroSeguimientos` | CE1 > 0; CE2 0; CE3 negativo                                     | 2                       | 0, -1          | 1 (mínimo válido)           |
| `fechaInicio`        | CE1 válida; CE2 `null`                                           | hoy+7                   | `null`         | fecha pasada (no prohibida) |
| Entidades solicitud  | CE1 completas; CE2 tipo nulo; CE3 paciente nulo; CE4 médico nulo | completas               | —              | solicitud huérfana          |
| Estado seguimiento   | CE1 PENDIENTE; CE2 CANCELADO; CE3 REPROGRAMADO                   | PENDIENTE               | CANCELADO      | cancelar dos veces          |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** cuatro operaciones con factores rol × operación × estado y
validaciones múltiples de parámetros. Las interacciones (rol no autorizado ×
gestión, estado × cancelación/reprogramación) son relevantes; Pair-Wise cubre las
parejas críticas sin el producto cartesiano completo.

**Valores utilizados:** operación ∈ {programar, listar, reglas, cancelar,
reprogramar}; rol ∈ {médico, paciente, administrativo, `null`}; validez ∈
{válida, parámetro nulo/cero, entidad inexistente, estado incompatible}.

**Cálculos:** producto = 5 × 4 × 4 = 80; Each-Use mínimo = 5. Parejas
operación×rol = 20, operación×validez = 20, rol×validez = 16. Los 18 casos de la
sección 7 cubren las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** solo médico programa; consultas admiten paciente/personal;
cancelar/reprogramar no admiten paciente (según implementación; ver discrepancia
en CU-05).

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                               | Precondiciones                | Entradas                  | Acciones                  | Resultado esperado                                                               | Postcondiciones |
| ----------- | -------------------------------------- | ----------------------------- | ------------------------- | ------------------------- | -------------------------------------------------------------------------------- | --------------- |
| TC-CU-07-01 | Programar y generar citas/seguimientos | Solicitud válida              | Médico, SEMANAL, 2, hoy+7 | `programar`               | Regla `ACTIVA`, 2 citas y 2 seguimientos `PENDIENTE`, evento `REGLA_SEGUIMIENTO` | Persistidos     |
| TC-CU-07-02 | Solo el médico programa                | —                             | Paciente, SEMANAL, 1, hoy | `programar`               | `AccesoDenegado`                                                                 | Sin regla       |
| TC-CU-07-03 | Número de seguimientos cero            | —                             | Médico, 0                 | `programar`               | `ValidacionIncorrecta`                                                           | Sin regla       |
| TC-CU-07-04 | Periodicidad nula                      | —                             | Médico, `null`            | `programar`               | `ValidacionIncorrecta`                                                           | Sin regla       |
| TC-CU-07-05 | Fecha de inicio nula                   | —                             | Médico, fecha `null`      | `programar`               | `ValidacionIncorrecta`                                                           | Sin regla       |
| TC-CU-07-06 | Solicitud nula                         | —                             | `solicitudId=null`        | `programar`               | `ValidacionIncorrecta`                                                           | Sin regla       |
| TC-CU-07-07 | Solicitud inexistente                  | —                             | `solicitudId=999L`        | `programar`               | `EntidadNoEncontrada`                                                            | Sin regla       |
| TC-CU-07-08 | Solicitud sin tipo de prueba           | Solicitud con tipo `null`     | Médico                    | `programar`               | `EntidadNoEncontrada`                                                            | Sin regla       |
| TC-CU-07-09 | Solicitud sin paciente                 | Solicitud con paciente `null` | Médico                    | `programar`               | `EntidadNoEncontrada`                                                            | Sin regla       |
| TC-CU-07-10 | Solicitud sin médico                   | Solicitud con doctor `null`   | Médico                    | `programar`               | `EntidadNoEncontrada`                                                            | Sin regla       |
| TC-CU-07-11 | Listar seguimientos con paciente nulo  | —                             | Médico, `null`            | `listarPorPaciente`       | `ValidacionIncorrecta`                                                           | Sin lectura     |
| TC-CU-07-12 | Listar reglas del paciente             | Regla creada                  | Paciente, id paciente     | `listarReglasPorPaciente` | 1 regla                                                                          | Auditoría       |
| TC-CU-07-13 | Cancelar un seguimiento                | Seguimiento pendiente         | Médico, id                | `cancelar`                | Estado `CANCELADO`; cita `CANCELADA`                                             | Persistido      |
| TC-CU-07-14 | No se cancela dos veces                | Seguimiento cancelado         | Médico, id                | `cancelar`                | `ValidacionIncorrecta`                                                           | Sin cambios     |
| TC-CU-07-15 | Reprogramar un seguimiento             | Seguimiento pendiente         | Médico, id, nueva fecha   | `reprogramar`             | Nueva fecha y estado `REPROGRAMADO`                                              | Persistido      |
| TC-CU-07-16 | No se reprograma dos veces             | Seguimiento reprogramado      | Médico, id, fecha         | `reprogramar`             | `ValidacionIncorrecta`                                                           | Sin cambios     |
| TC-CU-07-17 | Fecha de reprogramación nula           | Seguimiento pendiente         | Médico, id, `null`        | `reprogramar`             | `ValidacionIncorrecta`                                                           | Sin cambios     |
| TC-CU-07-18 | Usuario nulo no lista seguimientos     | —                             | `null`, id paciente       | `listarPorPaciente`       | `AccesoDenegado`                                                                 | Sin lectura     |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja              | Valores cubiertos                                                                                                                                                                                                               | Casos                |
| ------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------- |
| operación × rol     | programar×médico (01), programar×paciente (02), listar×médico (11), reglas×paciente (12), cancelar×médico (13), reprogramar×médico (15), listar×null (18)                                                                       | 01,02,11,12,13,15,18 |
| operación × validez | programar×válido (01), programar×cero (03), programar×nulo (04-06), programar×inexistente (07-10), cancelar×válido (13), cancelar×cancelado (14), reprogramar×válido (15), reprogramar×reprogramado (16), reprogramar×nulo (17) | 01,03-10,13-17       |
| rol × validez       | médico×válido (01), paciente×no autorizado (02), médico×estado incompatible (14/16)                                                                                                                                             | 01,02,14,16          |

Cubiertas las parejas válidas relevantes; las combinaciones imposibles (paciente
programando) se prueban como rechazo.

## 9. Cobertura de decisiones y MC/DC

- D1: `usuario != null && tieneRol(MEDICO)` → TC-01 (A∧B), TC-02 (¬B), TC-18
  (¬A en consulta).
- D2: `solicitudId == null || periodicidad == null || inicio == null || n <= 0`
  (compuesta OR): TC-03 (cuarta V), TC-04 (segunda V), TC-05 (tercera V), TC-06
  (primera V), TC-01 (todas F).
- D3: tipo/paciente/médico de la solicitud no nulos → TC-01 (V), TC-08/09/10 (F).
- D4: `estado == CANCELADO` → TC-13 (F), TC-14 (V).
- D5: `estado == REPROGRAMADO` → TC-15 (F), TC-16 (V).
- D6: `nuevaFecha == null` → TC-15 (F), TC-17 (V).

MC/DC cubierto para D2 (cada condición puede forzar el resultado por separado).

## 10. Cobertura de código

**Umbral aplicable:** 60 %.

| Métrica             | Resultado                                         | Umbral | Cumplido              |
| ------------------- | ------------------------------------------------- | ------ | --------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI)        |
| Decisiones          | Pendiente                                         | —      | Pendiente             |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                  |
| --------------- | ------------------ | ------------------ | --------------------------------------- |
| TC-CU-07-01..18 | Verde              | Según tabla        | Verde (`CU07SeguimientoAceptacionTest`) |

> Ejecución local (worktree `val-94`, 10/12/2026): 18 de 18 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 18.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Discrepancia: ver CU-05 sobre rol `PACIENTE` en cancelación (contrato vs
  implementación).
- Pendiente: validar CA oficiales de RF-07; medir cobertura en CI.
- Recomendación: mantener TC-14 y TC-16 como regresión de estados.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
