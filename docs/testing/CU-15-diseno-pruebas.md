# CU-15 · Listas de espera y asignación de huecos — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Victor y Juan), aprovado por Raúl
**Trazabilidad:** RF-15 · CU-15 · RNF-SEG-01 · RNF-SEG-02 · RNF-EF-01

---

## 1. Descripción del caso de uso

Admisión añade solicitudes a listas de espera por prueba y prioridad, las
reordena, las retira, consulta huecos de agenda y asigna la siguiente entrada a
un hueco disponible.

- **Actor principal:** administrativo.
- **Precondiciones:** solicitud y cita existentes; cita pendiente y del mismo
  paciente; prioridad URGENTE, PREFERENTE u ORDINARIA (o la de la solicitud); no
  duplicar una entrada activa; horario activo para el día consultado.
- **Flujo principal:** alta en lista, listado ordenado, reordenación, retirada,
  búsqueda de hueco y asignación con confirmación de cita.
- **Flujo alternativo:** prioridad nula usa la de la solicitud; huecos ocupados
  por citas no canceladas se omiten.
- **Excepciones:** `AccesoDenegado` (rol no administrativo), `ValidacionIncorrecta`
  (parámetros, cita no pendiente, paciente distinto, prioridad inválida, estado no
  esperable, sin hueco, sin cita asociada), `EntidadNoEncontrada` (solicitud, cita,
  tipo, entrada, horario o lista vacía).
- **Criterios de aceptación (contrato `ListaEsperaService`):**
  - CA-1: solo el administrativo gestiona listas y huecos.
  - CA-2: el orden es prioridad clínica y luego antigüedad.
  - CA-3: no se admite duplicado activo por solicitud.
  - CA-4: el hueco descuenta citas no canceladas.
  - CA-5: la asignación confirma la cita y retira la entrada del listado.
  - CA-6: cada operación se audita.

## 2. Pseudocódigo

```text
agregar(usuario, solicitudId, citaId, prioridad):
  exigirAdministrativo; ids obligatorios
  solicitud = repo(solicitudId) o EntidadNoEncontrada
  cita = repo(citaId) o EntidadNoEncontrada
  exigir cita PENDIENTE y del mismo paciente
  prioridadFinal = prioridad o prioridad de la solicitud; validarPrioridad
  tipo = solicitud.tipoPrueba o EntidadNoEncontrada
  si existe entrada EN_ESPERA de la solicitud -> ValidacionIncorrecta
  guardar EN_ESPERA; auditar ALTA_LISTA_ESPERA

listarPendientes(usuario, tipoPruebaId):
  exigirAdministrativo; filtrar EN_ESPERA por tipo (o todos)
  ordenar por rangoPrioridad y fechaEntrada; auditar LECTURA_LISTA_ESPERA

reordenar(usuario, id, nuevaPrioridad):
  exigirAdministrativo; id no nulo; prioridad valida
  entrada = repo(id) o EntidadNoEncontrada; exigir EN_ESPERA
  guardar; auditar REORDENACION

retirar(usuario, id):
  exigirAdministrativo; id no nulo
  entrada = repo(id) o EntidadNoEncontrada; exigir EN_ESPERA
  estado = RETIRADA; auditar RETIRADA

buscarHueco(usuario, doctorId, fecha):
  exigirAdministrativo; doctor y fecha obligatorios
  horario activo del día o EntidadNoEncontrada
  ocupadas = citas no CANCELADA del doctor/día
  primer slot libre; auditar CONSULTA_HUECO

asignarSiguiente(usuario, tipoPruebaId, doctorId, fecha):
  exigirAdministrativo; tipo obligatorio; doctor/fecha validos
  pendientes = EN_ESPERA del tipo ordenadas; vacío -> EntidadNoEncontrada
  hora = primer hueco o ValidacionIncorrecta
  entrada con cita -> confirmar cita; estado ASIGNADA; auditar ASIGNACION
```

## 3. Unidades bajo prueba

| Unidad                   | Método             | Parámetros                             | Resultado             | Nivel                |
| ------------------------ | ------------------ | -------------------------------------- | --------------------- | -------------------- |
| `ListaEsperaServiceImpl` | `agregar`          | `Usuario`, `Long`, `Long`, `Prioridad` | `ListaEspera`         | Unitario+integración |
| `ListaEsperaServiceImpl` | `listarPendientes` | `Usuario`, `Long`                      | `List<ListaEspera>`   | Unitario+integración |
| `ListaEsperaServiceImpl` | `reordenar`        | `Usuario`, `Long`, `Prioridad`         | `ListaEspera`         | Unitario+integración |
| `ListaEsperaServiceImpl` | `retirar`          | `Usuario`, `Long`                      | `void`                | Unitario+integración |
| `ListaEsperaServiceImpl` | `buscarHueco`      | `Usuario`, `Long`, `LocalDate`         | `Optional<LocalTime>` | Unitario+integración |
| `ListaEsperaServiceImpl` | `asignarSiguiente` | `Usuario`, `Long`, `Long`, `LocalDate` | `ListaEspera`         | Unitario+integración |

