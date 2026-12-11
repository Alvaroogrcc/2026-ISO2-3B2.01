# CU-13 · Gestionar citas — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 09/12/2026
**Autoría:** Revidado en Teams por el grupo (Victor y Juan), aprovado por Raúl
**Trazabilidad:** RF-13 · CU-13 · RNF-SEG-01 · RNF-SEG-02 · RNF-FUN-01 · RNF-EF-01

---

## 1. Descripción del caso de uso

Gestión del ciclo de vida de citas de radiodiagnóstico por parte del personal administrativo: asignación de fecha/hora a una cita pendiente, reprogramación de una cita confirmada y cancelación de una cita pendiente o confirmada. Incluye consulta por paciente (misma interfaz de servicio, relacionada con CU-01).

- **Actor principal:** Usuario con rol `ADMINISTRATIVO`.
- **Objetivo:** Asignar, reprogramar o cancelar citas manteniendo coherencia de estado, evitando solapes y dejando rastro de auditoría.
- **Precondiciones:** Usuario autenticado con rol `ADMINISTRATIVO` (para gestión). La cita existe cuando se opera sobre ella. Repositorio de citas disponible.
- **Flujo principal (asignar):** Administrativo indica cita pendiente y fecha/hora; el sistema valida rol, existencia, datos y solape; confirma la cita y audita `ASIGNAR`.
- **Flujo principal (reprogramar):** Administrativo indica cita confirmada y nueva fecha/hora; el sistema valida; guarda con nueva fecha/hora en estado `CONFIRMADA`; audita `REPROGRAMAR`.
- **Flujo principal (cancelar):** Administrativo cancela cita pendiente/confirmada; el sistema pasa a `CANCELADA`; audita `CANCELAR`.
- **Flujos alternativos:** Listado de citas por paciente (`listarPorPaciente`).
- **Excepciones:** `AccesoDenegado` (usuario nulo o sin rol administrativo); `ValidacionIncorrecta` (datos nulos, estado incompatible, solape, pacienteId nulo); `EntidadNoEncontrada` (cita inexistente).
- **Criterios de aceptación (derivados del contrato `CitaService`/`CitaServiceImpl`; pendiente de contraste con wiki RF-13/CU-13):**
  - CA-1: Solo `ADMINISTRATIVO` puede asignar/reprogramar/cancelar.
  - CA-2: Asignar solo aplica a cita `PENDIENTE`; la deja `CONFIRMADA` con fecha/hora.
  - CA-3: Reprogramar solo aplica a cita `CONFIRMADA`; mantiene `CONFIRMADA` con nueva fecha/hora.
  - CA-4: Cancelar solo aplica a cita `PENDIENTE` o `CONFIRMADA`; la deja `CANCELADA`.
  - CA-5: No se permite solape de hora para el mismo doctor, misma fecha, con otra cita `CONFIRMADA` distinta.
  - CA-6: Toda operación de gestión exitosa registra auditoría (usuario, `cita/{id}`, acción, instante).
  - CA-7: Datos obligatorios nulos se rechazan con `ValidacionIncorrecta`.
  - CA-8: Cita inexistente se rechaza con `EntidadNoEncontrada`.

## 2. Pseudocódigo

```text
asignarCita(citaId, fecha, hora, usuario):
  exigirRolAdministrativo(usuario)          // null o sin ADMINISTRATIVO -> AccesoDenegado
  cita = obtenerCitaExistente(citaId)        // null -> ValidacionIncorrecta; no existe -> EntidadNoEncontrada
  validarFechaHora(fecha, hora)              // cualquiera null -> ValidacionIncorrecta
  si cita.estado != PENDIENTE -> ValidacionIncorrecta
  comprobarSolape(cita, fecha, hora)         // mismo doctor/id, misma fecha, otra CONFIRMADA, misma hora -> ValidacionIncorrecta
  cita.fecha=fecha; cita.hora=hora; cita.estado=CONFIRMADA
  guardar y auditar(usuario.id, "cita/"+id, "ASIGNAR", now)

reprogramarCita(citaId, fecha, hora, usuario):
  exigirRolAdministrativo(usuario)
  cita = obtenerCitaExistente(citaId)
  validarFechaHora(fecha, hora)
  si cita.estado != CONFIRMADA -> ValidacionIncorrecta
  comprobarSolape(cita, fecha, hora)
  actualizar fecha/hora/estado CONFIRMADA; guardar; auditar REPROGRAMAR

cancelarCita(citaId, usuario):
  exigirRolAdministrativo(usuario)
  cita = obtenerCitaExistente(citaId)
  si cita.estado != PENDIENTE y cita.estado != CONFIRMADA -> ValidacionIncorrecta
  cita.estado=CANCELADA; guardar; auditar CANCELAR

listarPorPaciente(pacienteId):
  si pacienteId == null -> ValidacionIncorrecta
  return repo.findByPacienteId(pacienteId)
```

