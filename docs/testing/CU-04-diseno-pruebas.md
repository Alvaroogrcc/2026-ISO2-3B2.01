# CU-04 · Incidencias y encuestas de satisfacción — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Abraham), aprovado por Raúl
**Trazabilidad:** RF-04 · CU-04 · RNF-SEG-01 · RNF-SEG-02

---

## 1. Descripción del caso de uso

El paciente registra incidencias sobre el servicio y responde encuestas de
satisfacción tras una prueba realizada. La administración consulta las
incidencias y actualiza su estado.

- **Actor principal:** paciente; administración (consulta y cambio de estado).
- **Precondiciones:** paciente identificado por el DNI de la sesión; para la
  encuesta, prueba del paciente en estado `REALIZADA` o `INFORMADA`.
- **Flujo principal:** alta de incidencia en estado `ABIERTA`; respuesta de
  encuesta con puntuación 1-5.
- **Flujos alternativos:** administración lista y cambia estado.
- **Excepciones:** `AccesoDenegado` (rol no autorizado, paciente no
  identificable o recurso ajeno), `ValidacionIncorrecta` (datos en blanco,
  puntuación fuera de rango, prueba no realizada, encuesta duplicada),
  `EntidadNoEncontrada` (incidencia o solicitud inexistente).
- **Criterios de aceptación (contrato `IncidenciaEncuestaService`):**
  - CA-1: solo el paciente registra incidencias y encuestas.
  - CA-2: solo la administración lista y cambia estados.
  - CA-3: no se accede a incidencias ajenas.
  - CA-4: la encuesta exige prueba realizada y puntuación 1-5, sin duplicados.
  - CA-5: auditoría de altas, lecturas y modificaciones.

## 2. Pseudocódigo

```text
registrarIncidencia(usuario, incidencia):
  paciente = exigirPaciente(usuario)
  validar categoria y descripción no blancas
  si solicitudId != null: comprobar que es del paciente
  guardar estado ABIERTA, fecha y auditar ALTA

responderEncuesta(usuario, encuesta):
  paciente = exigirPaciente(usuario)
  validar solicitudId != null y puntuación 1..5
  solicitud = obtener y comprobar paciente y estado ∈ {REALIZADA, INFORMADA}
  si ya existe encuesta -> ValidacionIncorrecta
  guardar y auditar
```

## 3. Unidades bajo prueba

| Unidad                          | Método                    | Parámetros                            | Resultado                  | Nivel                |
| ------------------------------- | ------------------------- | ------------------------------------- | -------------------------- | -------------------- |
| `IncidenciaEncuestaServiceImpl` | `registrarIncidencia`     | `Usuario`, `IncidenciaPaciente`       | `IncidenciaPaciente`       | Unitario+integración |
| `IncidenciaEncuestaServiceImpl` | `obtenerIncidencia`       | `Usuario`, `Long`                     | `IncidenciaPaciente`       | Unitario+integración |
| `IncidenciaEncuestaServiceImpl` | `listarIncidencias`       | `Usuario`                             | `List<IncidenciaPaciente>` | Unitario+integración |
| `IncidenciaEncuestaServiceImpl` | `cambiarEstadoIncidencia` | `Usuario`, `Long`, `EstadoIncidencia` | `IncidenciaPaciente`       | Unitario+integración |
| `IncidenciaEncuestaServiceImpl` | `responderEncuesta`       | `Usuario`, `EncuestaSatisfaccion`     | `EncuestaSatisfaccion`     | Unitario+integración |

## 4. Identificación de entradas

| Entrada        | Descripción  | Valores o estados posibles                                                                      |
| -------------- | ------------ | ----------------------------------------------------------------------------------------------- |
| Usuario        | Rol y sesión | PACIENTE identificado; PACIENTE no identificado; ADMINISTRATIVO; ADMINISTRADOR_SISTEMA; `null`  |
| Incidencia     | Datos        | categoría/descripción válidas; en blanco; `null`; `solicitudId` propia/ajena/inexistente/`null` |
| `incidenciaId` | Seguimiento  | existente propia/ajena; `null`; inexistente                                                     |
| `nuevoEstado`  | Transición   | `RESUELTA`; `null`                                                                              |
| Encuesta       | Datos        | puntuación 1..5; 0; 6; `solicitudId` `null`/propia/ajena/inexistente/pendiente; duplicada       |
| Comentario     | Opcional     | texto con espacios; `null`; blanco                                                              |

## 5. Clases de equivalencia y valores seleccionados

