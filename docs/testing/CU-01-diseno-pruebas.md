# CU-01 · Consultar citas del paciente — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 09/12/2026
**Autoría:** Revidado en Teams por el grupo (Abraham), aprovado por Raúl
**Trazabilidad:** RF-01 · CU-01 · RNF-FUN-01 · RNF-SEG-01

---

## 1. Descripción del caso de uso

Consulta de las citas asociadas a un paciente.

- **Actor principal:** Usuario autorizado a consultar (el servicio actual recibe la consulta por id de paciente; el control de acceso se aplica en operaciones de gestión).
- **Objetivo:** Obtener la lista de citas de un paciente.
- **Precondiciones:** Existen citas persistidas en el repositorio.
- **Flujo principal:** Se solicita el listado por `pacienteId`; el servicio valida el id y devuelve las citas del paciente.
- **Flujos alternativos:** Paciente sin citas -> lista vacía.
- **Excepciones:** `ValidacionIncorrecta` si `pacienteId` es nulo.
- **Criterios de aceptación (derivados del contrato `CitaService.listarPorPaciente`; pendiente contraste con wiki):**
  - CA-1: Con id válido, devuelve solo citas del paciente indicado.
  - CA-2: Con id nulo, lanza `ValidacionIncorrecta`.
  - CA-3: Paciente sin citas devuelve lista vacía.

## 2. Pseudocódigo

```text
listarPorPaciente(pacienteId):
  si pacienteId == null -> ValidacionIncorrecta
  return repositorio.findByPacienteId(pacienteId)
```

## 3. Unidades bajo prueba

| Unidad            | Método              | Parámetros        | Resultado                             | Nivel                               |
| ----------------- | ------------------- | ----------------- | ------------------------------------- | ----------------------------------- |
| `CitaServiceImpl` | `listarPorPaciente` | `Long pacienteId` | `List<Cita>` / `ValidacionIncorrecta` | Unitario+integración (repo memoria) |

## 4. Identificación de entradas

| Entrada            | Descripción                | Valores o estados posibles                     |
| ------------------ | -------------------------- | ---------------------------------------------- |
| `pacienteId`       | Identificador del paciente | null; existente con citas; existente sin citas |
| Estado repositorio | Citas guardadas            | vacío; citas de varios pacientes               |

## 5. Clases de equivalencia y valores seleccionados

| Entrada      | Clases de equivalencia                                                                     | Valores representativos | Valores límite                                                   | Error Guessing                                 |
| ------------ | ------------------------------------------------------------------------------------------ | ----------------------- | ---------------------------------------------------------------- | ---------------------------------------------- |
| `pacienteId` | CE1 válida: id existente con citas. CE2 válida: id existente sin citas. CE3 inválida: null | `10L`, `99L`, `null`    | `null` (ausencia); `99L` sin resultados (límite colección vacía) | id de otro paciente no debe devolver sus citas |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Each-Use.

**Justificación:** Operación sencilla con una única entrada libre y sin interacciones entre parámetros. No hay decisiones compuestas. Each-Use cubre todos los valores representativos con el mínimo de casos.

**Valores utilizados:** `pacienteId` = `10L` (con citas), `99L` (sin citas), `null`.

**Cálculos:** 1 factor, 3 valores => mínimo teórico Each-Use = 3 casos. Producto cartesiano = 3 (coincide). Pair-Wise no aporta porque solo hay un factor.

**Restricciones:** Ninguna.

**Verificación de cobertura:** ver sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                            | Precondiciones                                     | Entradas          | Acciones                  | Resultado esperado                                                                       | Postcondiciones            |
| ----------- | --------------------------------------------------- | -------------------------------------------------- | ----------------- | ------------------------- | ---------------------------------------------------------------------------------------- | -------------------------- |
| TC-CU-01-01 | Listar citas de paciente con citas, filtrando otras | Repo con cita de paciente 10 y cita de paciente 99 | `pacienteId=10L`  | `listarPorPaciente(10L)`  | Lista tamaño 1; cita pertenece a paciente 10; estado `CONFIRMADA` tras asignación previa | Sin cambios en repositorio |
| TC-CU-01-02 | Rechazar id nulo                                    | Servicio inicializado                              | `pacienteId=null` | `listarPorPaciente(null)` | `ValidacionIncorrecta`                                                                   | Sin efectos secundarios    |
| TC-CU-01-03 | Devolver lista vacía si no hay citas                | Repo vacío                                         | `pacienteId=99L`  | `listarPorPaciente(99L)`  | Lista vacía                                                                              | Sin efectos secundarios    |

## 8. Verificación de Each-Use / Pair-Wise

| Entrada      | Valor seleccionado | Caso(s) donde aparece | Cubierto |
| ------------ | ------------------ | --------------------- | -------- |
| `pacienteId` | 10L (con citas)    | TC-CU-01-01           | Sí       |
| `pacienteId` | null               | TC-CU-01-02           | Sí       |
| `pacienteId` | 99L (sin citas)    | TC-CU-01-03           | Sí       |

Pair-Wise: no aplica (un solo factor).

## 9. Cobertura de decisiones y MC/DC

La operación contiene una única decisión simple: `pacienteId == null`.

| Condición            | Valor     | Resultado                | Caso                      |
| -------------------- | --------- | ------------------------ | ------------------------- |
| `pacienteId == null` | Verdadero | `ValidacionIncorrecta`   | TC-CU-01-02               |
| `pacienteId == null` | Falso     | continúa y consulta repo | TC-CU-01-01 / TC-CU-01-03 |

No hay decisiones compuestas. MC/DC no aplica.

## 10. Cobertura de código

**Umbral aplicable:** 60 % (CU no marcado como prioritario en este diseño; confirmar con planificación).

| Métrica             | Resultado                                                              | Umbral | Cumplido               |
| ------------------- | ---------------------------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo no ejecutado localmente por incompatibilidad JDK 25) | ≥ 60 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                                              | —      | Pendiente              |
| Condiciones / MC/DC | No aplica (decisión simple)                                            | —      | N/A                    |

## 11. Resultados de ejecución

| ID          | Resultado obtenido | Resultado esperado          | Estado | Observaciones                                  |
| ----------- | ------------------ | --------------------------- | ------ | ---------------------------------------------- |
| TC-CU-01-01 | Verde              | Lista filtrada por paciente | Verde  | Adaptado en `CU01ConsultarCitasAceptacionTest` |
| TC-CU-01-02 | Verde              | `ValidacionIncorrecta`      | Verde  | Adaptado en `CU01ConsultarCitasAceptacionTest` |
| TC-CU-01-03 | Verde              | Lista vacía                 | Verde  | Adaptado en `CU01ConsultarCitasAceptacionTest` |

> Ejecución local (worktree `val-94`, 10/12/2026): 3 de 3 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 3.
- Estrategia: Each-Use (1 factor, 3 valores).
- Cobertura conseguida: pendiente de CI.
- Defectos encontrados: ninguno.
- Aspectos pendientes: validar CA oficiales de RF-01; considerar ids 0/negativos si el contrato lo define.
- Limitaciones: JaCoCo local incompatible con JDK 25.
- Recomendaciones: mantener el caso de lista vacía como regresión.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
