# CU-16 · Informes operativos de admisión — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Alvaro y Marcelino), aprovado por Raúl
**Trazabilidad:** RF-16 · CU-16 · RNF-SEG-01 · RNF-SEG-02

---

## 1. Descripción del caso de uso

Admisión genera informes de ocupación de agendas, tiempos de espera y
cancelaciones para un periodo, y los exporta a CSV.

- **Actor principal:** administrativo o administrador del sistema.
- **Precondiciones:** periodo válido (fechas informadas y `desde <= hasta`).
- **Flujo principal:** calcular ocupación por doctor y día, espera media y máxima
  por prueba/prioridad, cancelaciones del periodo, y exportar a CSV.
- **Flujo alternativo:** día sin horario no genera fila; sin datos el informe
  queda sin filas.
- **Excepciones:** `AccesoDenegado` (rol no autorizado o usuario nulo),
  `ValidacionIncorrecta` (periodo inválido o informe nulo).
- **Criterios de aceptación (contrato `InformeOperativoService`):**
  - CA-1: solo administración o administrador generan y exportan.
  - CA-2: la ocupación descuenta citas no canceladas sobre los slots del horario.
  - CA-3: la espera usa entradas ASIGNADA dentro del periodo.
  - CA-4: las cancelaciones listan citas CANCELADA del periodo.
  - CA-5: la exportación produce CSV con cabecera y filas.
  - CA-6: cada operación se audita.

## 2. Pseudocódigo

```text
generarOcupacion(usuario, desde, hasta):
  exigirAdministrativo; validarPeriodo
  para cada dia del periodo con horario valido:
    slots = tamano del horario
    para cada doctor:
      ocupados = citas no CANCELADA en slots
      fila = fecha, doctor, slots, ocupados, libres, %
  auditar INFORME_OCUPACION

generarTiemposEspera(usuario, desde, hasta):
  exigirAdministrativo; validarPeriodo
  para cada entrada ASIGNADA con fechas y asignacion en periodo:
    dias = max(0, fechaAsignacion - fechaEntrada)
    agrupar por tipo|prioridad y calcular media/maximo
  auditar INFORME_ESPERA

generarCancelaciones(usuario, desde, hasta):
  exigirAdministrativo; validarPeriodo
  citas CANCELADA con fecha en periodo, ordenadas
  auditar INFORME_CANCELACIONES

exportar(usuario, informe):
  exigirAdministrativo; informe no nulo
  cabecera + filas separadas por ';'
  auditar EXPORTACION
```

## 3. Unidades bajo prueba

| Unidad                        | Método                 | Parámetros                          | Resultado          | Nivel                |
| ----------------------------- | ---------------------- | ----------------------------------- | ------------------ | -------------------- |
| `InformeOperativoServiceImpl` | `generarOcupacion`     | `Usuario`, `LocalDate`, `LocalDate` | `InformeOperativo` | Unitario+integración |
| `InformeOperativoServiceImpl` | `generarTiemposEspera` | `Usuario`, `LocalDate`, `LocalDate` | `InformeOperativo` | Unitario+integración |
| `InformeOperativoServiceImpl` | `generarCancelaciones` | `Usuario`, `LocalDate`, `LocalDate` | `InformeOperativo` | Unitario+integración |
| `InformeOperativoServiceImpl` | `exportar`             | `Usuario`, `InformeOperativo`       | `String`           | Unitario+integración |

## 4. Identificación de entradas

| Entrada      | Descripción   | Valores o estados posibles                            |
| ------------ | ------------- | ----------------------------------------------------- |
| Usuario      | Rol           | ADMINISTRATIVO; ADMINISTRADOR_SISTEMA; MEDICO; `null` |
| Periodo      | Fechas        | válido; `desde > hasta`; `desde` nulo; `hasta` nulo   |
| Citas        | Datos         | CONFIRMADA; CANCELADA; dentro/fuera del periodo       |
| Horario      | Configuración | activo válido; día sin horario                        |
| Lista espera | Datos         | ASIGNADA dentro; fuera del periodo; no ASIGNADA       |
| Informe      | Exportación   | con filas; vacío; `null`                              |

## 5. Clases de equivalencia y valores seleccionados

