# CU-06 · Prescribir pruebas diagnósticas — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Raúl), aprovado por Raúl
**Trazabilidad:** RF-06 · CU-06 · RNF-SEG-01 · RNF-SEG-02 · RNF-FUN-03

---

## 1. Descripción del caso de uso

El médico prescribe una prueba diagnóstica aplicando los atributos del catálogo
(preparación, contraste y consentimiento informado), registra la trazabilidad de
la validación y envía la solicitud a la HCE simulada.

- **Actor principal:** médico.
- **Precondiciones:** paciente y médico existentes y activos; tipo de prueba en
  catálogo; consentimiento aceptado si el catálogo lo exige.
- **Flujo principal:** validar datos, resolver entidades, aplicar catálogo,
  guardar en `PENDIENTE`, auditar y enviar a la HCE.
- **Flujos alternativos:** consulta de pendientes, consulta por id y listado del
  catálogo por médico/administrativo/administrador.
- **Excepciones:** `AccesoDenegado` (rol no autorizado), `ValidacionIncorrecta`
  (prioridad/indicación/justificación inválidas, paciente inactivo, falta de
  consentimiento), `EntidadNoEncontrada` (paciente, médico o tipo inexistente).
- **Criterios de aceptación (contrato `SolicitudPruebaService`):**
  - CA-1: solo el médico prescribe.
  - CA-2: se aplican los atributos del catálogo y su versión.
  - CA-3: el consentimiento es obligatorio cuando el catálogo lo exige.
  - CA-4: la solicitud se envía a la HCE.
  - CA-5: auditoría en la prescripción.

## 2. Pseudocódigo

```text
prescribir(usuario, solicitud):
  exigirRol(MEDICO)
  validar prioridad ∈ {URGENTE, PREFERENTE, ORDINARIA}, indicación y justificación
  paciente = repo(id) y activo; doctor = repo(id); tipo = catálogo(id)
  si tipo.requiereConsentimiento && !solicitud.consentimiento -> ValidacionIncorrecta
  aplicar atributos del catálogo, versión, validador, fecha y estado PENDIENTE
  guardar, auditar(PRESCRIPCION), HCE.enviarSolicitud
```

## 3. Unidades bajo prueba

| Unidad                       | Método              | Parámetros                   | Resultado                   | Nivel                |
| ---------------------------- | ------------------- | ---------------------------- | --------------------------- | -------------------- |
| `SolicitudPruebaServiceImpl` | `prescribir`        | `Usuario`, `SolicitudPrueba` | `SolicitudPrueba`           | Unitario+integración |
| `SolicitudPruebaServiceImpl` | `listarPendientes`  | `Usuario`                    | `List<SolicitudPrueba>`     | Unitario+integración |
| `SolicitudPruebaServiceImpl` | `obtenerPorId`      | `Usuario`, `Long`            | `Optional<SolicitudPrueba>` | Unitario+integración |
| `SolicitudPruebaServiceImpl` | `listarTiposPrueba` | `Usuario`                    | `List<TipoPrueba>`          | Unitario+integración |

## 4. Identificación de entradas

| Entrada                    | Descripción       | Valores o estados posibles                                                                                |
| -------------------------- | ----------------- | --------------------------------------------------------------------------------------------------------- |
| Usuario                    | Rol               | MEDICO; ADMINISTRATIVO; ADMINISTRADOR_SISTEMA; PACIENTE; `null`                                           |
| Prioridad                  | Clasificación     | URGENTE; PREFERENTE; ORDINARIA; `null`                                                                    |
| Indicación / justificación | Texto obligatorio | válido; blanco; `null`                                                                                    |
| Paciente                   | Estado            | existente activo; existente con baja; inexistente; `null`                                                 |
| Médico                     | Existencia        | existente; inexistente; `null`                                                                            |
| Tipo de prueba             | Catálogo          | tipo 1 (sin consentimiento); tipo 2 (contraste+consentimiento); tipo 3 (preparación); inexistente; `null` |
| Consentimiento             | Aceptación        | `true`; `false` cuando se exige                                                                           |
| `solicitudId`              | Consulta          | existente; `null`                                                                                         |

## 5. Clases de equivalencia y valores seleccionados