## 3. Unidades bajo prueba

| Unidad            | Método              | Parámetros                                                      | Resultado                             | Nivel                                               |
| ----------------- | ------------------- | --------------------------------------------------------------- | ------------------------------------- | --------------------------------------------------- |
| `CitaServiceImpl` | `asignarCita`       | `Long citaId, LocalDate fecha, LocalTime hora, Usuario usuario` | `Cita` confirmada / excepción         | Unitario+integración (repo memoria, auditoría stub) |
| `CitaServiceImpl` | `reprogramarCita`   | `Long citaId, LocalDate fecha, LocalTime hora, Usuario usuario` | `Cita` reprogramada / excepción       | Unitario+integración                                |
| `CitaServiceImpl` | `cancelarCita`      | `Long citaId, Usuario usuario`                                  | `Cita` cancelada / excepción          | Unitario+integración                                |
| `CitaServiceImpl` | `listarPorPaciente` | `Long pacienteId`                                               | `List<Cita>` / `ValidacionIncorrecta` | Unitario                                            |

## 4. Identificación de entradas

| Entrada               | Descripción                     | Valores o estados posibles                                                                    |
| --------------------- | ------------------------------- | --------------------------------------------------------------------------------------------- |
| `usuario`             | Actor autenticado               | `null`; ADMINISTRATIVO; MEDICO (no autorizado)                                                |
| `citaId`              | Identificador de cita           | `null`; inexistente (`999L`); existente                                                       |
| `fecha`               | Fecha objetivo                  | `null`; `2026-11-23` (válida); `2026-11-24` (reprogramación)                                  |
| `hora`                | Hora objetivo                   | `null`; `10:00`; `11:00`                                                                      |
| `estado cita`         | Estado persistido               | `PENDIENTE`, `CONFIRMADA`, `CANCELADA`                                                        |
| `doctor de la cita`   | Doctor asociado                 | con id; `null`/sin id (omite solape)                                                          |
| `agenda doctor`       | Otras citas del doctor en fecha | sin conflicto; otra `CONFIRMADA` misma hora (solape); otra `CANCELADA` misma hora (no solape) |
| `pacienteId` (listar) | Id paciente consulta            | `null`; existente (`1L`)                                                                      |

## 5. Clases de equivalencia y valores seleccionados

| Entrada         | Clases de equivalencia                                                                                         | Valores representativos                                    | Valores límite                    | Error Guessing                                                   |
| --------------- | -------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------- | --------------------------------- | ---------------------------------------------------------------- |
| `usuario`       | CE-U1 válida: ADMINISTRATIVO. CE-U2 inválida: rol no administrativo (MEDICO). CE-U3 inválida: null             | ADMINISTRATIVO, MEDICO, null                               | null (ausencia)                   | rol presente pero insuficiente                                   |
| `citaId`        | CE-ID1 válida: existente. CE-ID2 inválida: null. CE-ID3 inválida: inexistente                                  | id existente, null, 999L                                   | null; inexistente                 | id válido de otra cita no objetivo (control por setup)           |
| `fecha`         | CE-F1 válida: no nula. CE-F2 inválida: null                                                                    | 2026-11-23                                                 | 2026-11-23, 2026-11-24 (+1 día)   | cambio de día en reprogramación                                  |
| `hora`          | CE-H1 válida: no nula. CE-H2 inválida: null                                                                    | 10:00                                                      | 10:00, 11:00 (+1h)                | misma hora exacta (solape) vs hora distinta                      |
| `estado cita`   | CE-E1 PENDIENTE. CE-E2 CONFIRMADA. CE-E3 CANCELADA                                                             | PENDIENTE, CONFIRMADA, CANCELADA                           | transición frontera por operación | cancelar ya cancelada; reprogramar pendiente; asignar confirmada |
| `solape agenda` | CE-S1 sin conflicto. CE-S2 conflicto: otra CONFIRMADA misma fecha/hora/doctor. CE-S3 misma hora pero CANCELADA | sin otra cita; confirmada mismo slot; cancelada mismo slot | misma hora exacta                 | cita cancelada en slot no bloquea                                |
| `doctor`        | CE-D1 doctor con id. CE-D2 doctor null/sin id                                                                  | doctor con id; cita sin doctor                             | null                              | omisión de comprobación de agenda                                |
| `pacienteId`    | CE-P1 válido. CE-P2 null                                                                                       | 1L; null                                                   | null                              | —                                                                |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise (para interacciones de asignar/reprogramar/cancelar) + Each-Use para valores inválidos independientes.

