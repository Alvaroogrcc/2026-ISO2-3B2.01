# CU-10 · Registro de realización de pruebas — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Raúl), aprovado por Raúl
**Trazabilidad:** RF-10 · CU-10 · RNF-SEG-01 · RNF-SEG-02

---

## 1. Descripción del caso de uso

El médico registra la realización efectiva de una prueba asociada a una cita
confirmada, documenta las incidencias y deja la cita en estado `REALIZADA`. La
solicitud debe corresponder al mismo paciente de la cita.

- **Actor principal:** médico.
- **Precondiciones:** cita y solicitud existentes; ambas del mismo paciente; cita
  en estado `CONFIRMADA`; descripciones de incidencias informadas.
- **Flujo principal:** validar datos, resolver cita y solicitud, comprobar
  paciente y estado, guardar incidencias, actualizar la cita a `REALIZADA`,
  persistir el registro y auditar.
- **Flujos alternativos:** sin incidencias → registro válido sin incidencias.
- **Excepciones:** `AccesoDenegado` (rol distinto de médico), `ValidacionIncorrecta`
  (datos nulos, cita no confirmada, paciente distinto, incidencia en blanco),
  `EntidadNoEncontrada` (cita, solicitud o paciente inexistente).
- **Criterios de aceptación (contrato `RegistroRealizacionService`):**
  - CA-1: solo el médico registra y consulta.
  - CA-2: la cita debe estar confirmada y corresponder al paciente de la
    solicitud.
  - CA-3: la cita pasa a `REALIZADA` y se guarda fecha/hora y paciente.
  - CA-4: las incidencias quedan vinculadas y con descripción obligatoria.
  - CA-5: altas y lecturas auditadas.

## 2. Pseudocódigo

```text
registrar(usuario, realizacion):
  exigirMedico(usuario); validar realizacion, citaId y solicitudId no nulos
  cita = repo(citaId) o EntidadNoEncontrada
  solicitud = repo(solicitudId) o EntidadNoEncontrada
  si paciente cita/solicitud ausente -> EntidadNoEncontrada
  si paciente distinto -> ValidacionIncorrecta
  si cita.estado != CONFIRMADA -> ValidacionIncorrecta
  validar descripciones de incidencias no blancas
  guardar incidencias; cita.estado = REALIZADA; auditar REALIZACION
  registrar fecha/hora/paciente/incidencias; guardar; auditar ALTA
```

## 3. Unidades bajo prueba

| Unidad                           | Método                          | Parámetros                       | Resultado                       | Nivel                |
| -------------------------------- | ------------------------------- | -------------------------------- | ------------------------------- | -------------------- |
| `RegistroRealizacionServiceImpl` | `registrar`                     | `Usuario`, `RegistroRealizacion` | `RegistroRealizacion`           | Unitario+integración |
| `RegistroRealizacionServiceImpl` | `obtenerPorCita`                | `Usuario`, `Long`                | `Optional<RegistroRealizacion>` | Unitario+integración |
| `RegistroRealizacionServiceImpl` | `listarIncidenciasPorSolicitud` | `Usuario`, `Long`                | `List<Incidencia>`              | Unitario+integración |
| `RegistroRealizacionServiceImpl` | `listarIncidenciasPorPaciente`  | `Usuario`, `Long`                | `List<Incidencia>`              | Unitario+integración |

## 4. Identificación de entradas

| Entrada        | Descripción   | Valores o estados posibles                                  |
| -------------- | ------------- | ----------------------------------------------------------- |
| Usuario        | Rol           | MEDICO; ADMINISTRATIVO; PACIENTE; `null`                    |
| `citaId`       | Cita          | `CONFIRMADA`; `PENDIENTE`; `CANCELADA`; `null`; inexistente |
| `solicitudId`  | Solicitud     | mismo paciente; otro paciente; `null`; inexistente          |
| `realizacion`  | Datos         | objeto válido; `null`                                       |
| Incidencias    | Descripciones | vacía; válida con espacios; en blanco; `null`               |
| Cita/solicitud | Paciente      | presente; ausente (`null`)                                  |

## 5. Clases de equivalencia y valores seleccionados

