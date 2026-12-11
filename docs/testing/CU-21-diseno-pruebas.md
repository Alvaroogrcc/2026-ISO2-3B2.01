# CU-21 · Estadísticas globales y reporte consolidado — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Alvaro y Marcelino), aprovado por Raúl
**Trazabilidad:** RF-21 · CU-21 · RNF-SEG-01 · RNF-SEG-02

---

## 1. Descripción del caso de uso

El administrador del sistema obtiene un reporte consolidado que agrega pacientes,
médicos, usuarios, solicitudes, citas, informes, notificaciones, listas de espera
y seguimientos, aplicando filtros por módulo, rol y tipo de prueba dentro de un
periodo. El reporte puede exportarse a CSV.

- **Actor principal:** administrador del sistema.
- **Precondiciones:** periodo con `desde` y `hasta` informados y `desde <= hasta`.
- **Flujo principal:** agregar los datos de cada módulo en el periodo, filtrar por
  módulo/rol/tipo, ordenar las filas y, si se solicita, exportar a CSV.
- **Flujo alternativo:** un filtro nulo o en blanco no filtra; un tipo de prueba
  inexistente se rechaza; un dato sin tipo o estado se agrega como `SIN_TIPO` o
  `SIN_ESTADO`.
- **Excepciones:** `AccesoDenegado` (sin rol de administrador o sesión nula),
  `ValidacionIncorrecta` (periodo inválido, tipo inexistente o estadísticas
  nulas).
- **Criterios de aceptación (contrato `EstadisticaGlobalService`):**
  - CA-1: solo el administrador del sistema consulta y exporta.
  - CA-2: solo se agregan datos dentro del periodo.
  - CA-3: la agregación distingue módulo, rol, tipo y estado.
  - CA-4: los filtros por módulo/rol/tipo se aplican antes de ordenar.
  - CA-5: el CSV incluye cabecera y una línea por fila.
  - CA-6: cada consulta y exportación se audita.

## 2. Pseudocódigo

```text
obtenerEstadisticas(usuario, desde, hasta, modulo, rol, tipoPruebaId):
  exigirAdministrador(usuario)
  validarPeriodo(desde, hasta)          // nulos o desde > hasta -> error
  acumular pacientes, medicos, usuarios por rol
  acumular solicitudes, citas, informes, notificaciones,
           listas y seguimientos dentro del periodo
  filtrar por modulo (mayusculas), rol y tipo de prueba existente
  ordenar por modulo, rol, tipo, estado
  auditar ESTADISTICAS
  devolver EstadisticasGlobales(desde, hasta, filas)

exportar(usuario, estadisticas):
  exigirAdministrador; estadisticas no nula
  cabecera Modulo;Rol;TipoPrueba;Estado;Cantidad
  una linea por fila
  auditar EXPORTACION_ESTADISTICAS
```

## 3. Unidades bajo prueba

| Unidad                         | Método                | Parámetros                                                   | Resultado              | Nivel                |
| ------------------------------ | --------------------- | ------------------------------------------------------------ | ---------------------- | -------------------- |
| `EstadisticaGlobalServiceImpl` | `obtenerEstadisticas` | `Usuario`, `LocalDate`, `LocalDate`, `String`, `Rol`, `Long` | `EstadisticasGlobales` | Unitario+integración |
| `EstadisticaGlobalServiceImpl` | `exportar`            | `Usuario`, `EstadisticasGlobales`                            | `String`               | Unitario+integración |

## 4. Identificación de entradas

| Entrada        | Descripción  | Valores o estados posibles                                  |
| -------------- | ------------ | ----------------------------------------------------------- |
| Sesión         | Usuario      | admin; médico; administrativo; `null`                       |
| Periodo        | Fechas       | válido; invertido; `desde` nulo; `hasta` nulo; fecha límite |
| Módulo         | Filtro       | `null`; en blanco; exacto; distinta caja; inexistente       |
| Rol            | Filtro       | `null`; `MEDICO`; `ADMINISTRATIVO`                          |
| Tipo de prueba | Filtro       | `null`; existente; inexistente                              |
| Datos          | Repositorios | dentro/fuera del periodo; sin tipo; sin estado              |
| Estadísticas   | Exportación  | con filas; vacía; `null`                                    |

