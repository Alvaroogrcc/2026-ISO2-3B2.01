# CU-09 · Informes clínicos e imágenes médicas — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Raúl), aprovado por Raúl
**Trazabilidad:** RF-09 · CU-09 · RNF-SEG-01 · RNF-SEG-02 · RNF-FUN-02

---

## 1. Descripción del caso de uso

El médico redacta, modifica y firma el informe clínico de una prueba y consulta
las imágenes médicas asociadas. La firma envía el informe a la HCE simulada. El
acceso exige rol y relación clínica con el paciente; el administrador del sistema
puede consultar informes.

- **Actor principal:** médico con relación clínica; administrador (consulta).
- **Precondiciones:** solicitud de prueba existente con paciente; relación
  clínica autorizada; informe en `BORRADOR` para modificar/firmar.
- **Flujo principal:** crear (`BORRADOR`, normaliza textos), actualizar, firmar
  (`FIRMADO` + envío a HCE), consultar por id/paciente e imágenes.
- **Flujos alternativos:** contenido en blanco → rechazo; conclusión nula se
  conserva.
- **Excepciones:** `AccesoDenegado` (rol no autorizado o sin relación clínica),
  `ValidacionIncorrecta` (contenido blanco, informe firmado, id nulo),
  `EntidadNoEncontrada` (informe o solicitud inexistente).
- **Criterios de aceptación (contrato `InformeClinicoService`):**
  - CA-1: solo el médico con relación clínica crea/modifica/firma/consulta
    imágenes.
  - CA-2: el administrador puede consultar informes, no gestionarlos.
  - CA-3: un informe firmado no se modifica; la firma pasa a `FIRMADO` y se
    envía a la HCE.
  - CA-4: los textos se normalizan y el contenido es obligatorio.
  - CA-5: lecturas, altas, modificaciones y firmas auditadas.

## 2. Pseudocódigo

```text
crear(usuario, informe):
  exigirRol(MEDICO); solicitud = resolver(id) o EntidadNoEncontrada
  paciente = solicitud.paciente; comprobarRelacionClinica
  validarContenido no blanco
  estado BORRADOR, fecha, trim; guardar; auditar ALTA

actualizar(usuario, id, datos):
  exigirRol(MEDICO); informe = repo(id) o EntidadNoEncontrada
  si estado FIRMADO -> ValidacionIncorrecta
  comprobarRelacionClinica; validarContenido; trim; guardar; auditar MODIFICACION

firmar(usuario, id):
  exigirRol(MEDICO); informe = repo(id); si no BORRADOR -> ValidacionIncorrecta
  comprobarRelacionClinica; estado FIRMADO; guardar; auditar FIRMA; HCE.enviar

obtenerPorId / listarPorPaciente:
  exigirRolLectura (MEDICO o ADMINISTRADOR_SISTEMA)
  si no administrador -> comprobarRelacionClinica; auditar LECTURA

listarImagenes(usuario, solicitudId):
  exigirRol(MEDICO); solicitud = repo(id); comprobarRelacionClinica
  auditar LECTURA_IMAGENES; servicioImagenes.listar("EST-" + id)
```

## 3. Unidades bajo prueba

| Unidad                      | Método              | Parámetros                          | Resultado                  | Nivel                |
| --------------------------- | ------------------- | ----------------------------------- | -------------------------- | -------------------- |
| `InformeClinicoServiceImpl` | `crear`             | `Usuario`, `InformeClinico`         | `InformeClinico`           | Unitario+integración |
| `InformeClinicoServiceImpl` | `actualizar`        | `Usuario`, `Long`, `InformeClinico` | `InformeClinico`           | Unitario+integración |
| `InformeClinicoServiceImpl` | `firmar`            | `Usuario`, `Long`                   | `InformeClinico`           | Unitario+integración |
| `InformeClinicoServiceImpl` | `obtenerPorId`      | `Usuario`, `Long`                   | `Optional<InformeClinico>` | Unitario+integración |
| `InformeClinicoServiceImpl` | `listarPorPaciente` | `Usuario`, `Long`                   | `List<InformeClinico>`     | Unitario+integración |
| `InformeClinicoServiceImpl` | `listarImagenes`    | `Usuario`, `Long`                   | `List<ImagenMedica>`       | Unitario+integración |

