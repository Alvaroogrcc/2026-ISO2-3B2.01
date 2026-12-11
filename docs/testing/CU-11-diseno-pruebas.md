# CU-11 · Estadísticas personales del médico — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Victor y Juan), aprovado por Raúl
**Trazabilidad:** RF-11 · CU-11 · RNF-SEG-01 · RNF-SEG-02

---

## 1. Descripción del caso de uso

El médico consulta sus estadísticas personales de un periodo: número de
solicitudes, tiempo medio de espera, uso de recursos por tipo de prueba y
adherencia de los pacientes al seguimiento.

- **Actor principal:** médico identificado.
- **Precondiciones:** el médico de la sesión está registrado con su DNI; periodo
  válido.
- **Flujo principal:** filtrar solicitudes y seguimientos por doctor y periodo,
  calcular métricas y auditar la consulta.
- **Flujo alternativo:** periodo sin datos → métricas a cero.
- **Excepciones:** `AccesoDenegado` (rol no médico o médico no identificable),
  `ValidacionIncorrecta` (periodo nulo o invertido).
- **Criterios de aceptación (contrato `EstadisticaMedicoService`):**
  - CA-1: solo el médico autenticado consulta sus estadísticas.
  - CA-2: el periodo filtra solicitudes y seguimientos.
  - CA-3: la espera media solo cuenta solicitudes con realización registrada.
  - CA-4: la adherencia se calcula sobre los seguimientos del médico.
  - CA-5: la consulta se audita.

## 2. Pseudocódigo

```text
obtenerEstadisticas(usuario, desde, hasta):
  doctor = exigirDoctor(usuario)          // rol MEDICO + DNI registrado
  validarPeriodo(desde, hasta)            // nulos o hasta < desde
  solicitudes = doctor y fecha ∈ [desde, hasta]
  usoRecursos = agrupar por tipo y recurso
  espera = media de dias(realizacion - solicitud) de solicitudes con registro
  seguimientos = del doctor por cita y fecha ∈ [desde, hasta]
  adherencia = PENDIENTE o REPROGRAMADO / total
  auditar(estadisticas/medico/id)
```

## 3. Unidades bajo prueba

| Unidad                         | Método                | Parámetros                          | Resultado            | Nivel                |
| ------------------------------ | --------------------- | ----------------------------------- | -------------------- | -------------------- |
| `EstadisticaMedicoServiceImpl` | `obtenerEstadisticas` | `Usuario`, `LocalDate`, `LocalDate` | `EstadisticasMedico` | Unitario+integración |

## 4. Identificación de entradas

| Entrada           | Descripción  | Valores o estados posibles                                                        |
| ----------------- | ------------ | --------------------------------------------------------------------------------- |
| Usuario           | Rol y sesión | MEDICO con DNI registrado; MEDICO no registrado; ADMINISTRATIVO; PACIENTE; `null` |
| `desde` / `hasta` | Periodo      | válido; `desde == hasta`; `desde > hasta`; `null`                                 |
| Solicitudes       | Datos        | dentro/fuera del periodo; con/sin registro de realización                         |
| Seguimientos      | Datos        | del médico/otro médico; dentro/fuera del periodo; estados                         |
| Tipo de prueba    | Recurso      | con nombre y sala; sin tipo                                                       |

## 5. Clases de equivalencia y valores seleccionados

| Entrada     | Clases de equivalencia                                      | Valores representativos | Valores límite      | Error Guessing               |
| ----------- | ----------------------------------------------------------- | ----------------------- | ------------------- | ---------------------------- |
| Usuario     | CE1 médico identificado; CE2 otro rol; CE3 `null`           | médico, administrativo  | `null`              | médico con DNI no registrado |
| Periodo     | CE1 válido; CE2 igual; CE3 invertido; CE4 `null`            | 01–30/11                | `desde == hasta`    | hasta < desde                |
| Solicitud   | CE1 dentro con registro; CE2 dentro sin registro; CE3 fuera | 01/11 y 10/11           | borde desde y hasta | solicitud en el límite       |
| Seguimiento | CE1 del médico; CE2 de otro; CE3 fuera                      | 15/11                   | borde               | cita sin seguimiento         |
| Recurso     | CE1 con sala; CE2 sin tipo                                  | TAC/Sala TAC            | —                   | tipo nulo                    |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Each-Use.

**Justificación:** una única operación con parámetros relativamente
independientes (rol, periodo, datos). No existen reglas condicionadas por la
combinación de varios parámetros; Each-Use garantiza que cada valor seleccionado
aparezca al menos una vez con el mínimo número de casos.

**Valores utilizados:** rol ∈ {médico identificado, administrativo, médico no
registrado, `null`}; periodo ∈ {válido, igual, invertido, `null`}; datos ∈ {con
datos, sin datos, fuera del periodo, sin registro, seguimiento ajeno}.

**Cálculos:** el conjunto de valores más largo tiene 5 elementos; mínimo teórico
= 5 casos. Se generan 12 casos para cubrir además cada clase inválida por
separado (Each-Use no exige producto cartesiano).