## 5. Clases de equivalencia y valores seleccionados

| Entrada      | Clases de equivalencia                                           | Valores representativos       | Valores límite    | Error Guessing |
| ------------ | ---------------------------------------------------------------- | ----------------------------- | ----------------- | -------------- |
| Sesión       | CE1 admin; CE2 otro rol; CE3 `null`                              | admin, médico, administrativo | —                 | —              |
| Periodo      | CE1 válido; CE2 invertido; CE3 nulo                              | 01–30/11                      | desde = hasta     | —              |
| Módulo       | CE1 nulo; CE2 blanco; CE3 exacto; CE4 otra caja; CE5 inexistente | `"PACIENTES"`, `"citas"`      | `null`, `" "`     | —              |
| Rol          | CE1 nulo; CE2 existente                                          | `MEDICO`                      | —                 | —              |
| Tipo         | CE1 nulo; CE2 existente; CE3 inexistente                         | `1L`                          | `999L`            | —              |
| Datos        | CE1 dentro; CE2 fuera; CE3 sin tipo/estado                       | Instantes de noviembre        | borde del periodo | —              |
| Estadísticas | CE1 con filas; CE2 vacía; CE3 nula                               | generada                      | vacía             | —              |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** dos operaciones (consulta y exportación) con factores sesión ×
periodo × filtro × datos. Las interacciones entre periodo y presencia de datos,
y entre filtro y tipo, son relevantes para detectar errores de agregación y de
selección. Pair-Wise cubre esas parejas sin el producto cartesiano completo.

**Valores utilizados:** rol ∈ {admin, médico, administrativo, `null`}; operación ∈
{consultar, exportar}; estado ∈ {sin datos, en periodo, fuera de periodo, filtro
válido, filtro inválido, periodo inválido, exportación}.

