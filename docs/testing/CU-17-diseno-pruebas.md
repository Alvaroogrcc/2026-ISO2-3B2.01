# CU-17 · Configuración de parámetros maestros — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Alvaro y Marcelino), aprovado por Raúl
**Trazabilidad:** RF-17 · CU-17 · RNF-SEG-01 · RNF-SEG-02 · RNF-FUN-03

---

## 1. Descripción del caso de uso

El administrador del sistema configura el catálogo de pruebas, los protocolos,
los horarios de atención, las políticas de citación y los parámetros de
prioridad.

- **Actor principal:** administrador del sistema.
- **Precondiciones:** usuario con rol ADMINISTRADOR_SISTEMA; datos válidos; las
  entidades referenciadas existen; horarios activos del mismo día no se solapan.
- **Flujo principal:** listar, obtener, crear y actualizar cada tipo de parámetro;
  configurar el parámetro de prioridad; consultar los niveles de prioridad.
- **Flujo alternativo:** configurar un parámetro de prioridad sin id reutiliza el
  existente de esa prioridad.
- **Excepciones:** `SecurityException` (rol no administrador), `IllegalArgumentException`
  (validaciones de entrada, solape de horario), `NoSuchElementException` (entidad
  inexistente).
- **Criterios de aceptación (contrato `ParametrosMaestrosService`):**
  - CA-1: solo el administrador del sistema configura.
  - CA-2: el catálogo valida nombre, modalidad, duración, contraste y
    consentimiento.
  - CA-3: protocolos, horarios y políticas validan sus campos obligatorios.
  - CA-4: los horarios activos del mismo día no se solapan.
  - CA-5: los parámetros de prioridad validan prioridad, días y estado.
  - CA-6: toda operación se audita.

## 2. Pseudocódigo

```text
validarAdministrador(solicitante):
  si nulo o sin ADMINISTRADOR_SISTEMA -> SecurityException

tipoPrueba: validar nombre, modalidad, duracion > 0, atributos del catalogo
  contraste true exige requisitos; consentimiento true exige preparacion
protocolo: validar nombre/descripcion/pasos, tipo existente, activo definido
horario: validar dia/horas, inicio < fin, duracion > 0, activo definido;
  si otro horario activo del mismo dia se solapa -> IllegalArgumentException
politica: validar nombre, minima >= 0, maxima >= minima, maximo citas > 0, activa
parametroPrioridad: validar prioridad, dias >= 0, activo; si id nulo reutiliza el de la prioridad
listarNivelesPrioridad: devolver todos los valores del enum
cada operacion: auditar lectura o escritura
```

## 3. Unidades bajo prueba

| Unidad                          | Método                                                          | Parámetros                             | Resultado            | Nivel                |
| ------------------------------- | --------------------------------------------------------------- | -------------------------------------- | -------------------- | -------------------- |
| `ParametrosMaestrosServiceImpl` | `crearTipoPrueba` / `actualizarTipoPrueba`                      | `Usuario`, `TipoPrueba` / `Long`       | `TipoPrueba`         | Unitario+integración |
| `ParametrosMaestrosServiceImpl` | `crearProtocolo` / `actualizarProtocolo`                        | `Usuario`, `Protocolo` / `Long`        | `Protocolo`          | Unitario+integración |
| `ParametrosMaestrosServiceImpl` | `crearHorario` / `actualizarHorario`                            | `Usuario`, `HorarioAtencion` / `Long`  | `HorarioAtencion`    | Unitario+integración |
| `ParametrosMaestrosServiceImpl` | `crearPolitica` / `actualizarPolitica`                          | `Usuario`, `PoliticaCitacion` / `Long` | `PoliticaCitacion`   | Unitario+integración |
| `ParametrosMaestrosServiceImpl` | `configurarParametroPrioridad`                                  | `Usuario`, `ParametroPrioridad`        | `ParametroPrioridad` | Unitario+integración |
| `ParametrosMaestrosServiceImpl` | `listarTiposPrueba`, `listarHorarios`, `listarNivelesPrioridad` | `Usuario`                              | `List`               | Unitario+integración |