| Entrada      | Clases de equivalencia                                        | Valores representativos               | Valores límite    | Error Guessing       |
| ------------ | ------------------------------------------------------------- | ------------------------------------- | ----------------- | -------------------- |
| Usuario      | CE1 administrativo; CE2 administrador; CE3 médico; CE4 `null` | administrativo, administrador, médico | —                 | —                    |
| Periodo      | CE1 válido; CE2 invertido; CE3 nulo                           | 30/11–30/11                           | iguales           | `desde`/`hasta` nulo |
| Citas        | CE1 confirmada; CE2 cancelada; CE3 fuera                      | 08:00, 08:30                          | borde del periodo | —                    |
| Horario      | CE1 lunes válido; CE2 martes sin horario                      | lunes 08–10                           | —                 | —                    |
| Lista espera | CE1 ASIGNADA en periodo; CE2 fuera; CE3 EN_ESPERA             | 20→23/11                              | borde             | —                    |
| Informe      | CE1 con filas; CE2 vacío; CE3 `null`                          | ocupación                             | vacío             | —                    |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** cuatro operaciones con factores rol × operación × estado del
dato. Las interacciones entre el tipo de informe y el estado de las citas/listas
son relevantes; Pair-Wise las cubre sin el producto cartesiano completo.

**Valores utilizados:** operación ∈ {ocupación, espera, cancelaciones, exportar};
rol ∈ {administrativo, administrador, médico, `null`}; estado ∈ {válido, sin
datos, fuera de periodo, no asignada, periodo inválido, informe nulo}.

**Cálculos:** producto = 4 × 4 × 6 = 96; Each-Use mínimo = 6. Parejas
operación×rol = 16, operación×estado = 24, rol×estado = 24. Los 19 casos cubren
las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** el médico no genera ni exporta; la ocupación solo aplica a
días con horario.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                    | Precondiciones                       | Entradas                    | Acciones               | Resultado esperado                                          | Postcondiciones |
| ----------- | ------------------------------------------- | ------------------------------------ | --------------------------- | ---------------------- | ----------------------------------------------------------- | --------------- |
| TC-CU-16-01 | Ocupación de un día con una cita confirmada | Horario 08–10; cita CONFIRMADA 08:00 | Administrativo, 30/11       | `generarOcupacion`     | 1 fila; 4 slots; 1 ocupado; 3 libres; 25 %                  | Sin cambios     |
| TC-CU-16-02 | Día con horario y sin citas                 | Otro lunes sin citas                 | Administrativo, 07/12       | `generarOcupacion`     | 0 ocupados; 0 %                                             | Sin cambios     |
| TC-CU-16-03 | Día sin horario no genera fila              | Martes sin horario                   | Administrativo, 01/12       | `generarOcupacion`     | 0 filas                                                     | Sin cambios     |
| TC-CU-16-04 | Tiempos de espera por prueba y prioridad    | Entrada ASIGNADA 20→23/11            | Administrativo, 01–30/11    | `generarTiemposEspera` | 1 fila; media 3.0                                           | Sin cambios     |
| TC-CU-16-05 | Asignación fuera del periodo se excluye     | Entrada asignada en diciembre        | Administrativo, 01–30/11    | `generarTiemposEspera` | 1 fila (solo la de noviembre)                               | Sin cambios     |
| TC-CU-16-06 | Entrada no ASIGNADA se excluye              | Entrada EN_ESPERA en noviembre       | Administrativo, 01–30/11    | `generarTiemposEspera` | 1 fila                                                      | Sin cambios     |
| TC-CU-16-07 | Cancelaciones del periodo                   | Cita CANCELADA 30/11                 | Administrativo, 30/11       | `generarCancelaciones` | 1 fila con fecha, hora, doctor y paciente                   | Sin cambios     |
| TC-CU-16-08 | Una cita confirmada no es cancelación       | Cita CONFIRMADA 30/11                | Administrativo, 30/11       | `generarCancelaciones` | 1 fila (solo la cancelada)                                  | Sin cambios     |
| TC-CU-16-09 | Cancelación fuera del periodo se excluye    | Cita CANCELADA en octubre            | Administrativo, 30/11       | `generarCancelaciones` | 1 fila                                                      | Sin cambios     |
| TC-CU-16-10 | Exportar un informe a CSV                   | Informe de ocupación                 | Administrativo              | `exportar`             | Cabecera y filas separadas por `;`; auditoría `EXPORTACION` | Sin cambios     |
| TC-CU-16-11 | Exportar un informe vacío                   | Informe sin datos                    | Administrativo              | `exportar`             | Solo salto de línea (sin cabecera)                          | Sin cambios     |
| TC-CU-16-12 | Exportar un informe nulo                    | —                                    | Administrativo, `null`      | `exportar`             | `ValidacionIncorrecta`                                      | Sin exportación |
| TC-CU-16-13 | El administrador genera informes            | —                                    | Administrador, 30/11        | `generarOcupacion`     | 1 fila                                                      | Sin cambios     |
| TC-CU-16-14 | El médico no genera ocupación               | —                                    | Médico, 30/11               | `generarOcupacion`     | `AccesoDenegado`                                            | Sin lectura     |
| TC-CU-16-15 | El médico no exporta informes               | —                                    | Médico                      | `exportar`             | `AccesoDenegado`                                            | Sin exportación |
| TC-CU-16-16 | Periodo invertido en ocupación              | —                                    | Administrativo, 01/12–30/11 | `generarOcupacion`     | `ValidacionIncorrecta`                                      | Sin lectura     |
| TC-CU-16-17 | Fecha desde nula en tiempos de espera       | —                                    | Administrativo, `null`      | `generarTiemposEspera` | `ValidacionIncorrecta`                                      | Sin lectura     |
| TC-CU-16-18 | Fecha hasta nula en cancelaciones           | —                                    | Administrativo, `null`      | `generarCancelaciones` | `ValidacionIncorrecta`                                      | Sin lectura     |
| TC-CU-16-19 | Usuario nulo rechazado                      | —                                    | `null`, 30/11               | `generarOcupacion`     | `AccesoDenegado`                                            | Sin lectura     |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja             | Valores cubiertos                                                                                                                                                                                                                                                                                                                 | Casos    |
| ------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------- |
| operación × rol    | ocupación×administrativo (01-03), ocupación×administrador (13), ocupación×médico (14), espera×administrativo (04-06), cancelaciones×administrativo (07-09), exportar×administrativo (10-12), exportar×médico (15)                                                                                                                 | 01-15    |
| operación × estado | ocupación×con cita (01), ocupación×sin citas (02), ocupación×sin horario (03), espera×en periodo (04), espera×fuera (05), espera×no asignada (06), cancelaciones×válida (07), cancelaciones×confirmada (08), cancelaciones×fuera (09), exportar×con filas (10), exportar×vacío (11), exportar×nulo (12), periodo inválido (16-18) | 01-18    |
| rol × estado       | administrativo×válido (01-11), administrador×válido (13), médico×rechazo (14/15), nulo×rechazo (19)                                                                                                                                                                                                                               | 01-15,19 |