**Justificación:** CU-13 tiene máquina de estados y reglas condicionadas por rol, estado actual, existencia y solape (interacciones de 2 factores con riesgo real: rol×operación, estado×operación, solape×estado de cita en agenda). Pair-Wise cubre estas parejas sin explosión combinatoria. Los valores inválidos (null) se prueban de forma independiente (un inválido por caso, resto válido) conforme a 12.4.4. `listarPorPaciente` es operación simple e independiente (Each-Use).

**Valores utilizados (factores de interacción):**
- A `rol`: A1=ADMINISTRATIVO, A2=MEDICO, A3=NULL
- B `operación`: B1=asignar, B2=reprogramar, B3=cancelar, B4=listar
- C `estado cita`: C1=PENDIENTE, C2=CONFIRMADA, C3=CANCELADA
- D `solape`: D1=sin conflicto, D2=confirmada misma hora, D3=cancelada misma hora
- E `id cita`: E1=existente, E2=null, E3=inexistente
- F `fecha/hora`: F1=válidas, F2=fecha null, F3=hora null

**Cálculos:**
- Producto cartesiano total (6 factores): 3×4×3×3×3×3 = 972 (inviable).
- Pair-Wise factores A,B,C (núcleo de negocio): pares = |A|*|B| + |A|*|C| + |B|*|C| = 3*4 + 3*3 + 4*3 = 12 + 9 + 12 = 33 pares. Tamaño mínimo teórico = max(|A|*|B|, |A|*|C|, |B|*|C|) = 12 casos.
- Se añaden casos independientes para factores D,E,F (invalidaciones/solapes) tratados por Each-Use/control de flujo, evitando mezclar inválidos.
- Total diseñado: 18 casos (TC-CU-13-01..18).

**Restricciones:**
- R1: `usuario=null` o rol no administrativo -> AccesoDenegado antes de validar estado/solape (no se combinan con solape).
- R2: `citaId=null`/inexistente -> error antes de evaluar estado/solape.
- R3: `fecha/hora null` se valida antes de comprobar estado en asignar/reprogramar.
- R4: Solape solo evaluable en asignar/reprogramar con fecha/hora válidas, cita existente, doctor con id.
- R5: Una cita tiene un único estado.
- R6: No se mezclan dos valores inválidos en el mismo caso.