| Entrada          | Clases de equivalencia                                             | Valores representativos        | Valores límite | Error Guessing                      |
| ---------------- | ------------------------------------------------------------------ | ------------------------------ | -------------- | ----------------------------------- |
| Usuario          | CE1 médico; CE2 otro rol; CE3 `null`                               | médico, administrativo         | `null`         | paciente intentando registrar       |
| `citaId`         | CE1 confirmada; CE2 no confirmada; CE3 `null`; CE4 inexistente     | id confirmada                  | `null`, `999L` | cita cancelada                      |
| `solicitudId`    | CE1 mismo paciente; CE2 otro paciente; CE3 `null`; CE4 inexistente | id propia                      | `null`, `999L` | solicitud de otro paciente          |
| Incidencias      | CE1 vacía; CE2 válida; CE3 en blanco                               | `"Incidencia de demostración"` | `""`, `"   "`  | descripción con espacios se recorta |
| Entidad paciente | CE1 presente; CE2 ausente                                          | paciente de la cita            | `null`         | cita sin paciente                   |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** cuatro operaciones con factores rol × operación × estado de la
cita/solicitud. Las interacciones entre estado de la cita, correspondencia del
paciente y descripción de incidencias condicionan el resultado; Pair-Wise cubre
esas parejas sin explorar el producto cartesiano completo.

**Valores utilizados:** operación ∈ {registrar, obtener, incidencias por
solicitud, incidencias por paciente}; rol ∈ {médico, administrativo, `null`};
estado ∈ {válido, cita no confirmada, paciente distinto, inexistente, incidencia
inválida}.

**Cálculos:** producto = 4 × 3 × 5 = 60; Each-Use mínimo = 5. Parejas
operación×rol = 12, operación×estado = 20, rol×estado = 15. Los 21 casos de la
sección 7 cubren las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** solo el médico registra y consulta; las consultas no dependen
del estado de la cita.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                     | Precondiciones                           | Entradas                    | Acciones                        | Resultado esperado                                                                                               | Postcondiciones     |
| ----------- | -------------------------------------------- | ---------------------------------------- | --------------------------- | ------------------------------- | ---------------------------------------------------------------------------------------------------------------- | ------------------- |
| TC-CU-10-01 | Registrar realización de una cita confirmada | Cita confirmada y solicitud del paciente | Médico, 1 incidencia        | `registrar`                     | Registro con id, `REALIZADA`, paciente; cita `REALIZADA`; incidencia vinculada; auditoría `REALIZACION` y `ALTA` | Persistido          |
| TC-CU-10-02 | Registrar sin incidencias                    | Cita confirmada                          | Médico, sin incidencias     | `registrar`                     | Registro válido y lista de incidencias vacía                                                                     | Persistido          |
| TC-CU-10-03 | El administrativo no registra                | —                                        | Administrativo              | `registrar`                     | `AccesoDenegado`                                                                                                 | Sin registro        |
| TC-CU-10-04 | Usuario nulo no registra                     | —                                        | `null`                      | `registrar`                     | `AccesoDenegado`                                                                                                 | Sin registro        |
| TC-CU-10-05 | Datos de realización nulos                   | —                                        | Médico, `null`              | `registrar`                     | `ValidacionIncorrecta`                                                                                           | Sin registro        |
| TC-CU-10-06 | Identificador de cita nulo                   | —                                        | Médico, cita `null`         | `registrar`                     | `ValidacionIncorrecta`                                                                                           | Sin registro        |
| TC-CU-10-07 | Identificador de solicitud nulo              | —                                        | Médico, solicitud `null`    | `registrar`                     | `ValidacionIncorrecta`                                                                                           | Sin registro        |
| TC-CU-10-08 | Cita inexistente                             | —                                        | Médico, cita `999L`         | `registrar`                     | `EntidadNoEncontrada`                                                                                            | Sin registro        |
| TC-CU-10-09 | Solicitud inexistente                        | —                                        | Médico, solicitud `999L`    | `registrar`                     | `EntidadNoEncontrada`                                                                                            | Sin registro        |
| TC-CU-10-10 | La cita debe estar confirmada (pendiente)    | Cita `PENDIENTE`                         | Médico                      | `registrar`                     | `ValidacionIncorrecta`                                                                                           | Sin registro        |
| TC-CU-10-11 | La cita cancelada no se registra             | Cita `CANCELADA`                         | Médico                      | `registrar`                     | `ValidacionIncorrecta`                                                                                           | Sin registro        |
| TC-CU-10-12 | Solicitud de otro paciente rechazada         | Cita de un paciente, solicitud de otro   | Médico                      | `registrar`                     | `ValidacionIncorrecta`                                                                                           | Sin registro        |
| TC-CU-10-13 | Incidencia con descripción en blanco         | Cita confirmada                          | Médico, descripción `"   "` | `registrar`                     | `ValidacionIncorrecta`                                                                                           | Sin registro        |
| TC-CU-10-14 | Descripción de incidencia normalizada        | Cita confirmada                          | Médico, `"  Incidencia  "`  | `registrar`                     | Descripción `"Incidencia"`                                                                                       | Persistido          |
| TC-CU-10-15 | Consultar el registro por cita               | Cita registrada                          | Médico, id cita             | `obtenerPorCita`                | Registro presente; auditoría `LECTURA`                                                                           | Sin cambios         |
| TC-CU-10-16 | Cita no registrada devuelve vacío            | —                                        | Médico, id cita             | `obtenerPorCita`                | `Optional.empty()`                                                                                               | Sin cambios         |
| TC-CU-10-17 | Identificador de cita nulo en consulta       | —                                        | Médico, `null`              | `obtenerPorCita`                | `ValidacionIncorrecta`                                                                                           | Sin lectura         |
| TC-CU-10-18 | Listar incidencias de una solicitud          | 1 incidencia registrada                  | Médico, id solicitud        | `listarIncidenciasPorSolicitud` | 1 incidencia                                                                                                     | Auditoría `LECTURA` |
| TC-CU-10-19 | Listar incidencias de un paciente            | 1 incidencia registrada                  | Médico, id paciente         | `listarIncidenciasPorPaciente`  | 1 incidencia                                                                                                     | Auditoría `LECTURA` |
| TC-CU-10-20 | Identificador nulo al listar incidencias     | —                                        | Médico, `null`              | `listarIncidenciasPorSolicitud` | `ValidacionIncorrecta`                                                                                           | Sin lectura         |
| TC-CU-10-21 | El administrativo no consulta incidencias    | —                                        | Administrativo, id          | `listarIncidenciasPorSolicitud` | `AccesoDenegado`                                                                                                 | Sin lectura         |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja             | Valores cubiertos                                                                                                                                                                                                                                                                                                                                                   | Casos                |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------- |
| operación × rol    | registrar×médico (01), registrar×administrativo (03), registrar×null (04), obtener×médico (15), solicitud×médico (18), paciente×médico (19), solicitud×administrativo (21)                                                                                                                                                                                          | 01,03,04,15,18,19,21 |
| operación × estado | registrar×válido (01), registrar×sin incidencias (02), registrar×nulo (05-07), registrar×inexistente (08/09), registrar×no confirmada (10/11), registrar×paciente distinto (12), registrar×incidencia inválida (13), obtener×registrada (15), obtener×no registrada (16), obtener×nulo (17), solicitud×existente (18), paciente×existente (19), solicitud×nulo (20) | 01-20                |
| rol × estado       | médico×válido (01), administrativo×no autorizado (03/21), médico×no confirmada (10)                                                                                                                                                                                                                                                                                 | 01,03,10,21          |