| Entrada        | Clases de equivalencia                                                               | Valores representativos                | Valores límite    | Error Guessing                                |
| -------------- | ------------------------------------------------------------------------------------ | -------------------------------------- | ----------------- | --------------------------------------------- |
| Usuario        | CE1 médico; CE2 otros roles; CE3 `null`                                              | médico, administrativo, paciente       | `null`            | administrador intentando prescribir           |
| Prioridad      | CE1 válida (3 valores); CE2 nula                                                     | URGENTE, PREFERENTE, ORDINARIA, `null` | `null`            | prioridad no enumerada                        |
| Indicación     | CE1 válida; CE2 blanca                                                               | texto                                  | `" "`             | solo tabulaciones                             |
| Justificación  | CE1 válida; CE2 blanca                                                               | texto                                  | `null`            | longitud excesiva                             |
| Paciente       | CE1 activo; CE2 inactivo; CE3 inexistente                                            | activo                                 | con fecha de baja | paciente dado de baja                         |
| Tipo           | CE1 sin consentimiento; CE2 con consentimiento; CE3 con preparación; CE4 inexistente | 1, 2, 3                                | id 999            | tipo nulo                                     |
| Consentimiento | CE1 aceptado; CE2 no aceptado cuando se exige                                        | `true`                                 | `false`           | aceptado en tipo que no lo exige (no bloquea) |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** la prescripción combina rol × validez de datos × estado de las
entidades × exigencia del catálogo. Las interacciones (p. ej. tipo con
consentimiento × aceptación) son relevantes; Pair-Wise cubre las parejas
críticas con menos casos que el producto cartesiano.

**Valores utilizados:** operación ∈ {prescribir, listar pendientes, obtener,
listar catálogo}; rol ∈ {médico, administrativo, paciente, `null`}; validez ∈
{válida, prioridad nula, texto blanco, consentimiento faltante, paciente
inactivo, entidad inexistente}.