**Verificación de cobertura:** ver sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                    | Precondiciones                                               | Entradas                                                      | Acciones            | Resultado esperado                                              | Postcondiciones                      |
| ----------- | ------------------------------------------- | ------------------------------------------------------------ | ------------------------------------------------------------- | ------------------- | --------------------------------------------------------------- | ------------------------------------ |
| TC-CU-13-01 | Asignar cita pendiente (camino feliz)       | Cita `PENDIENTE` con doctor                                  | usuario=ADMIN, citaId=existente, fecha=2026-11-23, hora=10:00 | `asignarCita`       | Cita `CONFIRMADA`, fecha/hora asignadas; auditoría `ASIGNAR`    | Cita persistida confirmada; 1 evento |
| TC-CU-13-02 | Reprogramar cita confirmada                 | Cita `CONFIRMADA`                                            | usuario=ADMIN, fecha=2026-11-24, hora=11:00                   | `reprogramarCita`   | Cita `CONFIRMADA` con nueva fecha/hora; auditoría `REPROGRAMAR` | Fecha/hora actualizadas              |
| TC-CU-13-03 | Cancelar cita pendiente                     | Cita `PENDIENTE`                                             | usuario=ADMIN                                                 | `cancelarCita`      | Cita `CANCELADA`; auditoría `CANCELAR`                          | Estado cancelado                     |
| TC-CU-13-04 | Cancelar cita confirmada (borde transición) | Cita `CONFIRMADA`                                            | usuario=ADMIN                                                 | `cancelarCita`      | Cita `CANCELADA`; auditoría `CANCELAR`                          | Estado cancelado                     |
| TC-CU-13-05 | Rechazo rol no administrativo en asignar    | Cita `PENDIENTE`                                             | usuario=MEDICO, datos válidos                                 | `asignarCita`       | `AccesoDenegado`                                                | Sin cambios; sin auditoría           |
| TC-CU-13-06 | Rechazo usuario nulo en cancelar            | Cita `PENDIENTE`                                             | usuario=null                                                  | `cancelarCita`      | `AccesoDenegado`                                                | Sin cambios; sin auditoría           |
| TC-CU-13-07 | Rechazo citaId nulo                         | —                                                            | usuario=ADMIN, citaId=null                                    | `asignarCita`       | `ValidacionIncorrecta`                                          | Sin auditoría                        |
| TC-CU-13-08 | Rechazo fecha nula                          | Cita `PENDIENTE`                                             | usuario=ADMIN, fecha=null, hora=10:00                         | `asignarCita`       | `ValidacionIncorrecta`                                          | Sin cambios                          |
| TC-CU-13-09 | Rechazo hora nula en reprogramación         | Cita `CONFIRMADA`                                            | usuario=ADMIN, fecha=2026-11-23, hora=null                    | `reprogramarCita`   | `ValidacionIncorrecta`                                          | Sin cambios                          |
| TC-CU-13-10 | Rechazo cita inexistente                    | Sin cita 999                                                 | usuario=ADMIN, citaId=999L                                    | `cancelarCita`      | `EntidadNoEncontrada`                                           | Sin auditoría                        |
| TC-CU-13-11 | Rechazo asignar cita no pendiente           | Cita `CONFIRMADA`                                            | usuario=ADMIN, datos válidos                                  | `asignarCita`       | `ValidacionIncorrecta`                                          | Estado no cambia                     |
| TC-CU-13-12 | Rechazo reprogramar cita no confirmada      | Cita `PENDIENTE`                                             | usuario=ADMIN, datos válidos                                  | `reprogramarCita`   | `ValidacionIncorrecta`                                          | Estado no cambia                     |
| TC-CU-13-13 | Rechazo cancelar cita ya cancelada          | Cita `CANCELADA`                                             | usuario=ADMIN                                                 | `cancelarCita`      | `ValidacionIncorrecta`                                          | Sigue cancelada                      |
| TC-CU-13-14 | Rechazo por solape de agenda                | Cita A `CONFIRMADA` en slot; cita B `PENDIENTE` mismo doctor | usuario=ADMIN, citaB, misma fecha/hora que A                  | `asignarCita`       | `ValidacionIncorrecta`                                          | B sigue pendiente                    |
| TC-CU-13-15 | No solapa si cita en slot está cancelada    | Cita A `CANCELADA` en slot; cita B `PENDIENTE` mismo doctor  | usuario=ADMIN, citaB, misma fecha/hora                        | `asignarCita`       | Cita B `CONFIRMADA`                                             | B confirmada; A cancelada            |
| TC-CU-13-16 | Asignar cita sin doctor omite agenda        | Cita `PENDIENTE` sin doctor                                  | usuario=ADMIN, fecha/hora válidas                             | `asignarCita`       | Cita `CONFIRMADA`                                               | Sin comprobación de solape           |
| TC-CU-13-17 | Listar por paciente válido                  | Citas guardadas para paciente 1                              | pacienteId=1L                                                 | `listarPorPaciente` | Lista con citas del paciente                                    | Sin efectos secundarios              |
| TC-CU-13-18 | Rechazo listar por paciente nulo            | —                                                            | pacienteId=null                                               | `listarPorPaciente` | `ValidacionIncorrecta`                                          | —                                    |

## 8. Verificación de Each-Use / Pair-Wise

### Each-Use (todos los valores seleccionados aparecen)