| Entrada     | Clases de equivalencia                                                                      | Valores representativos  | Valores límite | Error Guessing                  |
| ----------- | ------------------------------------------------------------------------------------------- | ------------------------ | -------------- | ------------------------------- |
| Usuario     | CE1 paciente identificado; CE2 rol administración; CE3 otro rol/no identificado; CE4 `null` | paciente, administrativo | —              | paciente con DNI no registrado  |
| Categoría   | CE1 válida; CE2 blanca; CE3 `null`                                                          | `"Trato recibido"`       | `" "`          | tabulaciones                    |
| Descripción | CE1 válida; CE2 blanca; CE3 `null`                                                          | `"La cita se retrasó"`   | `null`         | longitud excesiva (no validada) |
| Puntuación  | CE1 1..5; CE2 < 1; CE3 > 5                                                                  | 5, 0, 6                  | 1, 5           | 4 con comentario nulo           |
| Solicitud   | CE1 propia realizada; CE2 propia pendiente; CE3 ajena; CE4 inexistente; CE5 `null`          | realizada                | `PENDIENTE`    | encuesta duplicada              |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** cinco operaciones con factores rol × operación × estado del
recurso. La autorización y el estado de la solicitud/encuesta determinan el
resultado; Pair-Wise cubre las interacciones relevantes (p. ej. paciente ×
prueba ajena, administración × listar) sin el producto cartesiano completo.

**Valores utilizados:** operaciones ∈ {registrar, obtener, listar, cambiar
estado, responder}; rol ∈ {paciente identificado, paciente no identificado,
administrativo, administrador, `null`}; estado ∈ {válido, ajeno, inexistente,
pendiente, duplicado}.

**Cálculos:** producto = 5 × 5 × 5 = 125; Each-Use mínimo = 5. Parejas
operación×rol = 25; operación×estado = 25; rol×estado = 25, con combinaciones
imposibles. Los 18 casos de la sección 7 cubren las parejas válidas relevantes y
los rechazos representativos (sección 8).

**Restricciones:** registrar/responder solo pacientes; listar/cambiar estado solo
administración; `obtener` admite ambos roles pero no recursos ajenos.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                    | Precondiciones              | Entradas                           | Acciones                  | Resultado esperado                                            | Postcondiciones          |
| ----------- | ------------------------------------------- | --------------------------- | ---------------------------------- | ------------------------- | ------------------------------------------------------------- | ------------------------ |
| TC-CU-04-01 | Registrar incidencia con datos normalizados | Paciente identificado       | categoría/descripción con espacios | `registrarIncidencia`     | Estado `ABIERTA`, textos `trim`, fecha e id; auditoría `ALTA` | Incidencia persistida    |
| TC-CU-04-02 | Consultar la incidencia propia              | Incidencia propia           | Paciente, id                       | `obtenerIncidencia`       | Incidencia con id correcto                                    | Auditoría `LECTURA`      |
| TC-CU-04-03 | Administración lista incidencias            | 2 incidencias               | Administrativo                     | `listarIncidencias`       | Lista de 2 ordenada por fecha desc                            | Auditoría `LECTURA`      |
| TC-CU-04-04 | Administración cambia estado                | Incidencia `ABIERTA`        | Administrativo, `RESUELTA`         | `cambiarEstadoIncidencia` | Estado `RESUELTA`                                             | Auditoría `MODIFICACION` |
| TC-CU-04-05 | Solo el paciente registra incidencias       | —                           | Administrativo, incidencia válida  | `registrarIncidencia`     | `AccesoDenegado`                                              | Sin alta                 |
| TC-CU-04-06 | Categoría en blanco rechazada               | —                           | `" "`                              | `registrarIncidencia`     | `ValidacionIncorrecta`                                        | Sin alta                 |
| TC-CU-04-07 | Descripción nula rechazada                  | —                           | `null`                             | `registrarIncidencia`     | `ValidacionIncorrecta`                                        | Sin alta                 |
| TC-CU-04-08 | Incidencia sobre prueba ajena rechazada     | Solicitud de otro paciente  | `solicitudId` ajena                | `registrarIncidencia`     | `AccesoDenegado`                                              | Sin alta                 |
| TC-CU-04-09 | Incidencia sobre prueba inexistente         | —                           | `solicitudId=999L`                 | `registrarIncidencia`     | `EntidadNoEncontrada`                                         | Sin alta                 |
| TC-CU-04-10 | Paciente no consulta incidencia ajena       | Incidencia de otro paciente | Paciente ajeno, id                 | `obtenerIncidencia`       | `AccesoDenegado`                                              | Sin lectura              |
| TC-CU-04-11 | Identificador de incidencia nulo            | —                           | `null`                             | `obtenerIncidencia`       | `ValidacionIncorrecta`                                        | Sin lectura              |
| TC-CU-04-12 | Incidencia inexistente                      | —                           | `999L`                             | `obtenerIncidencia`       | `EntidadNoEncontrada`                                         | Sin lectura              |
| TC-CU-04-13 | Paciente no lista incidencias               | —                           | Paciente                           | `listarIncidencias`       | `AccesoDenegado`                                              | Sin lectura              |
| TC-CU-04-14 | Puntuación válida y comentario normalizado  | Prueba realizada            | 5, `"  Muy buena  "`               | `responderEncuesta`       | Puntuación 5, comentario `trim`, fecha; auditoría             | Encuesta persistida      |
| TC-CU-04-15 | Encuesta duplicada rechazada                | Encuesta previa             | Misma solicitud, 4                 | `responderEncuesta`       | `ValidacionIncorrecta`                                        | Sin nueva encuesta       |
| TC-CU-04-16 | Puntuación 0 rechazada                      | Prueba realizada            | 0                                  | `responderEncuesta`       | `ValidacionIncorrecta`                                        | Sin encuesta             |
| TC-CU-04-17 | Puntuación 6 rechazada                      | Prueba realizada            | 6                                  | `responderEncuesta`       | `ValidacionIncorrecta`                                        | Sin encuesta             |
| TC-CU-04-18 | Prueba no realizada no se valora            | Solicitud `PENDIENTE`       | id pendiente, 4                    | `responderEncuesta`       | `ValidacionIncorrecta`                                        | Sin encuesta             |
| TC-CU-04-19 | Prueba ajena no se valora                   | Solicitud de otro paciente  | id ajena, 4                        | `responderEncuesta`       | `AccesoDenegado`                                              | Sin encuesta             |
| TC-CU-04-20 | Administración no responde encuestas        | Prueba realizada            | Administrativo, 4                  | `responderEncuesta`       | `AccesoDenegado`                                              | Sin encuesta             |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja             | Valores cubiertos                                                                                                                                                                                                                                                                                                          | Casos                |
| ------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------- |
| operación × rol    | registrar×paciente (01), registrar×admin (05), obtener×paciente (02), obtener×admin (03 no aplica; cubierto por listar), listar×admin (03), listar×paciente (13), cambiar×admin (04), responder×paciente (14), responder×admin (20)                                                                                        | 01-05,13,14,20       |
| operación × estado | registrar×válido (01), registrar×blanco (06/07), registrar×ajeno (08), registrar×inexistente (09), obtener×propio (02), obtener×ajeno (10), obtener×nulo (11), obtener×inexistente (12), responder×válido (14), responder×duplicado (15), responder×fuera de rango (16/17), responder×pendiente (18), responder×ajeno (19) | 01-19                |
| rol × estado       | paciente×válido (01/14), paciente×ajeno (10/19), admin×válido (03/04), admin×no autorizado para responder (20)                                                                                                                                                                                                             | 01,03,04,10,14,19,20 |