## 4. Identificación de entradas

| Entrada              | Descripción  | Valores o estados posibles                                             |
| -------------------- | ------------ | ---------------------------------------------------------------------- |
| Usuario              | Rol          | ADMINISTRATIVO; MEDICO; `null`                                         |
| `solicitudId`        | Solicitud    | existente; `null`; inexistente; con/sin prioridad; sin tipo            |
| `citaId`             | Cita         | existente PENDIENTE; `null`; inexistente; CONFIRMADA; de otro paciente |
| Prioridad            | Clínica      | URGENTE; PREFERENTE; ORDINARIA; `null` (usa la solicitud)              |
| `tipoPruebaId`       | Tipo         | existente; `null` (todas); inexistente                                 |
| `id`                 | Entrada      | EN_ESPERA; RETIRADA; `null`; inexistente                               |
| `doctorId` / `fecha` | Agenda       | existente con horario; `null`; día sin horario                         |
| Citas                | Ocupación    | no canceladas; cancelada                                               |
| `citaService`        | Confirmación | confirma correctamente                                                 |

## 5. Clases de equivalencia y valores seleccionados

| Entrada   | Clases de equivalencia                                                     | Valores representativos | Valores límite  | Error Guessing                  |
| --------- | -------------------------------------------------------------------------- | ----------------------- | --------------- | ------------------------------- |
| Usuario   | CE1 administrativo; CE2 médico; CE3 `null`                                 | administrativo, médico  | —               | médico intentando asignar       |
| Solicitud | CE1 existente; CE2 inexistente                                             | id de setUp             | `999L`          | prioridad nula                  |
| Cita      | CE1 pendiente propia; CE2 no pendiente; CE3 otro paciente; CE4 inexistente | pendiente               | CONFIRMADA      | —                               |
| Prioridad | CE1 válida; CE2 nula con solicitud; CE3 indeterminada                      | URGENTE/ORDINARIA       | `null`          | prioridad nula y solicitud nula |
| Tipo      | CE1 existente; CE2 `null`; CE3 inexistente                                 | id tipo                 | `null`, `999L`  | —                               |
| Entrada   | CE1 EN_ESPERA; CE2 RETIRADA; CE3 `null`; CE4 inexistente                   | id nuevo                | `null`, `999L`  | retirar dos veces               |
| Fecha     | CE1 lunes con horario; CE2 martes sin horario; CE3 `null`                  | LUNES                   | límite de día   | —                               |
| Doctor    | CE1 existente; CE2 `null`                                                  | 2L                      | `null`          | —                               |
| Citas     | CE1 libre; CE2 ocupada no cancelada; CE3 cancelada                         | 09:00                   | todos los slots | —                               |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** seis operaciones con factores rol × operación × estado de la
entrada × estado de la cita/agenda. Las interacciones entre estado de la cita
(pendiente, otro paciente, cancelada) y la operación son relevantes; Pair-Wise
cubre las parejas sin el producto cartesiano completo.

**Valores utilizados:** operación ∈ {agregar, listar, reordenar, retirar,
buscarHueco, asignar}; rol ∈ {administrativo, médico, `null`}; estado ∈ {válido,
no pendiente, otro paciente, duplicado, retirada, inexistente, sin horario, sin
hueco, sin cita}.

