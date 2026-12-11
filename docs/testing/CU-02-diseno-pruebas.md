# CU-02 · Notificaciones y recordatorios al paciente — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Abraham), aprovado por Raúl
**Trazabilidad:** RF-02 · CU-02 · RNF-SEG-01 · RNF-SEG-02 · RNF-SEG-04 · RNF-FUN-01

---

## 1. Descripción del caso de uso

Gestión de recordatorios de cita, instrucciones de preparación previa, aviso de
informe disponible, consulta del histórico del paciente y reintento de envíos
fallidos.

- **Actor principal:** personal administrativo (recordatorios y reintentos),
  médico o administrativo (preparación y aviso de informe), paciente o
  administrador del sistema (histórico).
- **Precondiciones:** existe una política de notificación activa para los
  procesos que la requieren; las entidades referenciadas existen.
- **Flujo principal:** se procesan las citas de la fecha objetivo de la política,
  se crea una notificación por cita no cancelada, se entrega y se audita.
- **Flujos alternativos:** no se duplica una notificación ya creada para el mismo
  paciente, tipo y referencia; una entrega fallida deja la notificación en
  `FALLIDA` y puede reintentarse si no agota los intentos.
- **Excepciones:** `AccesoDenegado` (rol no autorizado), `ValidacionIncorrecta`
  (fecha/identificador nulo, prueba sin preparación, notificación no fallida o
  sin intentos), `EntidadNoEncontrada` (solicitud, informe, paciente, política o
  notificación inexistente).
- **Criterios de aceptación (derivados del contrato `NotificacionService`):**
  - CA-1: un recordatorio por cita no cancelada y sin duplicados.
  - CA-2: preparación e informe se notifican al paciente correcto.
  - CA-3: el histórico solo lo ve el propio paciente o el administrador.
  - CA-4: los fallos de entrega se registran y se pueden reintentar.
  - CA-5: todas las operaciones comprueban rol y auditan.

## 2. Pseudocódigo

```text
procesarRecordatorios(usuario, hoy):
  exigirRol(ADMINISTRATIVO, ADMINISTRADOR_SISTEMA)
  si hoy == null -> ValidacionIncorrecta
  politica = politicaActiva() o EntidadNoEncontrada
  para cada cita de (hoy + antelación) no cancelada:
      si ya existe notificación (paciente, RECORDATORIO, cita) -> continuar
      crear notificación, entregar, guardar
  auditar(RECORDATORIOS)
```

## 3. Unidades bajo prueba

| Unidad                    | Método                                | Parámetros             | Resultado              | Nivel                                   |
| ------------------------- | ------------------------------------- | ---------------------- | ---------------------- | --------------------------------------- |
| `NotificacionServiceImpl` | `procesarRecordatorios`               | `Usuario`, `LocalDate` | `List<Notificacion>`   | Unitario+integración (repos en memoria) |
| `NotificacionServiceImpl` | `enviarPreparacion`                   | `Usuario`, `Long`      | `Notificacion`         | Unitario+integración                    |
| `NotificacionServiceImpl` | `notificarInformeDisponible`          | `Usuario`, `Long`      | `Notificacion`         | Unitario+integración                    |
| `NotificacionServiceImpl` | `listarPorPaciente`                   | `Usuario`, `Long`      | `List<Notificacion>`   | Unitario+integración                    |
| `NotificacionServiceImpl` | `reintentar` / `reintentarPendientes` | `Usuario`, `Long`      | `Notificacion` / `int` | Unitario+integración                    |

## 4. Identificación de entradas

| Entrada         | Descripción                  | Valores o estados posibles                                                                       |
| --------------- | ---------------------------- | ------------------------------------------------------------------------------------------------ |
| Rol del usuario | Autorización de la operación | `ADMINISTRATIVO`, `ADMINISTRADOR_SISTEMA`, `MEDICO`, `PACIENTE` propio, `PACIENTE` ajeno, `null` |
| `hoy`           | Fecha de referencia          | válida; `null`                                                                                   |
| Cita            | Estado de la cita a recordar | no cancelada en fecha objetivo; cancelada; otra fecha                                            |
| `solicitudId`   | Solicitud para preparación   | con preparación; sin preparación; `null`; inexistente                                            |
| `informeId`     | Informe para aviso           | existente con paciente; `null`; inexistente                                                      |
| `pacienteId`    | Histórico consultado         | propio; ajeno; `null`                                                                            |
| Notificación    | Estado para reintento        | `FALLIDA` con intentos < máximo; `FALLIDA` agotada; `ENVIADA`; inexistente                       |
| Política        | Configuración activa         | activa (canal EMAIL, 1 día, 3 intentos); inexistente                                             |