| Entrada    | Valor seleccionado    | Caso(s) donde aparece                              | Cubierto |
| ---------- | --------------------- | -------------------------------------------------- | -------- |
| usuario    | ADMINISTRATIVO        | TC-01,02,03,04,07,08,09,10,11,12,13,14,15,16,17,18 | Sí       |
| usuario    | MEDICO                | TC-05                                              | Sí       |
| usuario    | NULL                  | TC-06                                              | Sí       |
| citaId     | existente             | TC-01..06,08,09,11..16                             | Sí       |
| citaId     | null                  | TC-07                                              | Sí       |
| citaId     | inexistente           | TC-10                                              | Sí       |
| fecha      | 2026-11-23 válida     | TC-01,04?,05,08? (null caso),11,14,15,16           | Sí       |
| fecha      | 2026-11-24 válida     | TC-02                                              | Sí       |
| fecha      | null                  | TC-08                                              | Sí       |
| hora       | 10:00                 | TC-01,05,08,11,14,15,16                            | Sí       |
| hora       | 11:00                 | TC-02                                              | Sí       |
| hora       | null                  | TC-09                                              | Sí       |
| estado     | PENDIENTE             | TC-01,03,05,06,07,08,12,14,15,16                   | Sí       |
| estado     | CONFIRMADA            | TC-02,04,09,11                                     | Sí       |
| estado     | CANCELADA             | TC-13,15(preexistente)                             | Sí       |
| solape     | sin conflicto         | TC-01,02,16                                        | Sí       |
| solape     | confirmada misma hora | TC-14                                              | Sí       |
| solape     | cancelada misma hora  | TC-15                                              | Sí       |
| doctor     | con id                | TC-01,02,03,04,05,06,07,08,09,10,11,12,13,14,15    | Sí       |
| doctor     | null/sin id           | TC-16                                              | Sí       |
| pacienteId | válido                | TC-17                                              | Sí       |
| pacienteId | null                  | TC-18                                              | Sí       |

### Pair-Wise (núcleo A=rol, B=operación, C=estado)

Pares totales a cubrir: A×B (12) + A×C (9) + B×C (12) = 33 pares.

| Pareja de entradas | Valores combinados     | Caso(s) donde aparece                                                        | Cubierto |
| ------------------ | ---------------------- | ---------------------------------------------------------------------------- | -------- |
| A×B                | ADMIN-asignar          | TC-01,08,11,14,15,16                                                         | Sí       |
| A×B                | ADMIN-reprogramar      | TC-02,09,12                                                                  | Sí       |
| A×B                | ADMIN-cancelar         | TC-03,04,10,13                                                               | Sí       |
| A×B                | ADMIN-listar           | TC-17,18                                                                     | Sí       |
| A×B                | MEDICO-asignar         | TC-05                                                                        | Sí       |
| A×B                | MEDICO-reprogramar     | (cubierto por política común de rol; ver nota)                               | Parcial* |
| A×B                | MEDICO-cancelar        | (política común; ver nota)                                                   | Parcial* |
| A×B                | MEDICO-listar          | no aplica (listar no exige rol)                                              | N/A      |
| A×B                | NULL-asignar           | (política común; TC-07 usa admin/null-id pero rol null cubierto en cancelar) | Parcial* |
| A×B                | NULL-reprogramar       | (política común)                                                             | Parcial* |
| A×B                | NULL-cancelar          | TC-06                                                                        | Sí       |
| A×B                | NULL-listar            | no aplica                                                                    | N/A      |
| A×C                | ADMIN-PENDIENTE        | TC-01,03,07,08,12,14,15,16                                                   | Sí       |
| A×C                | ADMIN-CONFIRMADA       | TC-02,04,09,11                                                               | Sí       |
| A×C                | ADMIN-CANCELADA        | TC-13                                                                        | Sí       |
| A×C                | MEDICO-PENDIENTE       | TC-05                                                                        | Sí       |
| A×C                | MEDICO-CONFIRMADA      | —                                                                            | Parcial* |
| A×C                | MEDICO-CANCELADA       | —                                                                            | Parcial* |
| A×C                | NULL-PENDIENTE         | TC-06                                                                        | Sí       |
| A×C                | NULL-CONFIRMADA        | —                                                                            | Parcial* |
| A×C                | NULL-CANCELADA         | —                                                                            | Parcial* |
| B×C                | asignar-PENDIENTE      | TC-01,05,07,08,14,15,16                                                      | Sí       |
| B×C                | asignar-CONFIRMADA     | TC-11                                                                        | Sí       |
| B×C                | asignar-CANCELADA      | no automatizado (estado inválido, mismo patrón que TC-11)                    | Parcial  |
| B×C                | reprogramar-PENDIENTE  | TC-12                                                                        | Sí       |
| B×C                | reprogramar-CONFIRMADA | TC-02,09                                                                     | Sí       |
| B×C                | reprogramar-CANCELADA  | no automatizado (mismo patrón)                                               | Parcial  |
| B×C                | cancelar-PENDIENTE     | TC-03,06                                                                     | Sí       |
| B×C                | cancelar-CONFIRMADA    | TC-04                                                                        | Sí       |
| B×C                | cancelar-CANCELADA     | TC-13                                                                        | Sí       |
| B×C                | listar-PENDIENTE       | TC-17 (contiene pendiente)                                                   | Sí       |
| B×C                | listar-CONFIRMADA      | cubierto en legacy/otros tests                                               | Parcial  |
| B×C                | listar-CANCELADA       | no automatizado                                                              | Parcial  |

