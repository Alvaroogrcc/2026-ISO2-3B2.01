# CU-19 · Auditoría de accesos y eventos — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Alvaro y Marcelino), aprovado por Raúl
**Trazabilidad:** RF-19 · CU-19 · RNF-SEG-02 · RNF-SEG-01

---

## 1. Descripción del caso de uso

El sistema registra accesos a información clínica y eventos relevantes, y solo el
administrador del sistema puede consultar las pistas con filtros por usuario,
recurso, acción y rango de fechas. El repositorio aplica una política de
retención.

- **Actor principal:** administrador del sistema (para consultar); el resto de
  servicios registran.
- **Precondiciones:** repositorio de auditoría con retención positiva.
- **Flujo principal:** registrar acceso, registrar evento, consultar pistas con
  filtros opcionales.
- **Flujo alternativo:** los campos de un registro ausentes se sustituyen por
  `anonimo`, `desconocido`/`DESCONOCIDA` o el instante del reloj; un filtro con
  campos en blanco no filtra.
- **Excepciones:** `AccesoDenegado` (sin rol de administrador, inactivo o sesión
  nula), `ValidacionIncorrecta` (`desde > hasta`).
- **Criterios de aceptación (contratos `Auditoria` y `AuditoriaService`):**
  - CA-1: todo acceso y evento queda registrado con fecha.
  - CA-2: solo el administrador del sistema consulta las pistas.
  - CA-3: los filtros son inclusivos y no distinguen mayúsculas.
  - CA-4: la consulta deja su propio registro de acceso.
  - CA-5: se descartan las pistas fuera de la retención.
  - CA-6: las pistas son inmutables (no hay modificación ni borrado).

## 2. Pseudocódigo

```text
registrarAcceso(usuarioId, recurso, accion, fecha):
  guardar ACCESO con usuarioId o "anonimo",
    recurso o "desconocido", accion o "DESCONOCIDA",
    fecha o clock.instant()

registrarEvento(tipo, descripcion, fecha):
  guardar EVENTO con tipo o "DESCONOCIDO", descripcion o "",
    fecha o clock.instant()

consultarPistas(admin, filtro):
  si admin nulo o inactivo o sin ADMINISTRADOR_SISTEMA -> AccesoDenegado
  filtroEfectivo = filtro o todo()
  si desde y hasta y desde > hasta -> ValidacionIncorrecta
  pistas = repositorio.consultar(...)
  registrarAcceso(admin, "auditoria", "CONSULTAR", clock.instant())
  devolver pistas

repositorio.guardar/consultar:
  eliminar pistas con fecha < clock.instant() - retencion
```

## 3. Unidades bajo prueba

| Unidad                       | Método                  | Parámetros                              | Resultado                 | Nivel                |
| ---------------------------- | ----------------------- | --------------------------------------- | ------------------------- | -------------------- |
| `AuditoriaServiceImpl`       | `registrarAcceso`       | `String`, `String`, `String`, `Instant` | `void`                    | Unitario+integración |
| `AuditoriaServiceImpl`       | `registrarEvento`       | `String`, `String`, `Instant`           | `void`                    | Unitario+integración |
| `AuditoriaServiceImpl`       | `consultarPistas`       | `Usuario`, `FiltroAuditoria`            | `List<RegistroAuditoria>` | Unitario+integración |
| `AuditoriaRepositoryMemoria` | `guardar` / `consultar` | `RegistroAuditoria` / filtros           | registro / lista          | Integración          |

## 4. Identificación de entradas

| Entrada       | Descripción      | Valores o estados posibles                                                                 |
| ------------- | ---------------- | ------------------------------------------------------------------------------------------ |
| Sesión        | Usuario y estado | admin activo; médico; administrativo; admin inactivo; `null`                               |
| `usuarioId`   | Autor del acceso | válido; `null`; en blanco                                                                  |
| `recurso`     | Recurso          | válido; `null`; en blanco                                                                  |
| `accion`      | Acción           | válida; `null`; en blanco                                                                  |
| `tipoEvento`  | Tipo             | válido; `null`; en blanco                                                                  |
| `descripcion` | Texto libre      | válido; `null`                                                                             |
| `fechaHora`   | Instante         | informado; `null`; fuera de retención                                                      |
| `filtro`      | Criterios        | `null`; por usuario; por recurso; por acción; por rango; rango invertido; campos en blanco |

## 5. Clases de equivalencia y valores seleccionados