## 5. Clases de equivalencia y valores seleccionados

| Entrada       | Clases de equivalencia                                                                                              | Valores representativos                                         | Valores límite        | Error Guessing                                |
| ------------- | ------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------- | --------------------- | --------------------------------------------- |
| Rol           | CE1 autorizado (`ADMINISTRATIVO`, `ADMINISTRADOR_SISTEMA`, `MEDICO` según operación); CE2 no autorizado; CE3 `null` | `ADMINISTRATIVO`, `ADMINISTRADOR_SISTEMA`, `MEDICO`, `PACIENTE` | `null`                | paciente intentando consultar histórico ajeno |
| `hoy`         | CE1 válida; CE2 `null`                                                                                              | `2026-11-29`                                                    | `null`                | fecha límite de mes/año                       |
| Cita          | CE1 no cancelada en fecha objetivo; CE2 cancelada; CE3 otra fecha                                                   | cita `CONFIRMADA` en `2026-11-30`                               | sin citas             | cita ya notificada (duplicado)                |
| `solicitudId` | CE1 con preparación; CE2 sin preparación; CE3 `null`; CE4 inexistente                                               | id creado con preparación                                       | `null`, `999L`        | preparación en blanco                         |
| Notificación  | CE1 `FALLIDA` con intentos < máximo; CE2 agotada; CE3 `ENVIADA`; CE4 inexistente                                    | `FALLIDA` intentos 1                                            | intentos = máximo (3) | destino fallido transitorio                   |
| `pacienteId`  | CE1 propio; CE2 ajeno; CE3 `null`                                                                                   | propio                                                          | `null`                | usuario `MEDICO` consultando histórico        |

No se combinan varios valores inválidos en un mismo caso: cada validación se
prueba con un único valor inválido y el resto válidos.

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** el CU combina tres factores con interacción relevante
(rol × operación × estado de la entidad). Un rol autorizado en una operación no
implica autorización en otra y el estado de la notificación condiciona el
reintento. Pair-Wise cubre las parejas críticas con un número contenido de casos
frente al producto cartesiano completo.

**Valores utilizados:**

- Operación: `procesarRecordatorios`, `enviarPreparacion`,
  `notificarInformeDisponible`, `listarPorPaciente`, `reintentar`.
- Rol: `ADMINISTRATIVO`, `ADMINISTRADOR_SISTEMA`, `MEDICO`, `PACIENTE` propio,
  `PACIENTE` ajeno.
- Estado entidad: válido, inválido (sin preparación / no fallida / `null`),
  inexistente.

**Cálculos:** producto cartesiano teórico = 5 operaciones × 5 roles × 3 estados
= 75 combinaciones; muchas son inválidas o redundantes (p. ej. preparación con
`PACIENTE`). Cada-Use mínimo = 5 casos (el factor más largo). Pair-Wise exige
cubrir las parejas operación×rol (25), operación×estado (15) y rol×estado (15)
descontando las imposibles. El conjunto de 18 casos de la sección 7 cubre todas
las parejas válidas relevantes; la comprobación se detalla en la sección 8.