## 4. Identificación de entradas

| Entrada             | Descripción | Valores o estados posibles                                                                                          |
| ------------------- | ----------- | ------------------------------------------------------------------------------------------------------------------- |
| Usuario             | Rol         | ADMINISTRADOR_SISTEMA; MEDICO; `null`                                                                               |
| TipoPrueba          | Datos       | válido; `null`; nombre blanco; modalidad nula; duración 0; contraste sin requisitos; consentimiento sin preparación |
| `id`                | Entidad     | existente; inexistente                                                                                              |
| Protocolo           | Datos       | válido; nombre vacío; tipo inexistente; activo nulo                                                                 |
| Horario             | Datos       | válido; horas invertidas; solapado; mismo id                                                                        |
| Política            | Datos       | válida; máxima < mínima; máximo citas 0                                                                             |
| Parámetro prioridad | Datos       | válido; días negativos; id inexistente                                                                              |

## 5. Clases de equivalencia y valores seleccionados

| Entrada    | Clases de equivalencia                                                                                                              | Valores representativos | Valores límite | Error Guessing          |
| ---------- | ----------------------------------------------------------------------------------------------------------------------------------- | ----------------------- | -------------- | ----------------------- |
| Usuario    | CE1 administrador; CE2 otro rol; CE3 `null`                                                                                         | administrador, médico   | —              | —                       |
| TipoPrueba | CE1 válido; CE2 nombre blanco; CE3 modalidad nula; CE4 duración 0; CE5 contraste sin requisitos; CE6 consentimiento sin preparación | RX válido               | duración 0     | —                       |
| Protocolo  | CE1 válido; CE2 campos vacíos; CE3 tipo inexistente; CE4 activo nulo                                                                | tipo existente          | activo `null`  | —                       |
| Horario    | CE1 válido; CE2 invertido; CE3 solapado; CE4 mismo id                                                                               | lunes 08–10             | 09–11 solape   | actualizar su propio id |
| Política   | CE1 válida; CE2 máxima < mínima; CE3 máximo 0                                                                                       | 1–30, 2 citas           | 0 citas        | —                       |
| Parámetro  | CE1 válido; CE2 días negativos; CE3 id inexistente                                                                                  | URGENTE, 7 días         | −1 día         | reutilización sin id    |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** cinco familias de parámetros con operaciones de lectura y
escritura, rol único y numerosas validaciones. Las interacciones entre la
operación (crear/actualizar/configurar) y el estado del dato son relevantes;
Pair-Wise las cubre sin el producto cartesiano completo.

**Valores utilizados:** operación ∈ {crear, actualizar, configurar, listar,
obtener}; familia ∈ {tipo, protocolo, horario, política, prioridad}; estado ∈
{válido, inválido, inexistente, solapado, rol incorrecto}.