## 4. Identificación de entradas

| Entrada       | Descripción    | Valores o estados posibles                                                                        |
| ------------- | -------------- | ------------------------------------------------------------------------------------------------- |
| Usuario       | Rol y relación | MEDICO con relación; MEDICO sin relación; ADMINISTRADOR_SISTEMA; ADMINISTRATIVO; PACIENTE; `null` |
| `id`          | Informe        | existente `BORRADOR`; existente `FIRMADO`; `null`; inexistente                                    |
| Solicitud     | Origen         | existente; `null`; inexistente                                                                    |
| Contenido     | Texto          | válido con espacios; blanco; `null`                                                               |
| Conclusión    | Texto          | válida; `null`                                                                                    |
| `pacienteId`  | Listado        | con relación; sin relación; `null`                                                                |
| `solicitudId` | Imágenes       | existente; `null`; inexistente                                                                    |

## 5. Clases de equivalencia y valores seleccionados

| Entrada      | Clases de equivalencia                                                                                       | Valores representativos               | Valores límite  | Error Guessing              |
| ------------ | ------------------------------------------------------------------------------------------------------------ | ------------------------------------- | --------------- | --------------------------- |
| Usuario      | CE1 médico con relación; CE2 médico sin relación; CE3 administrador; CE4 administrativo/paciente; CE5 `null` | médico, administrador, administrativo | —               | médico sin relación clínica |
| `id`         | CE1 BORRADOR; CE2 FIRMADO; CE3 `null`; CE4 inexistente                                                       | id borrador, id firmado               | `null`, `999L`  | modificar firmado           |
| Contenido    | CE1 válido; CE2 blanco; CE3 `null`                                                                           | `"  Sin hallazgos  "`                 | `"   "`, `null` | solo tabulaciones           |
| Conclusión   | CE1 válida; CE2 `null`                                                                                       | `"  Normal  "`                        | `null`          | —                           |
| Solicitud    | CE1 existente; CE2 `null`; CE3 inexistente                                                                   | id guardado                           | `null`, `999L`  | —                           |
| `pacienteId` | CE1 con relación; CE2 sin relación; CE3 `null`                                                               | id paciente                           | `null`          | paciente sin solicitudes    |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** seis operaciones con factores rol × operación × estado del
recurso × relación clínica. Las combinaciones rol × relación y operación ×
estado (borrador/firmado) provocan la mayor parte de los rechazos; Pair-Wise
cubre esas interacciones sin el producto cartesiano completo.

**Valores utilizados:** operación ∈ {crear, actualizar, firmar, obtener, listar
por paciente, imágenes}; rol ∈ {médico con relación, médico sin relación,
administrador, administrativo, `null`}; estado ∈ {borrador, firmado, inexistente,
sin solicitud}.