**Cálculos:** producto = 4 × 2 × 7 = 56; Each-Use mínimo = 7. Parejas
rol×operación = 8, rol×estado = 28, operación×estado = 14; total = 50. Los 28
casos cubren las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** el tipo inexistente solo se comprueba cuando se informa; el
filtro en blanco equivale a no filtrar; la exportación de una lista vacía solo
produce la cabecera.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                            | Precondiciones                          | Entradas             | Acciones              | Resultado esperado                           | Postcondiciones |
| ----------- | --------------------------------------------------- | --------------------------------------- | -------------------- | --------------------- | -------------------------------------------- | --------------- |
| TC-CU-21-01 | Agregar pacientes y médicos                         | 1 paciente, 1 médico                    | Admin, 01–30/11      | `obtenerEstadisticas` | Filas `PACIENTES` y `MEDICOS` con cantidad 1 | Sin cambios     |
| TC-CU-21-02 | Agregar usuarios por rol                            | Usuario con `MEDICO` y `ADMINISTRATIVO` | Admin                | `obtenerEstadisticas` | Dos filas `USUARIOS` (una por rol)           | Sin cambios     |
| TC-CU-21-03 | Agregar solicitudes del periodo                     | Solicitud del 10/11                     | Admin                | `obtenerEstadisticas` | Fila `SOLICITUDES` con tipo y estado         | Sin cambios     |
| TC-CU-21-04 | Excluir solicitudes fuera del periodo               | Solicitud del 10/12                     | Admin, noviembre     | `obtenerEstadisticas` | Sin fila `SOLICITUDES`                       | Sin cambios     |
| TC-CU-21-05 | Agregar citas del periodo                           | Cita del 30/11 y cita del 01/10         | Admin, noviembre     | `obtenerEstadisticas` | `CITAS` con cantidad 1                       | Sin cambios     |
| TC-CU-21-06 | Agregar informes del periodo por estado             | Informe del 15/11                       | Admin                | `obtenerEstadisticas` | Fila `INFORMES` con estado                   | Sin cambios     |
| TC-CU-21-07 | Agregar notificaciones del periodo                  | Notificación del 20/11                  | Admin                | `obtenerEstadisticas` | Fila `NOTIFICACIONES`                        | Sin cambios     |
| TC-CU-21-08 | Agregar listas de espera del periodo                | Entrada del 12/11                       | Admin                | `obtenerEstadisticas` | Fila `LISTAS_ESPERA` con tipo y estado       | Sin cambios     |
| TC-CU-21-09 | Agregar seguimientos del periodo                    | Seguimiento del 25/11                   | Admin                | `obtenerEstadisticas` | Fila `SEGUIMIENTOS`                          | Sin cambios     |
| TC-CU-21-10 | Filtrar por módulo exacto                           | Paciente y cita                         | Admin, `"PACIENTES"` | `obtenerEstadisticas` | Solo filas `PACIENTES`                       | Sin cambios     |
| TC-CU-21-11 | Filtrar por módulo sin distinguir mayúsculas        | Cita                                    | Admin, `"citas"`     | `obtenerEstadisticas` | Solo filas `CITAS`                           | Sin cambios     |
| TC-CU-21-12 | Un módulo en blanco no filtra                       | Paciente y cita                         | Admin, `" "`         | `obtenerEstadisticas` | Filas de ambos módulos                       | Sin cambios     |
| TC-CU-21-13 | Filtrar por rol                                     | Usuario con `MEDICO`                    | Admin, `rol=MEDICO`  | `obtenerEstadisticas` | Solo filas con rol `MEDICO`                  | Sin cambios     |
| TC-CU-21-14 | Filtrar por tipo de prueba existente                | Solicitud tipo 1                        | Admin, `tipo=1`      | `obtenerEstadisticas` | Solo filas de ese tipo                       | Sin cambios     |
| TC-CU-21-15 | Filtrar por tipo inexistente                        | —                                       | Admin, `tipo=999`    | `obtenerEstadisticas` | `ValidacionIncorrecta`                       | Sin cambios     |
| TC-CU-21-16 | Periodo invertido                                   | —                                       | Admin, 30/11–01/11   | `obtenerEstadisticas` | `ValidacionIncorrecta`                       | Sin cambios     |
| TC-CU-21-17 | Fecha desde nula                                    | —                                       | Admin, `desde=null`  | `obtenerEstadisticas` | `ValidacionIncorrecta`                       | Sin cambios     |
| TC-CU-21-18 | Fecha hasta nula                                    | —                                       | Admin, `hasta=null`  | `obtenerEstadisticas` | `ValidacionIncorrecta`                       | Sin cambios     |
| TC-CU-21-19 | El médico no consulta estadísticas                  | —                                       | Médico               | `obtenerEstadisticas` | `AccesoDenegado`                             | Sin cambios     |
| TC-CU-21-20 | El administrativo no consulta estadísticas          | —                                       | Administrativo       | `obtenerEstadisticas` | `AccesoDenegado`                             | Sin cambios     |
| TC-CU-21-21 | Una sesión nula es rechazada                        | —                                       | `null`               | `obtenerEstadisticas` | `AccesoDenegado`                             | Sin cambios     |
| TC-CU-21-22 | Las filas se ordenan por módulo, rol, tipo y estado | Paciente y cita                         | Admin                | `obtenerEstadisticas` | Orden ascendente por esos campos             | Sin cambios     |
| TC-CU-21-23 | Agregar varias filas del mismo módulo               | Dos pacientes                           | Admin                | `obtenerEstadisticas` | `PACIENTES` con cantidad 2                   | Sin cambios     |
| TC-CU-21-24 | Los datos sin tipo o estado usan marcadores         | Solicitud sin tipo; cita sin estado     | Admin                | `obtenerEstadisticas` | `SIN_TIPO` y `SIN_ESTADO`                    | Sin cambios     |
| TC-CU-21-25 | Exportar el reporte a CSV                           | Reporte con filas                       | Admin                | `exportar`            | Cabecera y una línea por fila; auditoría     | Sin cambios     |
| TC-CU-21-26 | Exportar un reporte vacío                           | Reporte sin filas                       | Admin                | `exportar`            | Solo la cabecera                             | Sin cambios     |
| TC-CU-21-27 | Exportar estadísticas nulas                         | —                                       | Admin, `null`        | `exportar`            | `ValidacionIncorrecta`                       | Sin exportación |
| TC-CU-21-28 | El médico no exporta estadísticas                   | —                                       | Médico               | `exportar`            | `AccesoDenegado`                             | Sin exportación |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja             | Valores cubiertos                                                                                                                                                                                                                                               | Casos |
| ------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----- |
| rol × operación    | admin×consultar (01-24), admin×exportar (25-27), médico×consultar (19), médico×exportar (28), administrativo×consultar (20), nulo×consultar (21)                                                                                                                | 01-28 |
| operación × estado | consultar×sin datos (02), consultar×en periodo (01,03,05-09,23), consultar×fuera (04), consultar×filtro válido (10-14,22), consultar×filtro inválido (15), consultar×periodo inválido (16-18), exportar×con filas (25), exportar×vacío (26), exportar×nulo (27) | 01-27 |
| rol × estado       | admin×válido (01-18,22-27), no admin×sin permiso (19-21,28)                                                                                                                                                                                                     | 01-28 |