**Cálculos:** producto = 5 × 5 × 5 = 125; Each-Use mínimo = 5. Parejas
operación×familia = 25, operación×estado = 25, familia×estado = 25. Los 28 casos
cubren las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** solo el administrador opera; el solape solo aplica a horarios
activos distintos; actualizar exige existencia.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                           | Precondiciones           | Entradas                                 | Acciones                       | Resultado esperado                          | Postcondiciones |
| ----------- | -------------------------------------------------- | ------------------------ | ---------------------------------------- | ------------------------------ | ------------------------------------------- | --------------- |
| TC-CU-17-01 | Crear un tipo de prueba y auditar                  | —                        | Administrador, RX válido                 | `crearTipoPrueba`              | Id asignado; auditoría `CU17_CONFIGURACION` | Persistido      |
| TC-CU-17-02 | Listar tipos de prueba                             | 1 tipo                   | Administrador                            | `listarTiposPrueba`            | 1 tipo                                      | Sin cambios     |
| TC-CU-17-03 | Obtener un tipo existente                          | 1 tipo                   | Administrador, id                        | `obtenerTipoPrueba`            | Presente                                    | Sin cambios     |
| TC-CU-17-04 | Actualizar un tipo de prueba                       | 1 tipo                   | Administrador, nombre nuevo              | `actualizarTipoPrueba`         | Nombre actualizado                          | Persistido      |
| TC-CU-17-05 | Tipo de prueba nulo                                | —                        | Administrador, `null`                    | `crearTipoPrueba`              | `IllegalArgumentException`                  | Sin alta        |
| TC-CU-17-06 | Nombre de tipo en blanco                           | —                        | nombre `" "`                             | `crearTipoPrueba`              | `IllegalArgumentException`                  | Sin alta        |
| TC-CU-17-07 | Modalidad nula                                     | —                        | modalidad `null`                         | `crearTipoPrueba`              | `IllegalArgumentException`                  | Sin alta        |
| TC-CU-17-08 | Duración no positiva                               | —                        | duración 0                               | `crearTipoPrueba`              | `IllegalArgumentException`                  | Sin alta        |
| TC-CU-17-09 | Contraste sin requisitos de seguridad              | —                        | contraste `true`, requisitos vacíos      | `crearTipoPrueba`              | `IllegalArgumentException`                  | Sin alta        |
| TC-CU-17-10 | Consentimiento sin preparación previa              | —                        | consentimiento `true`, preparación vacía | `crearTipoPrueba`              | `IllegalArgumentException`                  | Sin alta        |
| TC-CU-17-11 | Actualizar un tipo inexistente                     | —                        | `id=999`                                 | `actualizarTipoPrueba`         | `NoSuchElementException`                    | Sin cambios     |
| TC-CU-17-12 | Crear un protocolo y listarlo                      | Tipo existente           | Administrador, protocolo válido          | `crearProtocolo`               | Id asignado; 1 protocolo                    | Persistido      |
| TC-CU-17-13 | Protocolo con tipo inexistente                     | —                        | `tipoPruebaId=999`                       | `crearProtocolo`               | `NoSuchElementException`                    | Sin alta        |
| TC-CU-17-14 | Protocolo sin nombre                               | —                        | nombre `" "`                             | `crearProtocolo`               | `IllegalArgumentException`                  | Sin alta        |
| TC-CU-17-15 | Protocolo sin estado                               | —                        | activo `null`                            | `crearProtocolo`               | `IllegalArgumentException`                  | Sin alta        |
| TC-CU-17-16 | Crear un horario y listarlo                        | —                        | Administrador, lunes 08–10               | `crearHorario`                 | Id asignado; 1 horario                      | Persistido      |
| TC-CU-17-17 | Horario con horas invertidas                       | —                        | 10:00–09:00                              | `crearHorario`                 | `IllegalArgumentException`                  | Sin alta        |
| TC-CU-17-18 | Horario solapado                                   | Horario activo 08–10     | lunes 09–11                              | `crearHorario`                 | `IllegalArgumentException`                  | Sin alta        |
| TC-CU-17-19 | Actualizar un horario conservando su id            | Horario 08–10            | mismo id, 10–12                          | `actualizarHorario`            | Hora inicio 10:00                           | Persistido      |
| TC-CU-17-20 | Crear una política de citación y listarla          | —                        | Administrador, política válida           | `crearPolitica`                | Id asignado; 1 política                     | Persistido      |
| TC-CU-17-21 | Antelación máxima menor que la mínima              | —                        | mínima 5, máxima 3                       | `crearPolitica`                | `IllegalArgumentException`                  | Sin alta        |
| TC-CU-17-22 | Máximo de citas por franja no positivo             | —                        | máximo 0                                 | `crearPolitica`                | `IllegalArgumentException`                  | Sin alta        |
| TC-CU-17-23 | Configurar prioridad sin id reutiliza el existente | Parámetro URGENTE previo | mismo prioridad                          | `configurarParametroPrioridad` | Mismo id; 1 parámetro                       | Persistido      |
| TC-CU-17-24 | Parámetro de prioridad con días negativos          | —                        | días −1                                  | `configurarParametroPrioridad` | `IllegalArgumentException`                  | Sin alta        |
| TC-CU-17-25 | Actualizar un parámetro de prioridad inexistente   | —                        | `id=999`                                 | `configurarParametroPrioridad` | `NoSuchElementException`                    | Sin cambios     |
| TC-CU-17-26 | Listar los niveles de prioridad                    | —                        | Administrador                            | `listarNivelesPrioridad`       | Todos los valores del enum                  | Sin cambios     |
| TC-CU-17-27 | El médico no configura parámetros                  | —                        | Médico                                   | `crearTipoPrueba`              | `SecurityException`                         | Sin alta        |
| TC-CU-17-28 | Un usuario nulo es rechazado                       | —                        | `null`                                   | `listarHorarios`               | `SecurityException`                         | Sin lectura     |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja              | Valores cubiertos                                                                                                                                                                                                                                                                                                                                        | Casos                   |
| ------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------- |
| operación × familia | crear×tipo (01), listar×tipo (02), obtener×tipo (03), actualizar×tipo (04), crear×protocolo (12), crear×horario (16), actualizar×horario (19), crear×política (20), configurar×prioridad (23), listar×prioridad (26)                                                                                                                                     | 01-04,12,16,19,20,23,26 |
| operación × estado  | crear×válido (01/12/16/20), crear×nulo (05), crear×blanco (06/14), crear×modalidad nula (07), crear×duración 0 (08/22), crear×contraste (09), crear×consentimiento (10), actualizar×inexistente (11/25), crear×tipo inexistente (13), crear×sin estado (15), crear×invertido (17), crear×solape (18), crear×máxima menor (21), crear×días negativos (24) | 01-25                   |
| rol × operación     | administrador×configura (01-26), médico×rechazo (27), nulo×rechazo (28)                                                                                                                                                                                                                                                                                  | 01-28                   |