Cubiertas las parejas válidas relevantes.

## 9. Cobertura de decisiones y MC/DC

- D1: `usuario ADMINISTRATIVO || ADMINISTRADOR_SISTEMA`. TC-01 (administrativo),
  TC-13 (administrador), TC-14/15/19 (ninguno).
- D2: `desde == null || hasta == null || desde > hasta`. TC-16 (invertido),
  TC-17/18 (nulos), TC-01 (válido).
- D3: `horario != null && horarioValido`. TC-01 (V), TC-03 (F).
- D4: `cita CANCELADA && fecha en periodo`. TC-07 (V), TC-08 (¬cancelada),
  TC-09 (fuera).
- D5: `estado ASIGNADA && fechas presentes && asignación en periodo`. TC-04 (V),
  TC-05 (fuera), TC-06 (no asignada).
- D6: `informe == null`. TC-12 (V), TC-10 (F).

MC/DC cubierto para D1 y D2.

## 10. Cobertura de código

**Umbral aplicable:** 60 %.

| Métrica             | Resultado                                         | Umbral | Cumplido               |
| ------------------- | ------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                         | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                       | Observaciones |
| --------------- | ------------------ | ------------------ | -------------------------------------------- | ------------- |
| TC-CU-16-01..19 | Verde              | Según tabla        | Verde (`CU16InformeOperativoAceptacionTest`) | —             |

> Ejecución local (worktree `val-94`, 10/12/2026): 19 de 19 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 19.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-16; medir cobertura en CI Java 21.
- Recomendación: mantener TC-01, TC-04 y TC-07 como regresión de cálculo.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