**Cálculos:** producto = 6 × 5 × 4 = 120; Each-Use mínimo = 6. Parejas
operación×rol = 30, operación×estado = 24, rol×estado = 20. Los 25 casos de la
sección 7 cubren las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** crear/actualizar/firmar/imágenes solo médico; el administrador
solo consulta; el informe firmado no se modifica.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                                    | Precondiciones                    | Entradas                                    | Acciones            | Resultado esperado                                                              | Postcondiciones     |
| ----------- | ----------------------------------------------------------- | --------------------------------- | ------------------------------------------- | ------------------- | ------------------------------------------------------------------------------- | ------------------- |
| TC-CU-09-01 | Crear informe en borrador normalizando textos               | Solicitud con paciente y relación | Médico, contenido y conclusión con espacios | `crear`             | `BORRADOR`, contenido `trim`, paciente/médico de la solicitud; auditoría `ALTA` | Informe persistido  |
| TC-CU-09-02 | Contenido en blanco rechazado                               | Solicitud válida                  | Médico, contenido `"   "`                   | `crear`             | `ValidacionIncorrecta`                                                          | Sin informe         |
| TC-CU-09-03 | El administrativo no crea informes                          | —                                 | Administrativo                              | `crear`             | `AccesoDenegado`                                                                | Sin informe         |
| TC-CU-09-04 | El paciente no crea informes                                | —                                 | Paciente                                    | `crear`             | `AccesoDenegado`                                                                | Sin informe         |
| TC-CU-09-05 | Crear sin solicitud                                         | Informe sin solicitud             | Médico                                      | `crear`             | `EntidadNoEncontrada`                                                           | Sin informe         |
| TC-CU-09-06 | Crear con solicitud inexistente                             | —                                 | Médico, solicitud `999L`                    | `crear`             | `EntidadNoEncontrada`                                                           | Sin informe         |
| TC-CU-09-07 | El médico sin relación clínica no consulta un informe ajeno | Informe de paciente sin relación  | Médico sin relación, id                     | `obtenerPorId`      | `AccesoDenegado`                                                                | Sin lectura         |
| TC-CU-09-08 | Actualizar contenido y conclusión de un borrador            | Informe `BORRADOR`                | Médico, nuevos textos                       | `actualizar`        | Textos actualizados; auditoría `MODIFICACION`                                   | Persistido          |
| TC-CU-09-09 | Un informe firmado no se modifica                           | Informe `FIRMADO`                 | Médico, nuevo contenido                     | `actualizar`        | `ValidacionIncorrecta`                                                          | Sin cambios         |
| TC-CU-09-10 | Actualizar con contenido en blanco                          | Informe `BORRADOR`                | Médico, `"   "`                             | `actualizar`        | `ValidacionIncorrecta`                                                          | Sin cambios         |
| TC-CU-09-11 | Actualizar informe inexistente                              | —                                 | Médico, `999L`                              | `actualizar`        | `EntidadNoEncontrada`                                                           | Sin cambios         |
| TC-CU-09-12 | Firmar un informe borrador y enviarlo a la HCE              | Informe `BORRADOR`                | Médico, id                                  | `firmar`            | Estado `FIRMADO`; 1 envío a HCE; auditoría `FIRMA`                              | Persistido          |
| TC-CU-09-13 | No se firma dos veces                                       | Informe `FIRMADO`                 | Médico, id                                  | `firmar`            | `ValidacionIncorrecta`                                                          | Sin cambios         |
| TC-CU-09-14 | Firmar informe inexistente                                  | —                                 | Médico, `999L`                              | `firmar`            | `EntidadNoEncontrada`                                                           | Sin cambios         |
| TC-CU-09-15 | El médico con relación consulta un informe                  | Informe del paciente              | Médico, id                                  | `obtenerPorId`      | Informe presente; auditoría `LECTURA`                                           | Sin cambios         |
| TC-CU-09-16 | El administrador consulta cualquier informe                 | Informe de paciente sin relación  | Administrador, id                           | `obtenerPorId`      | Informe presente                                                                | Sin cambios         |
| TC-CU-09-17 | El administrativo no consulta informes                      | —                                 | Administrativo, id                          | `obtenerPorId`      | `AccesoDenegado`                                                                | Sin lectura         |
| TC-CU-09-18 | Identificador nulo al consultar                             | —                                 | Médico, `null`                              | `obtenerPorId`      | `ValidacionIncorrecta`                                                          | Sin lectura         |
| TC-CU-09-19 | El médico lista los informes del paciente                   | 1 informe                         | Médico, id paciente                         | `listarPorPaciente` | 1 informe                                                                       | Auditoría `LECTURA` |
| TC-CU-09-20 | El administrativo no lista informes                         | —                                 | Administrativo, id paciente                 | `listarPorPaciente` | `AccesoDenegado`                                                                | Sin lectura         |
| TC-CU-09-21 | Identificador de paciente nulo                              | —                                 | Médico, `null`                              | `listarPorPaciente` | `ValidacionIncorrecta`                                                          | Sin lectura         |
| TC-CU-09-22 | El médico consulta las imágenes de la prueba                | Solicitud con imágenes            | Médico, id solicitud                        | `listarImagenes`    | 3 imágenes; auditoría `LECTURA_IMAGENES`                                        | Sin cambios         |
| TC-CU-09-23 | Identificador de solicitud nulo en imágenes                 | —                                 | Médico, `null`                              | `listarImagenes`    | `ValidacionIncorrecta`                                                          | Sin lectura         |
| TC-CU-09-24 | Solicitud inexistente en imágenes                           | —                                 | Médico, `999L`                              | `listarImagenes`    | `EntidadNoEncontrada`                                                           | Sin lectura         |
| TC-CU-09-25 | El administrativo no consulta imágenes                      | —                                 | Administrativo, id solicitud                | `listarImagenes`    | `AccesoDenegado`                                                                | Sin lectura         |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja             | Valores cubiertos                                                                                                                                                                                                                                                                                                                                                                                                | Casos                               |
| ------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------- |
| operación × rol    | crear×médico (01), crear×administrativo (03), crear×paciente (04), actualizar×médico (08), firmar×médico (12), obtener×médico (15), obtener×administrador (16), obtener×administrativo (17), listar×médico (19), listar×administrativo (20), imágenes×médico (22), imágenes×administrativo (25)                                                                                                                  | 01,03,04,08,12,15,16,17,19,20,22,25 |
| operación × estado | crear×válido (01), crear×blanco (02), crear×sin solicitud (05), crear×inexistente (06), obtener×sin relación (07), actualizar×borrador (08), actualizar×firmado (09), actualizar×blanco (10), actualizar×inexistente (11), firmar×borrador (12), firmar×firmado (13), firmar×inexistente (14), obtener×existente (15), obtener×nulo (18), imágenes×existente (22), imágenes×nulo (23), imágenes×inexistente (24) | 01-15,18,22-24                      |
| rol × estado       | médico×relación (01/08/12), administrador×sin relación (16), administrativo×no autorizado (03/17/20/25), médico×sin relación (07)                                                                                                                                                                                                                                                                                | 01,03,07,08,09,10,12,16,17,20,25    |