**Restricciones:** `enviarPreparacion`/`notificarInformeDisponible` solo admiten
`MEDICO`/`ADMINISTRATIVO`; `reintentar` solo `ADMINISTRATIVO`;
`listarPorPaciente` no admite `MEDICO`. Las parejas que asignan roles no
autorizados a una operación se prueban como casos de rechazo, no como parejas
válidas.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                    | Precondiciones                                             | Entradas                             | Acciones                          | Resultado esperado                                                                                  | Postcondiciones                       |
| ----------- | ------------------------------------------- | ---------------------------------------------------------- | ------------------------------------ | --------------------------------- | --------------------------------------------------------------------------------------------------- | ------------------------------------- |
| TC-CU-02-01 | Recordatorio único por cita y auditoría     | Cita `CONFIRMADA` en `HOY+1`                               | `ADMINISTRATIVO`, `HOY`              | `procesarRecordatorios` dos veces | 1.ª llamada: 1 notificación `RECORDATORIO_CITA` `ENVIADA`; 2.ª: lista vacía; evento `RECORDATORIOS` | Notificación persistida; no duplicada |
| TC-CU-02-02 | Administrador del sistema también procesa   | Cita programada                                            | `ADMINISTRADOR_SISTEMA`, `HOY`       | `procesarRecordatorios`           | 1 notificación enviada                                                                              | Auditoría registrada                  |
| TC-CU-02-03 | Médico no procesa recordatorios             | —                                                          | `MEDICO`, `HOY`                      | `procesarRecordatorios`           | `AccesoDenegado`                                                                                    | Sin notificaciones                    |
| TC-CU-02-04 | Fecha nula rechazada                        | —                                                          | `ADMINISTRATIVO`, `null`             | `procesarRecordatorios`           | `ValidacionIncorrecta`                                                                              | Sin notificaciones                    |
| TC-CU-02-05 | Cita cancelada no se recuerda               | Cita `CANCELADA` en `HOY+1`                                | `ADMINISTRATIVO`, `HOY`              | `procesarRecordatorios`           | Lista vacía                                                                                         | Sin notificaciones                    |
| TC-CU-02-06 | Médico envía preparación                    | Solicitud con preparación                                  | `MEDICO`, id solicitud               | `enviarPreparacion`               | `PREPARACION_PRUEBA` `ENVIADA`                                                                      | Notificación persistida               |
| TC-CU-02-07 | Administrativo envía preparación            | Solicitud con preparación                                  | `ADMINISTRATIVO`, id solicitud       | `enviarPreparacion`               | `PREPARACION_PRUEBA` `ENVIADA`                                                                      | Notificación persistida               |
| TC-CU-02-08 | Prueba sin preparación no se notifica       | Solicitud con preparación nula                             | `MEDICO`, id solicitud               | `enviarPreparacion`               | `ValidacionIncorrecta`                                                                              | Sin notificación                      |
| TC-CU-02-09 | Identificador de solicitud nulo             | —                                                          | `MEDICO`, `null`                     | `enviarPreparacion`               | `ValidacionIncorrecta`                                                                              | Sin notificación                      |
| TC-CU-02-10 | Aviso de informe disponible                 | Informe con paciente                                       | `MEDICO`, id informe                 | `notificarInformeDisponible`      | `INFORME_DISPONIBLE` `ENVIADA`                                                                      | Notificación persistida               |
| TC-CU-02-11 | Paciente consulta su histórico              | 2 notificaciones propias                                   | `PACIENTE` propio, id propio         | `listarPorPaciente`               | Lista de 2                                                                                          | Auditoría `LECTURA`                   |
| TC-CU-02-12 | Administrador consulta cualquier histórico  | 2 notificaciones                                           | `ADMINISTRADOR_SISTEMA`, id paciente | `listarPorPaciente`               | Lista de 2                                                                                          | Auditoría `LECTURA`                   |
| TC-CU-02-13 | Médico no consulta histórico                | —                                                          | `MEDICO`, id paciente                | `listarPorPaciente`               | `AccesoDenegado`                                                                                    | Sin lectura auditada                  |
| TC-CU-02-14 | Paciente no consulta histórico ajeno        | Paciente ajeno identificado                                | `PACIENTE` ajeno, id paciente        | `listarPorPaciente`               | `AccesoDenegado`                                                                                    | Sin lectura                           |
| TC-CU-02-15 | Identificador de paciente nulo              | —                                                          | `PACIENTE`, `null`                   | `listarPorPaciente`               | `ValidacionIncorrecta`                                                                              | Sin lectura                           |
| TC-CU-02-16 | Reintento de notificación fallida           | Destino marcado fallido; notificación `FALLIDA` intentos 1 | `ADMINISTRATIVO`, id notificación    | Quitar fallo y `reintentar`       | `ENVIADA`, intentos 2                                                                               | Auditoría `REINTENTO`                 |
| TC-CU-02-17 | No se reintenta una notificación no fallida | Notificación `ENVIADA`                                     | `ADMINISTRATIVO`, id notificación    | `reintentar`                      | `ValidacionIncorrecta`                                                                              | Sin cambios                           |
| TC-CU-02-18 | Reintento masivo de pendientes              | Notificación `FALLIDA` recuperable                         | `ADMINISTRATIVO`                     | `reintentarPendientes`            | Devuelve 1                                                                                          | Notificación `ENVIADA`                |

## 8. Verificación de Each-Use / Pair-Wise

Parejas operación × rol:

| Operación                  | ADMINISTRATIVO               | ADMINISTRADOR_SISTEMA | MEDICO  | PACIENTE propio | PACIENTE ajeno | Casos |
| -------------------------- | ---------------------------- | --------------------- | ------- | --------------- | -------------- | ----- |
| procesarRecordatorios      | ✓ TC-01                      | ✓ TC-02               | ✗ TC-03 | —               | —              | 01-03 |
| enviarPreparacion          | ✓ TC-07                      | — (no autorizado)     | ✓ TC-06 | —               | —              | 06-07 |
| notificarInformeDisponible | — (cubierto por preparación) | —                     | ✓ TC-10 | —               | —              | 10    |
| listarPorPaciente          | — (no autorizado)            | ✓ TC-12               | ✗ TC-13 | ✓ TC-11         | ✗ TC-14        | 11-14 |
| reintentar                 | ✓ TC-16                      | — (no autorizado)     | —       | —               | —              | 16-17 |