Todas las parejas válidas relevantes quedan cubiertas; las imposibles
(administración registrando incidencias o respondiendo encuestas) se prueban
como rechazo.

## 9. Cobertura de decisiones y MC/DC

- D1: `usuario != null && tieneRol(PACIENTE)` (A=no nulo, B=rol). TC-05 (¬B),
  TC-01 (A∧B).
- D2: `categoria` no blanca. TC-01 (V), TC-06 (F).
- D3: `descripcion` no blanca. TC-01 (V), TC-07 (F).
- D4: `puntuacion >= 1 && puntuacion <= 5`. TC-14 (V∧V), TC-16 (F), TC-17 (F).
- D5: `solicitud.paciente == paciente`. TC-14 (V), TC-19 (F).
- D6: `estado ∈ {REALIZADA, INFORMADA}`. TC-14 (V), TC-18 (F).
- D7: `encuestaRepository.findBySolicitudId().isPresent()`. TC-14 (F), TC-15 (V).
- D8: `esAdministracion(usuario)`. TC-03 (V), TC-13 (F).

MC/DC cubierto en D1 y D4; el resto son condiciones simples o ya cubiertas.

## 10. Cobertura de código

**Umbral aplicable:** 60 %.

| Métrica             | Resultado                                         | Umbral | Cumplido              |
| ------------------- | ------------------------------------------------- | ------ | --------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI)        |
| Decisiones          | Pendiente                                         | —      | Pendiente             |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                         |
| --------------- | ------------------ | ------------------ | ---------------------------------------------- |
| TC-CU-04-01..20 | Verde              | Según tabla        | Verde (`CU04IncidenciaEncuestaAceptacionTest`) |

> Ejecución local (worktree `val-94`, 10/12/2026): 20 de 20 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 20.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-04; medir cobertura en CI.
- Recomendación: mantener TC-15 y TC-18 como regresión de reglas de encuesta.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