**Restricciones:** los casos inválidos se prueban con un único valor inválido.
**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                      | Precondiciones                            | Entradas               | Acciones              | Resultado esperado                                                       | Postcondiciones |
| ----------- | --------------------------------------------- | ----------------------------------------- | ---------------------- | --------------------- | ------------------------------------------------------------------------ | --------------- |
| TC-CU-11-01 | Calcular todas las métricas del periodo       | 2 solicitudes, 1 registro, 2 seguimientos | Médico, 01–30/11       | `obtenerEstadisticas` | 2 solicitudes, espera 5, uso TAC (2, 40 min), adherencia 50 %; auditoría | Sin cambios     |
| TC-CU-11-02 | Periodo sin datos devuelve métricas a cero    | Sin datos en periodo                      | Médico, 01–30/11       | `obtenerEstadisticas` | 0 solicitudes, 0 espera, 0 seguimientos, 0 %                             | Sin cambios     |
| TC-CU-11-03 | Solicitudes fuera del periodo se excluyen     | Solicitud de octubre                      | Médico, 01–30/11       | `obtenerEstadisticas` | 0 solicitudes                                                            | Sin cambios     |
| TC-CU-11-04 | Periodo de un solo día incluye el borde       | Solicitud el 01/11                        | Médico, 01/11–01/11    | `obtenerEstadisticas` | 1 solicitud                                                              | Sin cambios     |
| TC-CU-11-05 | El administrativo no consulta estadísticas    | —                                         | Administrativo         | `obtenerEstadisticas` | `AccesoDenegado`                                                         | Sin lectura     |
| TC-CU-11-06 | Médico no identificable                       | DNI no registrado                         | Médico DNI `99999999X` | `obtenerEstadisticas` | `AccesoDenegado`                                                         | Sin lectura     |
| TC-CU-11-07 | Usuario nulo rechazado                        | —                                         | `null`                 | `obtenerEstadisticas` | `AccesoDenegado`                                                         | Sin lectura     |
| TC-CU-11-08 | Fecha desde nula                              | —                                         | Médico, `null`, hasta  | `obtenerEstadisticas` | `ValidacionIncorrecta`                                                   | Sin lectura     |
| TC-CU-11-09 | Fecha hasta nula                              | —                                         | Médico, desde, `null`  | `obtenerEstadisticas` | `ValidacionIncorrecta`                                                   | Sin lectura     |
| TC-CU-11-10 | Periodo invertido                             | —                                         | Médico, hasta, desde   | `obtenerEstadisticas` | `ValidacionIncorrecta`                                                   | Sin lectura     |
| TC-CU-11-11 | Solicitud sin registro no cuenta en la espera | Solicitud sin realización                 | Médico, 01–30/11       | `obtenerEstadisticas` | `solicitudesConEspera` 0                                                 | Sin cambios     |
| TC-CU-11-12 | Seguimientos de otro médico se excluyen       | Seguimiento con cita de otro doctor       | Médico, 01–30/11       | `obtenerEstadisticas` | 0 seguimientos                                                           | Sin cambios     |

## 8. Verificación de Each-Use

| Entrada | Valor seleccionado   | Caso(s)                | Cubierto |
| ------- | -------------------- | ---------------------- | -------- |
| Rol     | Médico identificado  | 01, 02, 03, 04, 11, 12 | Sí       |
| Rol     | Administrativo       | 05                     | Sí       |
| Rol     | Médico no registrado | 06                     | Sí       |
| Rol     | `null`               | 07                     | Sí       |
| Periodo | Válido               | 01, 02, 03, 11, 12     | Sí       |
| Periodo | Igual (un día)       | 04                     | Sí       |
| Periodo | Invertido            | 10                     | Sí       |
| Periodo | `null`               | 08, 09                 | Sí       |
| Datos   | Con datos            | 01                     | Sí       |
| Datos   | Sin datos            | 02                     | Sí       |
| Datos   | Fuera del periodo    | 03                     | Sí       |
| Datos   | Sin registro         | 11                     | Sí       |
| Datos   | Seguimiento ajeno    | 12                     | Sí       |

Todos los valores seleccionados aparecen al menos una vez.

## 9. Cobertura de decisiones y MC/DC

- D1: `usuario != null && tieneRol(MEDICO)`. TC-01 (A∧B), TC-05 (¬B), TC-07
  (¬A).
- D2: `desde == null || hasta == null || hasta.isBefore(desde)` (OR triple).
  TC-08 (primera V), TC-09 (segunda V), TC-10 (tercera V), TC-01 (todas F).
- D3: `fecha != null && fecha ∈ [desde, hasta]`. TC-01/03/04 (V/F).
- D4: `diasEspera != null`. TC-01 (V), TC-11 (F).
- D5: `estado PENDIENTE || REPROGRAMADO`. TC-01 (V y F).
- D6: `totalSeguimientos == 0`. TC-02 (V), TC-01 (F).

MC/DC cubierto para D1 y D2.

## 10. Cobertura de código

**Umbral aplicable:** 60 %.

| Métrica             | Resultado                                         | Umbral | Cumplido               |
| ------------------- | ------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                         | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                        |
| --------------- | ------------------ | ------------------ | --------------------------------------------- |
| TC-CU-11-01..12 | Verde              | Según tabla        | Verde (`CU11EstadisticaMedicoAceptacionTest`) |

> Ejecución local (worktree `val-94`, 10/12/2026): 12 de 12 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 12.
- Estrategia: Each-Use.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-11; medir cobertura en CI Java 21.
- Recomendación: mantener TC-01 como regresión del cálculo completo.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