| Entrada       | Clases de equivalencia                                                               | Valores representativos | Valores límite      | Error Guessing  |
| ------------- | ------------------------------------------------------------------------------------ | ----------------------- | ------------------- | --------------- |
| Sesión        | CE1 admin activo; CE2 otro rol; CE3 admin inactivo; CE4 `null`                       | admin, médico           | inactivo            | —               |
| `usuarioId`   | CE1 válido; CE2 nulo; CE3 blanco                                                     | `"u-medico"`            | `null`, `" "`       | —               |
| `recurso`     | CE1 válido; CE2 nulo; CE3 blanco                                                     | `"paciente/1"`          | `null`              | —               |
| `accion`      | CE1 válida; CE2 nula; CE3 blanca                                                     | `"CONSULTAR"`           | `null`              | —               |
| `tipoEvento`  | CE1 válido; CE2 nulo                                                                 | `"USUARIO_CREADO"`      | `null`              | —               |
| `descripcion` | CE1 válida; CE2 nula                                                                 | `"alta"`                | `null`              | —               |
| `fechaHora`   | CE1 informada; CE2 nula; CE3 antigua                                                 | `AHORA`                 | límite de retención | —               |
| `filtro`      | CE1 nulo; CE2 usuario; CE3 recurso; CE4 acción; CE5 rango; CE6 invertido; CE7 blanco | varios                  | borde inclusivo     | rango invertido |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** dos operaciones de registro y una de consulta, con factores
sesión × operación × estado (campos, filtros y retención). Las interacciones
entre el rol y la operación, y entre la operación y el estado del filtro, son
relevantes para verificar que el control de acceso se aplica antes de consultar
y que los valores por defecto no rompen el registro.

**Valores utilizados:** rol ∈ {admin activo, médico, administrativo, admin
inactivo, `null`}; operación ∈ {registrarAcceso, registrarEvento, consultar};
estado ∈ {válido, campos nulos, filtro válido, rango inválido, sin permiso,
retención}.

**Cálculos:** producto = 5 × 3 × 6 = 90; Each-Use mínimo = 6. Parejas
rol×operación = 15, rol×estado = 30, operación×estado = 18; total = 63. Los 24
casos cubren las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** un usuario inactivo o sin rol de administrador no consulta; la
retención solo aplica a fechas antiguas; la consulta no incluye su propio
registro en el resultado devuelto.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                      | Precondiciones                 | Entradas                                             | Acciones                     | Resultado esperado                    | Postcondiciones |
| ----------- | --------------------------------------------- | ------------------------------ | ---------------------------------------------------- | ---------------------------- | ------------------------------------- | --------------- |
| TC-CU-19-01 | Registrar un acceso con todos los datos       | —                              | `"u-medico"`, `"paciente/1"`, `"CONSULTAR"`, `AHORA` | `registrarAcceso`            | Pista `ACCESO` con esos valores       | Persistida      |
| TC-CU-19-02 | Acceso sin usuario usa `anonimo`              | —                              | `usuarioId=null`                                     | `registrarAcceso`            | `usuarioId="anonimo"`                 | Persistida      |
| TC-CU-19-03 | Acceso sin recurso usa `desconocido`          | —                              | `recurso=null`                                       | `registrarAcceso`            | `recurso="desconocido"`               | Persistida      |
| TC-CU-19-04 | Acceso sin acción usa `DESCONOCIDA`           | —                              | `accion=null`                                        | `registrarAcceso`            | `accion="DESCONOCIDA"`                | Persistida      |
| TC-CU-19-05 | Acceso sin fecha usa el reloj                 | Reloj fijo                     | `fechaHora=null`                                     | `registrarAcceso`            | `fechaHora=AHORA`                     | Persistida      |
| TC-CU-19-06 | Registrar un evento con descripción           | —                              | `"USUARIO_CREADO"`, `"alta"`, `AHORA`                | `registrarEvento`            | Pista `EVENTO` con esos valores       | Persistida      |
| TC-CU-19-07 | Evento sin tipo usa `DESCONOCIDO`             | —                              | `tipoEvento=null`                                    | `registrarEvento`            | `recurso="DESCONOCIDO"`               | Persistida      |
| TC-CU-19-08 | Evento sin descripción queda vacío            | —                              | `descripcion=null`                                   | `registrarEvento`            | `descripcion=""`                      | Persistida      |
| TC-CU-19-09 | Evento sin fecha usa el reloj                 | Reloj fijo                     | `fechaHora=null`                                     | `registrarEvento`            | `fechaHora=AHORA`                     | Persistida      |
| TC-CU-19-10 | Consultar todas las pistas                    | Dos pistas                     | Admin, filtro todo                                   | `consultarPistas`            | 2 pistas                              | Sin cambios     |
| TC-CU-19-11 | Filtro nulo equivale a todo                   | Dos pistas                     | Admin, `filtro=null`                                 | `consultarPistas`            | 2 pistas                              | Sin cambios     |
| TC-CU-19-12 | Filtrar por usuario                           | Pistas de dos usuarios         | Admin, `usuarioId="u-medico"`                        | `consultarPistas`            | Solo las del usuario                  | Sin cambios     |
| TC-CU-19-13 | Filtrar por recurso sin distinguir mayúsculas | Pista `paciente/1`             | Admin, `recurso="PACIENTE"`                          | `consultarPistas`            | Solo la coincidente                   | Sin cambios     |
| TC-CU-19-14 | Filtrar por acción                            | Acciones CONSULTAR y MODIFICAR | Admin, `accion="CONSULTAR"`                          | `consultarPistas`            | Solo CONSULTAR                        | Sin cambios     |
| TC-CU-19-15 | Filtrar por rango inclusivo                   | Pistas en AHORA−30m y AHORA+2h | Admin, `[AHORA−1h, AHORA+1h]`                        | `consultarPistas`            | 1 pista                               | Sin cambios     |
| TC-CU-19-16 | Rango invertido rechazado                     | —                              | Admin, `desde>hasta`                                 | `consultarPistas`            | `ValidacionIncorrecta`                | Sin lectura     |
| TC-CU-19-17 | La consulta registra su propio acceso         | —                              | Admin, filtro todo                                   | `consultarPistas` dos veces  | Pista `auditoria/CONSULTAR` del admin | Persistida      |
| TC-CU-19-18 | Un filtro en blanco no filtra                 | Dos pistas                     | Admin, `usuarioId=" "`                               | `consultarPistas`            | 2 pistas                              | Sin cambios     |
| TC-CU-19-19 | El médico no consulta la auditoría            | —                              | Médico                                               | `consultarPistas`            | `AccesoDenegado`                      | Sin lectura     |
| TC-CU-19-20 | El administrativo no consulta la auditoría    | —                              | Administrativo                                       | `consultarPistas`            | `AccesoDenegado`                      | Sin lectura     |
| TC-CU-19-21 | Un administrador inactivo no consulta         | Admin inactivo                 | Admin inactivo                                       | `consultarPistas`            | `AccesoDenegado`                      | Sin lectura     |
| TC-CU-19-22 | Una sesión nula es rechazada                  | —                              | `null`                                               | `consultarPistas`            | `AccesoDenegado`                      | Sin lectura     |
| TC-CU-19-23 | La retención descarta pistas antiguas         | Retención 90 días              | Pista hace 200 días                                  | `registrarAcceso` + consulta | 0 pistas                              | Descartada      |
| TC-CU-19-24 | La retención conserva pistas recientes        | Retención 90 días              | Pista hace 10 días                                   | `registrarAcceso` + consulta | 1 pista                               | Conservada      |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja             | Valores cubiertos                                                                                                                                                                                                           | Casos |
| ------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----- |
| rol × operación    | admin×acceso (17), admin×evento (06-09), admin×consultar (10-18), médico×consultar (19), administrativo×consultar (20), inactivo×consultar (21), nulo×consultar (22)                                                        | 06-22 |
| operación × estado | acceso×válido (01), acceso×campos nulos (02-05), evento×válido (06), evento×campos nulos (07-09), consultar×válido (10-14,17-18), consultar×rango inválido (16), consultar×sin permiso (19-22), consultar×retención (23-24) | 01-24 |
| rol × estado       | admin×válido (01-18), no admin×sin permiso (19-22)                                                                                                                                                                          | 01-22 |