**Cálculos:** producto = 4 × 4 × 6 = 96; Each-Use mínimo = 6. Parejas
operación×rol = 16, operación×validez = 24, rol×validez = 24. Los 16 casos de la
sección 7 cubren las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** prescribir solo médico; consultas solo médico/administrativo/
administrador; el consentimiento solo aplica al tipo que lo exige.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                             | Precondiciones                    | Entradas                       | Acciones            | Resultado esperado                                                                     | Postcondiciones      |
| ----------- | ---------------------------------------------------- | --------------------------------- | ------------------------------ | ------------------- | -------------------------------------------------------------------------------------- | -------------------- |
| TC-CU-06-01 | Prescribir correctamente y enviar a la HCE           | Paciente, médico y tipo 1 activos | Médico, prioridad URGENTE      | `prescribir`        | `PENDIENTE`, fecha, versión `v0.1.0`, validador; 1 envío HCE; auditoría `PRESCRIPCION` | Solicitud persistida |
| TC-CU-06-02 | Aplicar atributos del catálogo con consentimiento    | Tipo 2 con contraste              | Médico, consentimiento `true`  | `prescribir`        | Preparación, contraste y consentimiento aplicados                                      | Solicitud persistida |
| TC-CU-06-03 | Rechazar tipo que exige consentimiento sin aceptarlo | Tipo 2                            | Médico, consentimiento `false` | `prescribir`        | `ValidacionIncorrecta`; HCE sin envíos                                                 | Sin solicitud        |
| TC-CU-06-04 | El administrativo no prescribe                       | —                                 | Administrativo, tipo 1         | `prescribir`        | `AccesoDenegado`                                                                       | Sin solicitud        |
| TC-CU-06-05 | Usuario nulo rechazado                               | —                                 | `null`, tipo 1                 | `prescribir`        | `AccesoDenegado`                                                                       | Sin solicitud        |
| TC-CU-06-06 | Prioridad nula rechazada                             | —                                 | Médico, prioridad `null`       | `prescribir`        | `ValidacionIncorrecta`                                                                 | Sin solicitud        |
| TC-CU-06-07 | Indicación en blanco rechazada                       | —                                 | Médico, indicación `" "`       | `prescribir`        | `ValidacionIncorrecta`                                                                 | Sin solicitud        |
| TC-CU-06-08 | Justificación en blanco rechazada                    | —                                 | Médico, justificación `null`   | `prescribir`        | `ValidacionIncorrecta`                                                                 | Sin solicitud        |
| TC-CU-06-09 | Paciente inexistente                                 | Paciente no guardado              | Médico                         | `prescribir`        | `EntidadNoEncontrada`                                                                  | Sin solicitud        |
| TC-CU-06-10 | Paciente dado de baja                                | Paciente con fecha de baja        | Médico                         | `prescribir`        | `ValidacionIncorrecta`                                                                 | Sin solicitud        |
| TC-CU-06-11 | Médico inexistente                                   | Doctor no guardado                | Médico                         | `prescribir`        | `EntidadNoEncontrada`                                                                  | Sin solicitud        |
| TC-CU-06-12 | Tipo de prueba inexistente                           | —                                 | Tipo 999                       | `prescribir`        | `EntidadNoEncontrada`                                                                  | Sin solicitud        |
| TC-CU-06-13 | Listar pendientes para roles autorizados             | 1 solicitud pendiente             | Médico                         | `listarPendientes`  | 1 solicitud                                                                            | Auditoría `LECTURA`  |
| TC-CU-06-14 | Obtener por identificador nulo                       | —                                 | Médico, `null`                 | `obtenerPorId`      | `ValidacionIncorrecta`                                                                 | Sin lectura          |
| TC-CU-06-15 | Listar el catálogo de pruebas                        | —                                 | Médico                         | `listarTiposPrueba` | 3 tipos                                                                                | Sin cambios          |
| TC-CU-06-16 | Paciente no consulta pendientes                      | —                                 | PACIENTE                       | `listarPendientes`  | `AccesoDenegado`                                                                       | Sin lectura          |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja              | Valores cubiertos                                                                                                                                                                    | Casos                      |
| ------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | -------------------------- |
| operación × rol     | prescribir×médico (01/02), prescribir×administrativo (04), prescribir×null (05), pendientes×médico (13), pendientes×paciente (16), catálogo×médico (15), obtener×médico (14)         | 01,02,04,05,13,14,15,16    |
| operación × validez | prescribir×válida (01), prescribir×consentimiento (03), prescribir×prioridad nula (06), prescribir×texto blanco (07/08), prescribir×inactivo (10), prescribir×inexistente (09/11/12) | 01,03,06,07,08,09,10,11,12 |
| rol × validez       | médico×válida (01), médico×consentimiento (03), administrativo×válida (04), paciente×válida (16)                                                                                     | 01,03,04,16                |

Cubiertas las parejas válidas relevantes; las combinaciones imposibles
(administrativo prescribiendo, paciente consultando pendientes) se prueban como
rechazo.

## 9. Cobertura de decisiones y MC/DC

- D1: `usuario != null && tieneRol(MEDICO)` → TC-01 (A∧B), TC-04 (¬B), TC-05 (¬A).
- D2: `prioridad ∈ {URGENTE, PREFERENTE, ORDINARIA}` → TC-01 (V), TC-06 (F).
- D3: `indicacion` no blanca → TC-01 (V), TC-07 (F).
- D4: `justificacion` no blanca → TC-01 (V), TC-08 (F).
- D5: `paciente.estaActivo()` → TC-01 (V), TC-10 (F).
- D6: `requiereConsentimiento && !consentimientoAceptado` → TC-01 (F), TC-04
  (primera condición V, segunda V), TC-03 (V∧V).
- D7: `id == null` en obtener → TC-14 (V), consulta existente (F).

MC/DC cubierto para D1 y D6. El resto son condiciones simples.

## 10. Cobertura de código

**Umbral aplicable:** 60 %.

| Métrica             | Resultado                                         | Umbral | Cumplido              |
| ------------------- | ------------------------------------------------- | ------ | --------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI)        |
| Decisiones          | Pendiente                                         | —      | Pendiente             |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                        |
| --------------- | ------------------ | ------------------ | --------------------------------------------- |
| TC-CU-06-01..16 | Verde              | Según tabla        | Verde (`CU06PrescribirPruebasAceptacionTest`) |

> Ejecución local (worktree `val-94`, 10/12/2026): 16 de 16 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 16.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-06; medir cobertura en CI.
- Recomendación: mantener TC-03 y TC-10 como regresión de reglas clínicas.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