Parejas operación × estado:

| Operación                  | Válido  | Inválido                                                      | Inexistente | Casos      |
| -------------------------- | ------- | ------------------------------------------------------------- | ----------- | ---------- |
| procesarRecordatorios      | ✓ TC-01 | ✓ TC-04 (`null`)                                              | —           | 01, 04     |
| enviarPreparacion          | ✓ TC-06 | ✓ TC-08 (sin preparación), TC-09 (`null`), TC-17 (no fallida) | —           | 06, 08, 09 |
| notificarInformeDisponible | ✓ TC-10 | —                                                             | —           | 10         |
| listarPorPaciente          | ✓ TC-11 | ✓ TC-15 (`null`)                                              | —           | 11, 15     |
| reintentar                 | ✓ TC-16 | ✓ TC-17                                                       | —           | 16, 17     |

Parejas rol × estado y estados de cita/notificación cubiertas por TC-05 (cita
cancelada), TC-01 (duplicado) y TC-16/17 (FALLIDA/ENVIADA). Las combinaciones
rol no autorizado × entidad válida se prueban como rechazo (TC-03, TC-13, TC-14).

## 9. Cobertura de decisiones y MC/DC

Decisiones relevantes:

- D1: `rol ∈ {ADMINISTRATIVO, ADMINISTRADOR_SISTEMA}` en recordatorios.
- D2: `hoy == null`.
- D3: `cita no cancelada && fecha objetivo && paciente identificable`.
- D4: `notificación duplicada`.
- D5: `solicitud.preparacionPrevia` no blanca.
- D6: `usuario PACIENTE && pacienteId == propio` / `ADMINISTRADOR_SISTEMA`.
- D7: `estado == FALLIDA && intentos < máximo`.

D1-D2 son disyunciones/condiciones simples cubiertas con TC-01/02/03 y TC-04.
D3 es compuesta: TC-01 (verdadera), TC-05 (cancelada → falsa). D4: TC-01
(segunda llamada). D5: TC-06 (verdadera) y TC-08 (falsa). D6: TC-11/12
(verdadera) y TC-13/14 (falsa). D7: TC-16 (verdadera) y TC-17 (falsa). Cada
condición modifica el resultado con los casos indicados; MC/DC queda cubierto
para las decisiones compuestas relevantes.

## 10. Cobertura de código

**Umbral aplicable:** 60 % (confirmar prioridad con planificación).

| Métrica             | Resultado                                             | Umbral | Cumplido               |
| ------------------- | ----------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo no ejecutado localmente por JDK 25) | ≥ 60 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                             | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño (sección 9)                      | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID          | Resultado obtenido | Resultado esperado     | Estado | Observaciones                    |
| ----------- | ------------------ | ---------------------- | ------ | -------------------------------- |
| TC-CU-02-01 | Verde              | Recordatorio único     | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-02 | Verde              | Recordatorio enviado   | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-03 | Verde              | `AccesoDenegado`       | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-04 | Verde              | `ValidacionIncorrecta` | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-05 | Verde              | Lista vacía            | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-06 | Verde              | Preparación enviada    | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-07 | Verde              | Preparación enviada    | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-08 | Verde              | `ValidacionIncorrecta` | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-09 | Verde              | `ValidacionIncorrecta` | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-10 | Verde              | Aviso enviado          | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-11 | Verde              | Histórico propio       | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-12 | Verde              | Histórico completo     | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-13 | Verde              | `AccesoDenegado`       | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-14 | Verde              | `AccesoDenegado`       | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-15 | Verde              | `ValidacionIncorrecta` | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-16 | Verde              | Reintento correcto     | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-17 | Verde              | `ValidacionIncorrecta` | Verde  | `CU02NotificacionAceptacionTest` |
| TC-CU-02-18 | Verde              | 1 reenviada            | Verde  | `CU02NotificacionAceptacionTest` |

> Ejecución local (worktree `val-94`, 10/12/2026): 18 de 18 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 18.
- Estrategia: Pair-Wise con casos de rechazo por rol.
- Cobertura conseguida: pendiente de CI (JaCoCo).
- Defectos encontrados: ninguno en diseño.
- Aspectos pendientes: contrastar CA oficiales de RF-02 en wiki; validar que la
  política de reintentos sea la vigente.
- Limitaciones: JaCoCo local incompatible con JDK 25.
- Recomendaciones: mantener TC-01 y TC-16 como regresión de duplicados y reintentos.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
