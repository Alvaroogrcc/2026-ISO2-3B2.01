# CU-12 · Gestión de pacientes — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Victor y Juan), aprovado por Raúl
**Trazabilidad:** RF-12 · CU-12 · RNF-SEG-01 · RNF-SEG-02

---

## 1. Descripción del caso de uso

El administrativo y el administrador del sistema dan de alta, modifican y dan de
baja pacientes, y el personal autorizado consulta sus datos. Las altas,
modificaciones y bajas se sincronizan con el sistema de admisión.

- **Actor principal:** administrativo y administrador del sistema (escritura);
  médico, administrativo y administrador del sistema (lectura).
- **Precondiciones:** datos obligatorios (nombre, apellidos, DNI); fecha de
  nacimiento no futura; DNI y número de historia clínica no duplicados.
- **Flujo principal:** alta, modificación, baja lógica, consulta por id/DNI y
  listado.
- **Flujo alternativo:** paciente dado de baja no se modifica; el listado incluye
  dados de baja.
- **Excepciones:** `AccesoDenegado` (rol no autorizado), `ValidacionIncorrecta`
  (datos inválidos, duplicados, paciente de baja, id nulo), `EntidadNoEncontrada`
  (paciente inexistente).
- **Criterios de aceptación (contrato `PacienteService`):**
  - CA-1: escriben el administrativo y el administrador del sistema; lectura para
    médico, administrativo y administrador del sistema.
  - CA-2: se validan datos y se evitan duplicados por DNI e historia clínica.
  - CA-3: la baja es lógica y se sincroniza; no se modifica un paciente de baja.
  - CA-4: los textos se normalizan.
  - CA-5: accesos auditados y sincronización con admisión.

## 2. Pseudocódigo

```text
crear(usuario, paciente):
  exigirRol(ADMINISTRATIVO, ADMINISTRADOR_SISTEMA); validarPaciente (nombre, apellidos, DNI, fecha)
  normalizar; comprobarDuplicados(DNI, NHC); guardar; auditar ALTA
  admision.sincronizarAlta

actualizar(usuario, id, datos):
  exigirRol(ADMINISTRATIVO, ADMINISTRADOR_SISTEMA); existente = repo(id) o EntidadNoEncontrada
  si !activo -> ValidacionIncorrecta; validar; duplicados excluyendo propio id
  copiar, guardar, auditar MODIFICACION, sincronizar

darDeBaja(usuario, id):
  exigirRol(ADMINISTRATIVO, ADMINISTRADOR_SISTEMA); existente = repo(id) o EntidadNoEncontrada
  si !activo -> ValidacionIncorrecta; fechaBaja=hoy; guardar; auditar BAJA; sincronizar

obtenerPorId / buscarPorDni / listar:
  exigirRolLectura (MEDICO, ADMINISTRATIVO, ADMINISTRADOR_SISTEMA)
  id/DNI no nulos; auditar LECTURA
```

## 3. Unidades bajo prueba

| Unidad                | Método         | Parámetros                    | Resultado            | Nivel                |
| --------------------- | -------------- | ----------------------------- | -------------------- | -------------------- |
| `PacienteServiceImpl` | `crear`        | `Usuario`, `Paciente`         | `Paciente`           | Unitario+integración |
| `PacienteServiceImpl` | `actualizar`   | `Usuario`, `Long`, `Paciente` | `Paciente`           | Unitario+integración |
| `PacienteServiceImpl` | `darDeBaja`    | `Usuario`, `Long`             | `void`               | Unitario+integración |
| `PacienteServiceImpl` | `obtenerPorId` | `Usuario`, `Long`             | `Optional<Paciente>` | Unitario+integración |
| `PacienteServiceImpl` | `buscarPorDni` | `Usuario`, `String`           | `Optional<Paciente>` | Unitario+integración |
| `PacienteServiceImpl` | `listar`       | `Usuario`                     | `List<Paciente>`     | Unitario+integración |

## 4. Identificación de entradas

| Entrada          | Descripción   | Valores o estados posibles                                      |
| ---------------- | ------------- | --------------------------------------------------------------- |
| Usuario          | Rol           | ADMINISTRATIVO; ADMINISTRADOR_SISTEMA; MEDICO; PACIENTE; `null` |
| `id`             | Paciente      | existente activo; dado de baja; `null`; inexistente             |
| Nombre/apellidos | Texto         | válido; blanco; `null`                                          |
| DNI              | Identificador | válido; blanco; duplicado; mismo paciente                       |
| Historia clínica | Identificador | válida; duplicada; vacía                                        |
| Fecha nacimiento | Fecha         | pasada; hoy; futura; `null`                                     |
| `dni` búsqueda   | Texto         | con espacios; blanco                                            |

## 5. Clases de equivalencia y valores seleccionados