Cubiertas las parejas válidas relevantes; los rechazos comparten el control de
acceso y se ejercitan por separado.

## 9. Cobertura de decisiones y MC/DC

- D1: `usuario != null && usuario.tieneRol(ADMINISTRADOR_SISTEMA)`. TC-01 (V∧V),
  TC-19 (¬rol), TC-21 (¬usuario). MC/DC cubierto para ambas condiciones.
- D2: `desde == null || hasta == null || desde.isAfter(hasta)`. TC-16/17/18
  (cada condición V), TC-01 (todas F). MC/DC cubierto.
- D3: `moduloFiltro != null && !blank && !equalsIgnoreCase`. TC-10 (V), TC-11
  (otra caja), TC-12 (blank).
- D4: `rol != null && !rol.name().equals(fila.getRol())`. TC-13 (V), TC-02 (F).
- D5: `tipoPruebaId != null` y catálogo existente. TC-14 (V), TC-15 (inexistente),
  TC-01 (nulo).
- D6: `enPeriodo` para `Instant` y `LocalDate`. TC-03/04 (dentro/fuera), TC-05
  (borde).
- D7: `estadisticas == null`. TC-27 (V), TC-25 (F).
- D8: `tipoPrueba(tipo)` y `estado(enum)` con marcadores. TC-24 (V), TC-01 (F).

MC/DC cubierto para D1, D2 y D5.

## 10. Cobertura de código

**Umbral aplicable:** 60 %.

| Métrica             | Resultado                                         | Umbral | Cumplido               |
| ------------------- | ------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                         | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                        | Observaciones |
| --------------- | ------------------ | ------------------ | --------------------------------------------- | ------------- |
| TC-CU-21-01..28 | Verde              | Según tabla        | Verde (`CU21EstadisticaGlobalAceptacionTest`) | —             |

> Ejecución local (worktree `val-94`, 10/12/2026): 28 de 28 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 28.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-21; medir cobertura en CI Java 21.
- Recomendación: mantener TC-04/05 (periodo), TC-15 (tipo inexistente) y TC-24
  (marcadores) como regresión.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