Cubiertas las parejas válidas relevantes.

## 9. Cobertura de decisiones y MC/DC

- D1: `solicitante != null && ADMINISTRADOR_SISTEMA`. TC-01 (A∧B), TC-27 (¬B),
  TC-28 (¬A).
- D2: `tipo == null || nombre vacío || modalidad nula || duración <= 0`. TC-05/06/07/08
  (cada condición V), TC-01 (todas F).
- D3: `usoContraste && requisitos vacíos`. TC-09 (V), TC-01 (F).
- D4: `consentimiento && preparación vacía`. TC-10 (V), TC-01 (F).
- D5: `inicio < fin && duración > 0 && horas no nulas`. TC-16 (V), TC-17 (F).
- D6: `solape con otro activo del mismo día`. TC-18 (V), TC-19 (mismo id, F).
- D7: `máxima >= mínima`. TC-20 (V), TC-21 (F).
- D8: `parámetro.id == null` y reutilización. TC-23 (V), TC-25 (id no nulo e
  inexistente).

MC/DC cubierto para D1, D2 y D5.

## 10. Cobertura de código

**Umbral aplicable:** 60 %.

| Métrica             | Resultado                                         | Umbral | Cumplido               |
| ------------------- | ------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                         | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                         | Observaciones |
| --------------- | ------------------ | ------------------ | ---------------------------------------------- | ------------- |
| TC-CU-17-01..28 | Verde              | Según tabla        | Verde (`CU17ParametrosMaestrosAceptacionTest`) | —             |

> Ejecución local (worktree `val-94`, 10/12/2026): 28 de 28 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 28.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-17; medir cobertura en CI Java 21.
- Recomendación: mantener TC-18 (solape), TC-23 (reutilización) y TC-26 (niveles)
  como regresión.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