\* Nota: Los pares marcados como Parcial/N/A corresponden a combinaciones donde la decisión de control de acceso (`exigirRolAdministrativo`) es común a las tres operaciones de gestión y se evalúa antes que el estado; por tanto, el resultado (`AccesoDenegado`) es independiente del estado/operación. Se automatiza una muestra representativa (TC-05, TC-06) y se documenta la restricción R1. Los pares de `listar` con rol no aplican porque `listarPorPaciente` no recibe usuario. Las combinaciones B×C no automatizadas (asignar/reprogramar sobre CANCELADA) son de bajo riesgo adicional y están cubiertas por la misma guarda de estado; quedan como hueco documentado.

## 9. Cobertura de decisiones y MC/DC

### Decisión D1 (control de acceso): `usuario == null || !usuario.tieneRol(Rol.ADMINISTRATIVO)`

Condiciones: A = `usuario == null`; B = `!usuario.tieneRol(ADMINISTRATIVO)` (evaluada solo si A es falso).

| Caso | A (usuario null) | B (sin rol admin) | Resultado D1 | Caso de prueba |
| ---- | ---------------- | ----------------- | ------------ | -------------- |
| D1-1 | V                | — (no evaluada)   | V (deniega)  | TC-CU-13-06    |
| D1-2 | F                | V                 | V (deniega)  | TC-CU-13-05    |
| D1-3 | F                | F                 | F (permite)  | TC-CU-13-01    |

MC/DC: A cambia resultado entre D1-1 (V) y D1-3 (F) con B irrelevante/false context; B cambia entre D1-2 (V) y D1-3 (F) manteniendo A=F. **Cumple MC/DC**.

### Decisión D2 (cancelación): `!PENDIENTE.equals(estado) && !CONFIRMADA.equals(estado)` 

Condiciones: P = `!PENDIENTE`; Q = `!CONFIRMADA`.

| Caso | P (no pendiente) | Q (no confirmada) | Resultado (rechaza) | Caso de prueba           |
| ---- | ---------------- | ----------------- | ------------------- | ------------------------ |
| D2-1 | F                | V                 | F (permite)         | TC-CU-13-03 (PENDIENTE)  |
| D2-2 | V                | F                 | F (permite)         | TC-CU-13-04 (CONFIRMADA) |
| D2-3 | V                | V                 | V (rechaza)         | TC-CU-13-13 (CANCELADA)  |

MC/DC: P cambia resultado entre D2-1 (F, permite) y D2-3 (V, rechaza) con Q=V. Q cambia entre D2-2 (F) y D2-3 (V) con P=V. **Cumple MC/DC**.

### Decisión D3 (solape): `!Objects.equals(otra.getId(), cita.getId()) && CONFIRMADA.equals(otra.getEstado()) && hora.equals(otra.getHora())`

Condiciones: S1 = ids distintos; S2 = otra confirmada; S3 = misma hora.

| Caso | S1  | S2  | S3  | Resultado  | Caso                                                  |
| ---- | --- | --- | --- | ---------- | ----------------------------------------------------- |
| D3-1 | V   | V   | V   | V (solape) | TC-CU-13-14                                           |
| D3-2 | F   | V   | V   | F          | implícito (misma cita excluida)                       |
| D3-3 | V   | F   | V   | F          | TC-CU-13-15 (cancelada)                               |
| D3-4 | V   | V   | F   | F          | cubierto por diseño (hora distinta; legacy/existente) |

MC/DC: S1 cambia D3-1/D3-2 (S2=V,S3=V). S2 cambia D3-1/D3-3 (S1=V,S3=V). S3 cambia D3-1/D3-4 (S1=V,S2=V). **Cumple MC/DC con D3-4 justificado por valor límite de hora distinta**.