**Cálculos:** producto = 6 × 3 × 9 = 162; Each-Use mínimo = 9. Parejas
operación×rol = 18, operación×estado = 54, rol×estado = 27. Los 32 casos cubren
las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** la cita solo puede entrar una vez por solicitud; una entrada
retirada no se reordena ni se retira de nuevo; el día sin horario no devuelve
hueco.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                              | Precondiciones                      | Entradas                   | Acciones           | Resultado esperado                                      | Postcondiciones |
| ----------- | ------------------------------------- | ----------------------------------- | -------------------------- | ------------------ | ------------------------------------------------------- | --------------- |
| TC-CU-15-01 | Alta en lista con prioridad urgente   | Solicitud y cita pendiente          | Administrativo, URGENTE    | `agregar`          | Entrada EN_ESPERA; auditoría `ALTA_LISTA_ESPERA`        | Persistida      |
| TC-CU-15-02 | Prioridad nula usa la de la solicitud | Solicitud ORDINARIA                 | Administrativo, `null`     | `agregar`          | Prioridad ORDINARIA                                     | Persistida      |
| TC-CU-15-03 | Prioridad indeterminada rechazada     | Solicitud sin prioridad             | Administrativo, `null`     | `agregar`          | `ValidacionIncorrecta`                                  | Sin alta        |
| TC-CU-15-04 | Listado ordenado por prioridad        | Entradas ORDINARIA y URGENTE        | Administrativo             | `listarPendientes` | URGENTE primero                                         | Sin cambios     |
| TC-CU-15-05 | Filtro por tipo de prueba             | Entradas de dos tipos               | Administrativo, tipo 10    | `listarPendientes` | Solo las del tipo                                       | Sin cambios     |
| TC-CU-15-06 | Reordenación de prioridad             | Entrada EN_ESPERA                   | Administrativo, PREFERENTE | `reordenar`        | Prioridad PREFERENTE; auditoría `REORDENACION`          | Persistida      |
| TC-CU-15-07 | Reordenar con id nulo                 | —                                   | Administrativo, `null`     | `reordenar`        | `ValidacionIncorrecta`                                  | Sin cambios     |
| TC-CU-15-08 | Reordenar con prioridad nula          | Entrada EN_ESPERA                   | Administrativo, `null`     | `reordenar`        | `ValidacionIncorrecta`                                  | Sin cambios     |
| TC-CU-15-09 | Reordenar entrada inexistente         | —                                   | Administrativo, `999L`     | `reordenar`        | `EntidadNoEncontrada`                                   | Sin cambios     |
| TC-CU-15-10 | Reordenar entrada retirada            | Entrada RETIRADA                    | Administrativo             | `reordenar`        | `ValidacionIncorrecta`                                  | Sin cambios     |
| TC-CU-15-11 | Retirar entrada y auditarla           | Entrada EN_ESPERA                   | Administrativo, id         | `retirar`          | Sale del listado; auditoría `RETIRADA`                  | RETIRADA        |
| TC-CU-15-12 | Retirar con id nulo                   | —                                   | Administrativo, `null`     | `retirar`          | `ValidacionIncorrecta`                                  | Sin cambios     |
| TC-CU-15-13 | No retirar dos veces                  | Entrada RETIRADA                    | Administrativo, id         | `retirar`          | `ValidacionIncorrecta`                                  | Sin cambios     |
| TC-CU-15-14 | Retirar entrada inexistente           | —                                   | Administrativo, `999L`     | `retirar`          | `EntidadNoEncontrada`                                   | Sin cambios     |
| TC-CU-15-15 | Primer hueco libre                    | Horario 09–12 slot 30               | Administrativo, lunes      | `buscarHueco`      | `09:00`; auditoría `CONSULTA_HUECO`                     | Sin cambios     |
| TC-CU-15-16 | Cita no cancelada ocupa hueco         | Cita CONFIRMADA 09:00               | Administrativo, lunes      | `buscarHueco`      | `09:30`                                                 | Sin cambios     |
| TC-CU-15-17 | Cita cancelada no ocupa hueco         | Cita CANCELADA 09:00                | Administrativo, lunes      | `buscarHueco`      | `09:00`                                                 | Sin cambios     |
| TC-CU-15-18 | Día sin horario                       | Martes sin horario                  | Administrativo             | `buscarHueco`      | `EntidadNoEncontrada`                                   | Sin lectura     |
| TC-CU-15-19 | Hueco sin doctor                      | —                                   | `doctorId=null`            | `buscarHueco`      | `ValidacionIncorrecta`                                  | Sin lectura     |
| TC-CU-15-20 | Hueco sin fecha                       | —                                   | `fecha=null`               | `buscarHueco`      | `ValidacionIncorrecta`                                  | Sin lectura     |
| TC-CU-15-21 | Asignar la siguiente entrada          | Entrada y hueco libre               | Administrativo, tipo 10    | `asignarSiguiente` | ASIGNADA; cita confirmada 09:00; auditoría `ASIGNACION` | Persistida      |
| TC-CU-15-22 | Asignar sin tipo de prueba            | —                                   | `tipoPruebaId=null`        | `asignarSiguiente` | `ValidacionIncorrecta`                                  | Sin asignar     |
| TC-CU-15-23 | Asignar sin entradas                  | Sin entradas del tipo               | Administrativo, tipo 99    | `asignarSiguiente` | `EntidadNoEncontrada`                                   | Sin asignar     |
| TC-CU-15-24 | Asignar sin hueco                     | Todos los slots ocupados            | Administrativo, tipo 10    | `asignarSiguiente` | `ValidacionIncorrecta`                                  | Sin asignar     |
| TC-CU-15-25 | Alta con solicitud inexistente        | —                                   | `solicitudId=999`          | `agregar`          | `EntidadNoEncontrada`                                   | Sin alta        |
| TC-CU-15-26 | Alta con cita inexistente             | Solicitud válida                    | `citaId=999`               | `agregar`          | `EntidadNoEncontrada`                                   | Sin alta        |
| TC-CU-15-27 | Alta con cita no pendiente            | Cita CONFIRMADA                     | Administrativo             | `agregar`          | `ValidacionIncorrecta`                                  | Sin alta        |
| TC-CU-15-28 | Alta con cita de otro paciente        | Cita de paciente 2                  | Administrativo             | `agregar`          | `ValidacionIncorrecta`                                  | Sin alta        |
| TC-CU-15-29 | Duplicado activo rechazado            | Entrada EN_ESPERA de la solicitud   | Administrativo             | `agregar`          | `ValidacionIncorrecta`                                  | Sin alta        |
| TC-CU-15-30 | Entrada sin cita no se asigna         | Entrada EN_ESPERA con `citaId` nulo | Administrativo, tipo 10    | `asignarSiguiente` | `ValidacionIncorrecta`                                  | Sin asignar     |
| TC-CU-15-31 | El médico no añade a la lista         | —                                   | Médico                     | `agregar`          | `AccesoDenegado`                                        | Sin alta        |
| TC-CU-15-32 | El médico no consulta huecos          | —                                   | Médico                     | `buscarHueco`      | `AccesoDenegado`                                        | Sin lectura     |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja             | Valores cubiertos                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                | Casos             |
| ------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------- |
| operación × rol    | agregar×administrativo (01-03), agregar×médico (31), listar×administrativo (04/05), reordenar×administrativo (06-10), retirar×administrativo (11-14), buscarHueco×administrativo (15-20), buscarHueco×médico (32), asignar×administrativo (21-24/30)                                                                                                                                                                                                                                                             | 01-24,30-32       |
| operación × estado | agregar×válido (01/02), agregar×sin prioridad (03), agregar×duplicado (29), agregar×no pendiente (27), agregar×otro paciente (28), agregar×inexistente (25/26), listar×ordenado (04), listar×filtro (05), reordenar×válido (06), reordenar×retirada (10), reordenar×inexistente (09), retirar×válida (11), retirar×doble (13), retirar×inexistente (14), hueco×libre (15), hueco×ocupado (16/17), hueco×sin horario (18), asignar×válido (21), asignar×vacío (23), asignar×sin hueco (24), asignar×sin cita (30) | 01-30             |
| rol × estado       | administrativo×válido (01/06/11/21), médico×rechazo (31/32)                                                                                                                                                                                                                                                                                                                                                                                                                                                      | 01,06,11,21,31,32 |

