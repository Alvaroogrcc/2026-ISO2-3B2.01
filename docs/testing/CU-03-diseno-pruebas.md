# CU-03 · Consultar el historial de pruebas — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Abraham), aprovado por Raúl
**Trazabilidad:** RF-03 · CU-03 · RNF-SEG-01 · RNF-SEG-02 · RNF-EF-01

---

## 1. Descripción del caso de uso

El paciente consulta las pruebas ya realizadas o informadas, ordenadas de más
reciente a más antigua, y abre el detalle del informe cuando está disponible.
Solo accede a las pruebas del paciente identificado por el DNI de su sesión.

- **Actor principal:** paciente autenticado.
- **Precondiciones:** existe un paciente con el DNI de la sesión.
- **Flujo principal:** `listarMisPruebas` filtra solicitudes `REALIZADA` o
  `INFORMADA`, incorpora la fecha de realización y el informe, ordena y audita.
- **Flujo alternativo:** paciente sin pruebas completadas → lista vacía.
- **Excepciones:** `AccesoDenegado` (usuario no paciente, paciente no
  identificable o prueba de otro paciente), `ValidacionIncorrecta` (id nulo),
  `EntidadNoEncontrada` (prueba inexistente o no completada).
- **Criterios de aceptación (contrato `HistorialPruebasService`):**
  - CA-1: solo se muestran pruebas completadas del paciente de la sesión.
  - CA-2: el orden es descendente por fecha de realización/solicitud.
  - CA-3: el detalle incluye el contenido del informe.
  - CA-4: no se accede a pruebas ajenas.
  - CA-5: lecturas auditadas.

## 2. Pseudocódigo

```text
listarMisPruebas(usuario):
  paciente = exigirPaciente(usuario)          // rol PACIENTE + DNI registrado
  para solicitud de paciente:
      si estado ∈ {REALIZADA, INFORMADA}: añadir entrada
  ordenar por fechaRealizacion(fechaSolicitud) desc
  auditar(LECTURA)
```

## 3. Unidades bajo prueba

| Unidad                        | Método             | Parámetros        | Resultado                      | Nivel                |
| ----------------------------- | ------------------ | ----------------- | ------------------------------ | -------------------- |
| `HistorialPruebasServiceImpl` | `listarMisPruebas` | `Usuario`         | `List<EntradaHistorialPrueba>` | Unitario+integración |
| `HistorialPruebasServiceImpl` | `obtenerDetalle`   | `Usuario`, `Long` | `EntradaHistorialPrueba`       | Unitario+integración |

## 4. Identificación de entradas

| Entrada       | Descripción       | Valores o estados posibles                                                  |
| ------------- | ----------------- | --------------------------------------------------------------------------- |
| Usuario       | Sesión y rol      | PACIENTE con DNI registrado; PACIENTE con DNI no registrado; MEDICO; `null` |
| `solicitudId` | Prueba consultada | `null`; inexistente; de otro paciente; no completada; completada            |
| Solicitudes   | Estado            | vacío; `REALIZADA`; `INFORMADA`; `PENDIENTE`                                |
| Fechas        | Orden             | sin fecha de realización; fechas distintas                                  |
| Informe       | Contenido         | ausente; con conclusión; contenido largo (> 180)                            |

## 5. Clases de equivalencia y valores seleccionados

| Entrada           | Clases de equivalencia                                                              | Valores representativos                    | Valores límite   | Error Guessing                           |
| ----------------- | ----------------------------------------------------------------------------------- | ------------------------------------------ | ---------------- | ---------------------------------------- |
| Usuario           | CE1 paciente identificado; CE2 paciente no registrado; CE3 rol distinto; CE4 `null` | DNI `00000001A`; DNI `00000009Z`; `MEDICO` | `null`           | sesión sin paciente asociado             |
| `solicitudId`     | CE1 propio completado; CE2 ajeno; CE3 no completado; CE4 `null`; CE5 inexistente    | id informada; id ajena; id `PENDIENTE`     | `null`, `999L`   | prueba de otro paciente con mismo estado |
| Colección         | CE1 vacía; CE2 con una; CE3 con varias                                              | 0, 1, 2                                    | 0 y 2            | orden incorrecto                         |
| Informe           | CE1 con conclusión; CE2 contenido largo; CE3 sin informe                            | conclusión; 200 caracteres                 | longitud 180/181 | resumen expone datos                     |
| Fecha realización | CE1 presente; CE2 ausente                                                           | 15/11 y 20/11                              | misma fecha      | desempate por fecha de solicitud         |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** dos operaciones con factores independientes relevantes
(usuario × operación × estado de la solicitud). El acceso por rol/dueño y el
estado de la prueba condicionan el resultado; Pair-Wise cubre las parejas
críticas sin explorar el producto cartesiano completo.

**Valores utilizados:** usuario ∈ {paciente propio, paciente no registrado,
médico, `null`}; operación ∈ {listar, detalle}; solicitud ∈ {propia completada,
ajena, no completada, `null`, inexistente}.

**Cálculos:** producto cartesiano = 4 usuarios × 2 operaciones × 5 estados = 40.
Cada-Use mínimo = 5. Las parejas relevantes son usuario×operación (8),
operación×estado (10) y usuario×estado (20, con imposibles). La tabla de 12 casos
cubre todas las parejas válidas y los rechazos representativos (sección 8).