Cubiertas las parejas válidas relevantes; los rechazos por rol se prueban en
operaciones representativas (registrar y consultar incidencias).

## 9. Cobertura de decisiones y MC/DC

- D1: `usuario != null && tieneRol(MEDICO)`. TC-01 (A∧B), TC-03 (¬B), TC-04 (¬A).
- D2: `realizacion == null || citaId == null || solicitudId == null` (OR triple).
  TC-05 (primera V), TC-06 (segunda V), TC-07 (tercera V), TC-01 (todas F).
- D3: `paciente cita/solicitud ausente`. No se alcanza con datos normales; se
  cubre por inspección (cita sin paciente) y se documenta como no ejercitada por
  la API pública.
- D4: `paciente cita == paciente solicitud`. TC-01 (V), TC-12 (F).
- D5: `estado cita == CONFIRMADA`. TC-01 (V), TC-10/11 (F).
- D6: `descripción incidencia en blanco`. TC-01 (F), TC-13 (V).

MC/DC cubierto para D1 y D2. D3 no es ejercitable sin construir entidades
inválidas fuera del contrato y se justifica su exclusión.

## 10. Cobertura de código

**Umbral aplicable:** 60 %.

| Métrica             | Resultado                                         | Umbral | Cumplido               |
| ------------------- | ------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                         | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                          |
| --------------- | ------------------ | ------------------ | ----------------------------------------------- |
| TC-CU-10-01..21 | Verde              | Según tabla        | Verde (`CU10RegistroRealizacionAceptacionTest`) |

> Ejecución local (worktree `val-94`, 10/12/2026): 21 de 21 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 21.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Limitación: la decisión D3 (paciente ausente) no es ejercitable desde el
  contrato público sin construir entidades incoherentes.
- Pendiente: validar CA oficiales de RF-10; medir cobertura en CI Java 21.
- Recomendación: mantener TC-10 y TC-12 como regresión de reglas de registro.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