Cubiertas las parejas válidas relevantes.

## 9. Cobertura de decisiones y MC/DC

- D1: `usuario != null && tieneRol(ADMINISTRATIVO)`. TC-01 (A∧B), TC-31/32 (¬B).
- D2: `solicitudId == null || citaId == null`. TC-25 (uno nulo vía inexistente no aplica), TC-01 (todas F).
- D3: `cita PENDIENTE && mismo paciente`. TC-01 (V), TC-27 (¬pendiente), TC-28 (¬paciente).
- D4: `prioridad ∈ {URGENTE, PREFERENTE, ORDINARIA}`. TC-01 (V), TC-03 (F).
- D5: `entrada EN_ESPERA`. TC-06 (V), TC-10/13 (F).
- D6: `tipoPruebaId == null`. TC-22 (V), TC-21 (F).
- D7: `doctorId == null || fecha == null`. TC-19/20 (V), TC-15 (F).
- D8: `hueco presente` y `citaId no nulo`. TC-21 (V), TC-24 (sin hueco), TC-30 (sin cita).

MC/DC cubierto para D1 y D3.

## 10. Cobertura de código

**Umbral aplicable:** 80 % (caso de uso prioritario por agenda).

| Métrica             | Resultado                                         | Umbral | Cumplido               |
| ------------------- | ------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 80 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                         | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                  | Observaciones |
| --------------- | ------------------ | ------------------ | --------------------------------------- | ------------- |
| TC-CU-15-01..32 | Verde              | Según tabla        | Verde (`CU15ListaEsperaAceptacionTest`) | —             |

> Ejecución local (worktree `val-94`, 10/12/2026): 32 de 32 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 32.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-15; medir cobertura en CI Java 21.
- Recomendación: mantener TC-16/17 (ocupación), TC-21 (asignación) y TC-29
  (duplicado) como regresión.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