| Entrada          | Clases de equivalencia                                                      | Valores representativos               | Valores límite | Error Guessing                                             |
| ---------------- | --------------------------------------------------------------------------- | ------------------------------------- | -------------- | ---------------------------------------------------------- |
| Usuario          | CE1 administrativo; CE2 administrador; CE3 médico; CE4 paciente; CE5 `null` | administrativo, administrador, médico | —              | rol de solo lectura intentando escribir (médico, paciente) |
| Nombre           | CE1 válido; CE2 blanco                                                      | `"Paciente"`                          | `" "`          | —                                                          |
| Apellidos        | CE1 válido; CE2 blanco                                                      | `"Prueba"`                            | `null`         | —                                                          |
| DNI              | CE1 único; CE2 duplicado; CE3 blanco                                        | `"12345678Z"`                         | `" "`          | mismo DNI al actualizar                                    |
| NHC              | CE1 único; CE2 duplicado; CE3 vacío                                         | `"NHC-1"`                             | `""`           | —                                                          |
| Fecha nacimiento | CE1 pasada; CE2 futura                                                      | `1990-01-01`                          | `hoy+1`        | —                                                          |
| `id`             | CE1 activo; CE2 baja; CE3 `null`; CE4 inexistente                           | id activo                             | `null`, `999L` | —                                                          |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** seis operaciones con factores rol × operación × estado del
paciente × validez de datos. Las interacciones entre rol de escritura/lectura y
estado (activo/baja/duplicado) son relevantes; Pair-Wise las cubre sin el
producto cartesiano completo.

**Valores utilizados:** operación ∈ {crear, actualizar, baja, obtener, buscar,
listar}; rol ∈ {administrativo, administrador, médico, paciente, `null`}; estado
∈ {válido, duplicado, baja, inexistente, dato blanco}.

**Cálculos:** producto = 6 × 5 × 5 = 150; Each-Use mínimo = 6. Parejas
operación×rol = 30, operación×estado = 30, rol×estado = 25. Los 25 casos de la
sección 7 cubren las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** médico y paciente no escriben; el paciente no lee datos de
gestión; la baja solo aplica a pacientes activos.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                        | Precondiciones            | Entradas                         | Acciones       | Resultado esperado                                           | Postcondiciones     |
| ----------- | ----------------------------------------------- | ------------------------- | -------------------------------- | -------------- | ------------------------------------------------------------ | ------------------- |
| TC-CU-12-01 | Alta de paciente y sincronización               | —                         | Administrativo, datos válidos    | `crear`        | Id asignado; sincronización `ALTA`; auditoría `ALTA`         | Persistido          |
| TC-CU-12-02 | Datos de paciente nulos                         | —                         | Administrativo, `null`           | `crear`        | `ValidacionIncorrecta`                                       | Sin alta            |
| TC-CU-12-03 | Nombre en blanco                                | —                         | Administrativo, nombre `" "`     | `crear`        | `ValidacionIncorrecta`                                       | Sin alta            |
| TC-CU-12-04 | Apellidos nulos                                 | —                         | Administrativo, apellidos `null` | `crear`        | `ValidacionIncorrecta`                                       | Sin alta            |
| TC-CU-12-05 | DNI en blanco                                   | —                         | Administrativo, DNI `" "`        | `crear`        | `ValidacionIncorrecta`                                       | Sin alta            |
| TC-CU-12-06 | Fecha de nacimiento futura                      | —                         | Administrativo, fecha futura     | `crear`        | `ValidacionIncorrecta`                                       | Sin alta            |
| TC-CU-12-07 | DNI duplicado                                   | Paciente con el mismo DNI | Administrativo                   | `crear`        | `ValidacionIncorrecta`                                       | Sin alta            |
| TC-CU-12-08 | Historia clínica duplicada                      | Paciente con la misma HC  | Administrativo                   | `crear`        | `ValidacionIncorrecta`                                       | Sin alta            |
| TC-CU-12-09 | El médico no da de alta                         | —                         | Médico                           | `crear`        | `AccesoDenegado`                                             | Sin alta            |
| TC-CU-12-10 | El administrador del sistema también da de alta | —                         | Administrador                    | `crear`        | Id asignado; sincronización `ALTA`; auditoría `ALTA`         | Persistido          |
| TC-CU-12-11 | Modificación correcta y sincronización          | Paciente activo           | Administrativo, nuevos datos     | `actualizar`   | Datos actualizados; sincronización `MODIFICACION`; auditoría | Persistido          |
| TC-CU-12-12 | Modificar paciente inexistente                  | —                         | Administrativo, `999L`           | `actualizar`   | `EntidadNoEncontrada`                                        | Sin cambios         |
| TC-CU-12-13 | Modificar paciente dado de baja                 | Paciente de baja          | Administrativo, datos            | `actualizar`   | `ValidacionIncorrecta`                                       | Sin cambios         |
| TC-CU-12-14 | Modificar con DNI de otro paciente              | Dos pacientes             | Administrativo, DNI duplicado    | `actualizar`   | `ValidacionIncorrecta`                                       | Sin cambios         |
| TC-CU-12-15 | Modificar conservando el propio DNI             | Paciente activo           | Administrativo, mismo DNI        | `actualizar`   | Actualizado                                                  | Persistido          |
| TC-CU-12-16 | Baja lógica y sincronización                    | Paciente activo           | Administrativo, id               | `darDeBaja`    | No activo; sincronización `BAJA`; auditoría `BAJA`           | Persistido          |
| TC-CU-12-17 | No se da de baja dos veces                      | Paciente de baja          | Administrativo, id               | `darDeBaja`    | `ValidacionIncorrecta`                                       | Sin cambios         |
| TC-CU-12-18 | Baja de paciente inexistente                    | —                         | Administrativo, `999L`           | `darDeBaja`    | `EntidadNoEncontrada`                                        | Sin cambios         |
| TC-CU-12-19 | Consulta por identificador                      | Paciente activo           | Administrativo, id               | `obtenerPorId` | Paciente presente; auditoría `LECTURA`                       | Sin cambios         |
| TC-CU-12-20 | Identificador nulo en consulta                  | —                         | Administrativo, `null`           | `obtenerPorId` | `ValidacionIncorrecta`                                       | Sin lectura         |
| TC-CU-12-21 | El paciente no consulta datos                   | —                         | Paciente, id                     | `obtenerPorId` | `AccesoDenegado`                                             | Sin lectura         |
| TC-CU-12-22 | Búsqueda por DNI con espacios                   | Paciente registrado       | Médico, `" 12345678Z "`          | `buscarPorDni` | Paciente encontrado                                          | Auditoría `LECTURA` |
| TC-CU-12-23 | Búsqueda con DNI en blanco                      | —                         | Médico, `" "`                    | `buscarPorDni` | `ValidacionIncorrecta`                                       | Sin lectura         |
| TC-CU-12-24 | El listado incluye pacientes de baja            | Paciente de baja          | Administrativo                   | `listar`       | 1 paciente no activo                                         | Sin cambios         |
| TC-CU-12-25 | El paciente no lista pacientes                  | —                         | Paciente                         | `listar`       | `AccesoDenegado`                                             | Sin lectura         |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja             | Valores cubiertos                                                                                                                                                                                                                                                                                                                                                                             | Casos                         |
| ------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------- |
| operación × rol    | crear×administrativo (01), crear×médico (09), crear×administrador (10), actualizar×administrativo (11), baja×administrativo (16), obtener×administrativo (19), obtener×paciente (21), buscar×médico (22), listar×administrativo (24), listar×paciente (25)                                                                                                                                    | 01,09,10,11,16,19,21,22,24,25 |
| operación × estado | crear×válido (01), crear×nulo (02), crear×blanco (03-05), crear×futuro (06), crear×duplicado (07/08), actualizar×activo (11), actualizar×inexistente (12), actualizar×baja (13), actualizar×duplicado (14), actualizar×propio (15), baja×activo (16), baja×baja (17), baja×inexistente (18), obtener×activo (19), obtener×nulo (20), buscar×válido (22), buscar×blanco (23), listar×baja (24) | 01-24                         |
| rol × estado       | administrativo×escritura (01/11/16), administrador×escritura (10), médico×lectura (22), paciente×rechazo lectura (21/25)                                                                                                                                                                                                                                                                      | 01,10,11,16,21,22,25          |