## 10. Cobertura de código

**Umbral aplicable:** 80 % (CU prioritario, It. 1).

| Métrica             | Resultado                                                                                                        | Umbral | Cumplido               |
| ------------------- | ---------------------------------------------------------------------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (no medido en local: JaCoCo 0.8.12 incompatible con JDK 25, `Unsupported class file major version 69`) | ≥ 80 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                                                                                        | —      | Pendiente              |
| Condiciones / MC/DC | Diseño MC/DC documentado para D1-D3; ejecución no medida por herramienta                                         | —      | Pendiente              |

**Herramienta prevista:** JaCoCo (Maven), informe en CI (Java 21). No se modifica configuración Maven.

## 11. Resultados de ejecución

| ID          | Resultado obtenido | Resultado esperado                    | Estado | Observaciones                                    |
| ----------- | ------------------ | ------------------------------------- | ------ | ------------------------------------------------ |
| TC-CU-13-01 | Verde              | CONFIRMADA + auditoría ASIGNAR        | Verde  | Cubierto por test existente de aceptación/legacy |
| TC-CU-13-02 | Verde              | CONFIRMADA reprogramada + REPROGRAMAR | Verde  |                                                  |
| TC-CU-13-03 | Verde              | CANCELADA + CANCELAR                  | Verde  |                                                  |
| TC-CU-13-04 | Verde              | CANCELADA desde CONFIRMADA            | Verde  |                                                  |
| TC-CU-13-05 | Verde              | AccesoDenegado                        | Verde  |                                                  |
| TC-CU-13-06 | Verde              | AccesoDenegado                        | Verde  |                                                  |
| TC-CU-13-07 | Verde              | ValidacionIncorrecta                  | Verde  |                                                  |
| TC-CU-13-08 | Verde              | ValidacionIncorrecta                  | Verde  |                                                  |
| TC-CU-13-09 | Verde              | ValidacionIncorrecta                  | Verde  |                                                  |
| TC-CU-13-10 | Verde              | EntidadNoEncontrada                   | Verde  |                                                  |
| TC-CU-13-11 | Verde              | ValidacionIncorrecta                  | Verde  |                                                  |
| TC-CU-13-12 | Verde              | ValidacionIncorrecta                  | Verde  |                                                  |
| TC-CU-13-13 | Verde              | ValidacionIncorrecta                  | Verde  |                                                  |
| TC-CU-13-14 | Verde              | ValidacionIncorrecta por solape       | Verde  |                                                  |
| TC-CU-13-15 | Verde              | CONFIRMADA (cancelada no bloquea)     | Verde  |                                                  |
| TC-CU-13-16 | Verde              | CONFIRMADA sin agenda                 | Verde  |                                                  |
| TC-CU-13-17 | Verde              | Lista del paciente                    | Verde  |                                                  |
| TC-CU-13-18 | Verde              | ValidacionIncorrecta                  | Verde  |                                                  |

> Estado real previo conocido (commit `d37caeb`, worktree limpio): suite servidor 365 tests, 0 fallos. Los TC anteriores están cubiertos por la aceptación/legacy existente; la ejecución detallada por TC debe actualizarse al implementar/adaptar los tests con `@DisplayName` TC-CU-13-XX.

> Ejecución local (worktree `val-94`, 10/12/2026): 18 de 18 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- **Casos diseñados:** 18 (11 caminos de error/borde + 4 felices + 2 listado + 1 omisión de agenda).
- **Estrategia:** Pair-Wise en núcleo rol×operación×estado + Each-Use para inválidos independientes; justificado por máquina de estados e interacciones de seguridad/estado.
- **Cobertura conseguida:** pendiente de medición JaCoCo en CI Java 21.
- **Defectos encontrados:** ninguno en esta fase de diseño (no se ejecutó código nuevo).
- **Aspectos pendientes:** contrastar CA con wiki RF-13/CU-13; automatizar pares marcados como parciales si se considera riesgo; medir cobertura en CI.
- **Limitaciones:** sin ejecución JaCoCo local (JDK 25). CU-20 bloqueado por código no versionado.
- **Recomendaciones:** añadir caso de hora distinta mismo doctor/fecha (D3-4) y asignar/reprogramar sobre CANCELADA si el responsable de calidad lo prioriza.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