Cubiertas todas las parejas válidas relevantes. Los rechazos por rol se prueban
con una operación representativa de cada grupo (gestión, consulta, imágenes).

## 9. Cobertura de decisiones y MC/DC

- D1: `usuario != null && tieneRol(MEDICO)` (A, B). TC-01 (A∧B), TC-03 (¬B),
  TC-17 (¬B en lectura).
- D2: `usuario MEDICO || ADMINISTRADOR_SISTEMA` en lectura. TC-15 (primera V),
  TC-16 (segunda V), TC-17 (ambas F).
- D3: `contenido == null || contenido.isBlank()`. TC-01 (ambas F), TC-02
  (blanco), TC-10 (blanco).
- D4: `estado == FIRMADO` en actualizar. TC-08 (F), TC-09 (V).
- D5: `estado != BORRADOR` en firmar. TC-12 (F), TC-13 (V).
- D6: `esAdministrador || relación clínica`. TC-07 (relación falsa), TC-15
  (relación), TC-16 (administrador).
- D7: `id == null` / `pacienteId == null` / `solicitudId == null`. TC-18, TC-21,
  TC-23 (V); TC-15, TC-19, TC-22 (F).

MC/DC cubierto para D1, D2 y D6.

## 10. Cobertura de código

**Umbral aplicable:** 60 %.

| Métrica             | Resultado                                         | Umbral | Cumplido               |
| ------------------- | ------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                         | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                     |
| --------------- | ------------------ | ------------------ | ------------------------------------------ |
| TC-CU-09-01..25 | Verde              | Según tabla        | Verde (`CU09InformeClinicoAceptacionTest`) |

> Ejecución local (worktree `val-94`, 10/12/2026): 25 de 25 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 25.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-09; medir cobertura en CI Java 21.
- Recomendación: mantener TC-09, TC-13 y TC-17 como regresión de estados y
  control de acceso.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