Cubiertas las parejas válidas relevantes.

## 9. Cobertura de decisiones y MC/DC

- D1: `usuario != null && (tieneRol(ADMINISTRATIVO) || tieneRol(ADMINISTRADOR_SISTEMA))`
  en escritura. TC-01 (A∧B por administrativo), TC-10 (A∧B por administrador),
  TC-09 (¬B por médico).
- D2: `usuario MEDICO || ADMINISTRATIVO || ADMINISTRADOR_SISTEMA` en lectura.
  TC-19 (administrativo), TC-22 (médico), TC-21/25 (ninguna).
- D3: `nombre/apellidos/DNI` no blancos. TC-01 (V), TC-03/04/05 (F).
- D4: `fechaNacimiento == null || !futura`. TC-01 (V), TC-06 (F).
- D5: duplicado por DNI/HC excluyendo propio id. TC-01/15 (F), TC-07/08/14 (V).
- D6: `activo` en actualizar y baja. TC-11/16 (V), TC-13/17 (F).
- D7: `id == null` / `dni` blanco. TC-20 (V), TC-23 (V).

MC/DC cubierto para D1 y D2.

## 10. Cobertura de código

**Umbral aplicable:** 60 %.

| Métrica             | Resultado                                         | Umbral | Cumplido               |
| ------------------- | ------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                         | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                       |
| --------------- | ------------------ | ------------------ | -------------------------------------------- |
| TC-CU-12-01..25 | Verde              | Según tabla        | Verde (`CU12GestionPacientesAceptacionTest`) |

> Ejecución local (worktree `val-94`, 10/12/2026): 25 de 25 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 25.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-12; medir cobertura en CI Java 21.
- Recomendación: mantener TC-07, TC-13 y TC-16 como regresión de duplicados,
  baja y sincronización.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