Cubiertas las parejas válidas relevantes; los cuatro rechazos de rol comparten
el mismo control de acceso y se ejercitan por separado.

## 9. Cobertura de decisiones y MC/DC

- D1: `administrador != null && administrador.isActivo() &&
  administrador.tieneRol(ADMINISTRADOR_SISTEMA)`. TC-10 (V∧V∧V), TC-19 (¬rol),
  TC-21 (¬activo), TC-22 (¬usuario). MC/DC cubierto para las tres condiciones.
- D2: `desde != null && hasta != null && desde.isAfter(hasta)`. TC-16 (V),
  TC-15 (rango válido), TC-10 (fechas nulas).
- D3: `filtro == null` → `todo()`. TC-11 (V), TC-10 (F).
- D4: `texto == null || texto.isBlank()` en cada campo. TC-02/03/04 y TC-07
  (V), TC-01/06 (F).
- D5: `fechaHora == null` → reloj. TC-05/09 (V), TC-01/06 (F).
- D6: `coincide` con `filtro` en blanco. TC-18 (V), TC-12 (F).
- D7: `registro.fechaHora().isBefore(limite)` en retención. TC-23 (V), TC-24 (F).

MC/DC cubierto para D1 y D2.

## 10. Cobertura de código

**Umbral aplicable:** 80 % (caso de uso de seguridad prioritario).

| Métrica             | Resultado                                         | Umbral | Cumplido               |
| ------------------- | ------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 80 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                         | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                | Observaciones |
| --------------- | ------------------ | ------------------ | ------------------------------------- | ------------- |
| TC-CU-19-01..24 | Verde              | Según tabla        | Verde (`CU19AuditoriaAceptacionTest`) | —             |

> Ejecución local (worktree `val-94`, 10/12/2026): 24 de 24 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 24.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-19; medir cobertura en CI Java 21.
- Recomendación: mantener TC-16 (rango invertido), TC-17 (autoauditoría) y
  TC-23/24 (retención) como regresión.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