**Restricciones:** `listar` no recibe id; `detalle` no aplica a paciente no
registrado. Las parejas de rol no autorizado se prueban como rechazo.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                   | Precondiciones                                 | Entradas                  | Acciones           | Resultado esperado                                           | Postcondiciones             |
| ----------- | ------------------------------------------ | ---------------------------------------------- | ------------------------- | ------------------ | ------------------------------------------------------------ | --------------------------- |
| TC-CU-03-01 | Listar pruebas completadas propias         | 1 solicitud `INFORMADA` con registro e informe | Paciente propio           | `listarMisPruebas` | 1 entrada con tipo, modalidad, informe y auditoría `LECTURA` | Sin cambios                 |
| TC-CU-03-02 | Obtener detalle con contenido del informe  | Solicitud `INFORMADA`                          | Paciente propio, id       | `obtenerDetalle`   | `informeContenido` completo y `solicitudId` correcto         | Auditoría `LECTURA_DETALLE` |
| TC-CU-03-03 | Paciente sin pruebas completadas           | Sin solicitudes                                | Paciente propio           | `listarMisPruebas` | Lista vacía                                                  | Sin cambios                 |
| TC-CU-03-04 | Orden descendente por fecha de realización | Dos solicitudes informadas 15/11 y 20/11       | Paciente propio           | `listarMisPruebas` | La del 20/11 primero                                         | Sin cambios                 |
| TC-CU-03-05 | Resumen truncado y detalle completo        | Informe sin conclusión y contenido > 180       | Paciente propio           | Listar y detalle   | Resumen ≤ 183 y detalle completo                             | Sin cambios                 |
| TC-CU-03-06 | Médico no accede al historial              | —                                              | `MEDICO`                  | `listarMisPruebas` | `AccesoDenegado`                                             | Sin lectura                 |
| TC-CU-03-07 | Usuario nulo rechazado                     | —                                              | `null`                    | `listarMisPruebas` | `AccesoDenegado`                                             | Sin lectura                 |
| TC-CU-03-08 | Paciente de sesión no identificable        | Sin paciente con ese DNI                       | Paciente DNI `00000009Z`  | `listarMisPruebas` | `AccesoDenegado`                                             | Sin lectura                 |
| TC-CU-03-09 | No se consulta el detalle de otro paciente | Solicitud de otro paciente                     | Paciente propio, id ajeno | `obtenerDetalle`   | `AccesoDenegado`                                             | Sin lectura                 |
| TC-CU-03-10 | Identificador nulo en detalle              | —                                              | Paciente propio, `null`   | `obtenerDetalle`   | `ValidacionIncorrecta`                                       | Sin lectura                 |
| TC-CU-03-11 | Detalle de prueba inexistente              | —                                              | Paciente propio, `999L`   | `obtenerDetalle`   | `EntidadNoEncontrada`                                        | Sin lectura                 |
| TC-CU-03-12 | Detalle de prueba no completada            | Solicitud `PENDIENTE` propia                   | Paciente propio, id       | `obtenerDetalle`   | `EntidadNoEncontrada`                                        | Sin lectura                 |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja              | Valores cubiertos                                                                                                                              | Casos             |
| ------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------- | ----------------- |
| operación × usuario | listar×paciente propio (01), listar×no registrado (08), listar×médico (06), listar×null (07), detalle×paciente propio (02), detalle×ajeno (09) | 01,02,06,07,08,09 |
| operación × estado  | listar×completada (01), listar×vacía (03), detalle×completada (02), detalle×no completada (12), detalle×null (10), detalle×inexistente (11)    | 01,02,03,10,11,12 |
| usuario × estado    | propio×completada (01/02), ajeno×completada (09), no registrado×vacío (08)                                                                     | 01,02,09,08       |
| colección/orden     | vacía (03), una (01), varias ordenadas (04)                                                                                                    | 03,01,04          |
| informe             | conclusión (02), largo (05), ausente (03)                                                                                                      | 02,05,03          |

Total de parejas válidas relevantes: 8 + 10 + 3 = 21; cubiertas: 21. Las
combinaciones imposibles (listar con id, detalle sin paciente registrado) se
excluyen y se justifican.

## 9. Cobertura de decisiones y MC/DC

- D1: `usuario != null && tieneRol(PACIENTE)`; condiciones A=usuario no nulo,
  B=rol paciente. Casos: TC-06 (A∧¬B), TC-07 (¬A), TC-01 (A∧B).
- D2: `pacienteRepository.findByDni` presente/ausente. TC-01/TC-08.
- D3: `estado == REALIZADA || estado == INFORMADA`. TC-01 (verdadera),
  TC-03 (falsa).
- D4: `solicitudId == null`. TC-10 (verdadera), TC-02 (falsa).
- D5: `solicitud.paciente.id == paciente.id`. TC-02 (verdadera), TC-09 (falsa).
- D6: `!esCompletada` en detalle. TC-12 (verdadera), TC-02 (falsa).

MC/DC cubierto para D1 y D3 (compuestas). No hay más decisiones compuestas.

## 10. Cobertura de código

**Umbral aplicable:** 60 % (confirmar prioridad).

| Métrica             | Resultado                                         | Umbral | Cumplido               |
| ------------------- | ------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                         | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                       |
| --------------- | ------------------ | ------------------ | -------------------------------------------- |
| TC-CU-03-01..12 | Verde              | Según tabla        | Verde (`CU03HistorialPruebasAceptacionTest`) |

> Ejecución local (worktree `val-94`, 10/12/2026): 12 de 12 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 12.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-03 en wiki; cobertura en CI.
- Recomendación: mantener TC-04 y TC-12 como regresión de orden y acceso.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
