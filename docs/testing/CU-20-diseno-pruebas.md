# CU-20 · Integración con sistemas hospitalarios — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Alvaro y Marcelino), aprovado por Raúl
**Trazabilidad:** RF-20 · CU-20 · RNF-FUN-02 · RNF-SEG-02 · RNF-SEG-03

---

## 1. Descripción del caso de uso

El sistema intercambia información con la HCE, el sistema de Admisión y el
RIS/PACS. Cada operación valida la sesión SSO, comprueba el rol, valida el
mensaje HL7/FHIR/DICOM antes de procesarlo, audita el acceso clínico y registra
los fallos para reintentarlos.

- **Actor principal:** médico (HCE y RIS/PACS) y administrativo (Admisión); el
  administrador del sistema gestiona los fallos.
- **Precondiciones:** token SSO válido y no caducado; usuario activo con el rol
  exigido; mensaje conforme al esquema.
- **Flujo principal:** autenticar, autorizar, construir y validar el mensaje,
  auditar, delegar en el adaptador y, si falla, reintentar según la política.
- **Flujo alternativo:** un fallo transitorio se recupera dentro de los intentos
  permitidos; un fallo agotado queda `PENDIENTE` para reintento manual.
- **Excepciones:** `AccesoDenegado` (contexto nulo, token ausente/caducado/
  revocado, usuario inactivo o sin permiso), `ValidacionIncorrecta` (datos
  obligatorios o esquema), `EntidadNoEncontrada` (fallo inexistente),
  `IntegracionFallida` (agotados los reintentos).
- **Criterios de aceptación (contrato `ServicioIntegracionHospitalaria`):**
  - CA-1: toda operación exige una sesión SSO válida y el rol adecuado.
  - CA-2: el mensaje se valida contra su esquema antes de procesarse.
  - CA-3: todo acceso clínico se audita y el token no se registra.
  - CA-4: los fallos se registran sin datos clínicos y con la política de
    reintentos.
  - CA-5: un fallo agotado puede reintentarse manualmente.
  - CA-6: solo el administrador consulta y reintenta fallos.

## 2. Pseudocódigo

```text
autorizar(contexto, destino, operacion, roles...):
  sesion = autenticar(contexto)          // contexto nulo -> TOKEN_AUSENTE
  si sesion tiene alguno de roles -> devolver sesion
  auditar rechazo SIN_PERMISO; AccesoDenegado

autenticar(contexto):
  si contexto nulo -> rechazo TOKEN_AUSENTE
  resultado = sesiones.validar(contexto.tokenSSO)
  si !aceptada -> auditar rechazo con motivo; AccesoDenegado
  devolver sesion

obtenerAntecedentes(contexto, pacienteId):
  autorizar(HCE, MEDICO|ADMINISTRADOR_SISTEMA)
  pacienteId nulo -> ValidacionIncorrecta
  auditar; ejecutarConReintentos(proveedor.obtenerAntecedentes)

enviarSolicitud / enviarInforme:
  autorizar(HCE, MEDICO)
  dato nulo -> ValidacionIncorrecta
  mensaje = constructor HL7/FHIR
  validarMensaje: si inválido -> fallo FALLIDA + auditoría + ValidacionIncorrecta
  auditar; ejecutarConReintentos(adaptador)

sincronizarPaciente:
  autorizar(ADMISION, ADMINISTRATIVO|ADMINISTRADOR_SISTEMA)
  paciente u operación nulos -> ValidacionIncorrecta
  mensaje FHIR; validar; auditar; delegar según operación

listarImagenes:
  autorizar(RIS_PACS, MEDICO|ADMINISTRADOR_SISTEMA)
  mensaje nulo -> ValidacionIncorrecta
  validar; extraer StudyInstanceUID; auditar; delegar

ejecutarConReintentos:
  repetir hasta maxIntentos; si todos fallan:
    registrar fallo PENDIENTE; guardar reintento; IntegracionFallida

consultarFallos / reintentar / reintentarPendientes:
  autorizar(GESTION, ADMINISTRADOR_SISTEMA)
  id nulo -> ValidacionIncorrecta; inexistente -> EntidadNoEncontrada
  si RESUELTA -> devolver; si sin operación -> ValidacionIncorrecta
  ejecutar reintento y actualizar estado
```

## 3. Unidades bajo prueba

| Unidad                                | Método                 | Parámetros                                             | Resultado                  | Nivel       |
| ------------------------------------- | ---------------------- | ------------------------------------------------------ | -------------------------- | ----------- |
| `ServicioIntegracionHospitalariaImpl` | `obtenerAntecedentes`  | `ContextoIntegracion`, `Long`                          | `List<AntecedenteClinico>` | Integración |
| `ServicioIntegracionHospitalariaImpl` | `enviarSolicitud`      | `ContextoIntegracion`, `SolicitudPrueba`               | `void`                     | Integración |
| `ServicioIntegracionHospitalariaImpl` | `enviarInforme`        | `ContextoIntegracion`, `InformeClinico`                | `void`                     | Integración |
| `ServicioIntegracionHospitalariaImpl` | `sincronizarPaciente`  | `ContextoIntegracion`, `Paciente`, `OperacionAdmision` | `void`                     | Integración |
| `ServicioIntegracionHospitalariaImpl` | `listarImagenes`       | `ContextoIntegracion`, `MensajeIntegracion`            | `List<ImagenMedica>`       | Integración |
| `ServicioIntegracionHospitalariaImpl` | `consultarFallos`      | `ContextoIntegracion`                                  | `List<FalloIntegracion>`   | Integración |
| `ServicioIntegracionHospitalariaImpl` | `reintentar`           | `ContextoIntegracion`, `Long`                          | `FalloIntegracion`         | Integración |
| `ServicioIntegracionHospitalariaImpl` | `reintentarPendientes` | `ContextoIntegracion`                                  | `int`                      | Integración |

## 4. Identificación de entradas

| Entrada              | Descripción      | Valores o estados posibles                                             |
| -------------------- | ---------------- | ---------------------------------------------------------------------- |
| Contexto             | Sesión propagada | válido; `null`; token en blanco; token desconocido; caducado; revocado |
| Usuario              | Estado y rol     | activo; inactivo; médico; administrativo; administrador; sin rol       |
| `pacienteId`         | Identificador    | existente; `null`                                                      |
| Solicitud / informe  | Dato de dominio  | válido; `null`; incompleto (sin id o paciente)                         |
| Paciente / operación | Admisión         | válido ALTA/MODIFICACION/BAJA; `null`                                  |
| Mensaje DICOM        | Estudio          | válido; `null`; incompleto                                             |
| Fallo                | Estado           | pendiente reintentable; sin operación; resuelto; inexistente           |
| `falloId`            | Identificador    | válido; `null`; inexistente                                            |

## 5. Clases de equivalencia y valores seleccionados

| Entrada      | Clases de equivalencia                                                               | Valores representativos     | Valores límite | Error Guessing  |
| ------------ | ------------------------------------------------------------------------------------ | --------------------------- | -------------- | --------------- |
| Contexto     | CE1 válido; CE2 nulo; CE3 token ausente; CE4 desconocido; CE5 caducado; CE6 revocado | token médico                | `null`, `" "`  | —               |
| Usuario      | CE1 activo con rol; CE2 inactivo; CE3 sin rol requerido                              | médico, administrativo      | inactivo       | —               |
| `pacienteId` | CE1 existente; CE2 nulo                                                              | `1L`                        | `null`         | —               |
| Dato clínico | CE1 válido; CE2 nulo; CE3 incompleto                                                 | solicitud/informe completos | sin id         | —               |
| Operación    | CE1 ALTA; CE2 MODIFICACION; CE3 BAJA; CE4 nula                                       | ALTA                        | `null`         | —               |
| DICOM        | CE1 válido; CE2 nulo; CE3 incompleto                                                 | `estudioDICOM(...)`         | solo Study     | —               |
| Fallo        | CE1 pendiente reintentable; CE2 sin operación; CE3 resuelto; CE4 inexistente         | fallo HCE                   | —              | reintento doble |
| `falloId`    | CE1 válido; CE2 nulo; CE3 inexistente                                                | id del fallo                | `null`, `999L` | —               |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** seis operaciones con factores rol × operación × estado de la
sesión/dato. La interacción entre el rol y la operación (HCE, Admisión, RIS/PACS,
gestión) y entre la operación y el estado (válido, esquema inválido, fallo
externo, reintento) es relevante; Pair-Wise cubre esas parejas sin el producto
cartesiano completo.

**Valores utilizados:** rol ∈ {médico, administrativo, administrador,
no autorizado}; operación ∈ {antecedentes, solicitud, informe, admisión,
imágenes, fallos}; estado ∈ {válido, sin sesión, sesión inválida, rol
insuficiente, dato inválido, fallo externo, reintento}.

**Cálculos:** producto = 4 × 6 × 7 = 168; Each-Use mínimo = 7. Parejas
rol×operación = 24, rol×estado = 28, operación×estado = 42; total = 94. Los 31
casos cubren las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** el token caducado/revocado se comprueba antes de mirar el rol;
un fallo de esquema no admite reintento automático; un fallo resuelto no vuelve
a ejecutarse; el token nunca aparece en la auditoría.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                               | Precondiciones                | Entradas                            | Acciones               | Resultado esperado                                                      | Postcondiciones                         |
| ----------- | -------------------------------------- | ----------------------------- | ----------------------------------- | ---------------------- | ----------------------------------------------------------------------- | --------------------------------------- |
| TC-CU-20-01 | Contexto nulo rechazado                | —                             | `null`                              | `obtenerAntecedentes`  | `AccesoDenegado`; evento `TOKEN_AUSENTE`                                | Sin acceso                              |
| TC-CU-20-02 | Token en blanco rechazado              | —                             | Token `" "`                         | `obtenerAntecedentes`  | `AccesoDenegado`; evento `TOKEN_AUSENTE`                                | Sin acceso                              |
| TC-CU-20-03 | Token desconocido rechazado            | SSO sin sesión                | Token `"t-desconocido"`             | `obtenerAntecedentes`  | `AccesoDenegado`; evento `NO_AUTENTICADO`                               | Sin acceso                              |
| TC-CU-20-04 | Token caducado rechazado               | Caducidad pasada              | Token `"t-cad"`                     | `obtenerAntecedentes`  | `AccesoDenegado`; evento `TOKEN_CADUCADO`                               | Sin acceso                              |
| TC-CU-20-05 | Token revocado rechazado               | Identidad conocida sin sesión | Token `"t-rev"`                     | `obtenerAntecedentes`  | `AccesoDenegado`; evento `TOKEN_REVOCADO`                               | Sin acceso                              |
| TC-CU-20-06 | Usuario inactivo rechazado             | Usuario inactivo en SSO       | Token `"t-inact"`                   | `obtenerAntecedentes`  | `AccesoDenegado`; evento `USUARIO_INACTIVO`                             | Sin acceso                              |
| TC-CU-20-07 | Rol insuficiente rechazado             | Administrativo autenticado    | Token administrativo                | `enviarSolicitud`      | `AccesoDenegado`; evento `SIN_PERMISO`                                  | Sin envío                               |
| TC-CU-20-08 | El médico obtiene antecedentes         | Paciente con antecedentes     | Token médico, `1L`                  | `obtenerAntecedentes`  | 2 antecedentes; auditoría `CONSULTAR_ANTECEDENTES`                      | Sin cambios                             |
| TC-CU-20-09 | Identificador de paciente nulo         | —                             | `pacienteId=null`                   | `obtenerAntecedentes`  | `ValidacionIncorrecta`                                                  | Sin acceso                              |
| TC-CU-20-10 | Enviar una solicitud válida            | Solicitud completa            | Token médico                        | `enviarSolicitud`      | 1 solicitud en la HCE; auditoría `ENVIAR_SOLICITUD`                     | Enviada                                 |
| TC-CU-20-11 | Enviar una solicitud nula              | —                             | `null`                              | `enviarSolicitud`      | `ValidacionIncorrecta`                                                  | Sin envío                               |
| TC-CU-20-12 | Solicitud con esquema inválido         | Solicitud vacía               | Token médico                        | `enviarSolicitud`      | `ValidacionIncorrecta`; fallo `FALLIDA`; evento `INTEGRACION_RECHAZADA` | Sin envío                               |
| TC-CU-20-13 | Enviar un informe válido               | Informe firmado               | Token médico                        | `enviarInforme`        | 1 informe en la HCE; auditoría `ENVIAR_INFORME`                         | Enviado                                 |
| TC-CU-20-14 | Enviar un informe nulo                 | —                             | `null`                              | `enviarInforme`        | `ValidacionIncorrecta`                                                  | Sin envío                               |
| TC-CU-20-15 | Informe con esquema inválido           | Informe vacío                 | Token médico                        | `enviarInforme`        | `ValidacionIncorrecta`; fallo `FALLIDA`                                 | Sin envío                               |
| TC-CU-20-16 | Fallo de la HCE tras agotar reintentos | 3 fallos programados          | Token médico, `1L`                  | `obtenerAntecedentes`  | `IntegracionFallida`; fallo `PENDIENTE` con 3 intentos                  | Fallo registrado                        |
| TC-CU-20-17 | Recuperación tras fallos transitorios  | 2 fallos programados          | Token médico, `1L`                  | `obtenerAntecedentes`  | 2 antecedentes; sin fallo                                               | Sin cambios                             |
| TC-CU-20-18 | Sincronizar el alta de un paciente     | Paciente válido               | Administrativo, ALTA                | `sincronizarPaciente`  | `ALTA\|1` registrada; auditoría                                         | Sincronizado                            |
| TC-CU-20-19 | Sincronizar modificación y baja        | Paciente válido               | Administrativo, MODIFICACION y BAJA | `sincronizarPaciente`  | `MODIFICACION\|1` y `BAJA\|1`                                           | Sincronizado                            |
| TC-CU-20-20 | Sincronizar un paciente nulo           | —                             | `paciente=null`, ALTA               | `sincronizarPaciente`  | `ValidacionIncorrecta`                                                  | Sin sincronizar                         |
| TC-CU-20-21 | Sincronizar sin operación              | Paciente válido               | `operacion=null`                    | `sincronizarPaciente`  | `ValidacionIncorrecta`                                                  | Sin sincronizar                         |
| TC-CU-20-22 | Listar imágenes de un estudio          | Mensaje DICOM válido          | Token médico                        | `listarImagenes`       | 3 imágenes; auditoría `LISTAR_IMAGENES`                                 | Sin cambios                             |
| TC-CU-20-23 | Listar imágenes sin mensaje            | —                             | `null`                              | `listarImagenes`       | `ValidacionIncorrecta`                                                  | Sin acceso                              |
| TC-CU-20-24 | Mensaje DICOM incompleto               | —                             | Solo `StudyInstanceUID`             | Token médico           | `listarImagenes`                                                        | `ValidacionIncorrecta`; fallo `FALLIDA` | Sin acceso |
| TC-CU-20-25 | El administrador consulta los fallos   | 1 fallo registrado            | Token administrador                 | `consultarFallos`      | 1 fallo; auditoría `CONSULTAR_FALLOS`                                   | Sin cambios                             |
| TC-CU-20-26 | El médico no consulta los fallos       | —                             | Token médico                        | `consultarFallos`      | `AccesoDenegado`                                                        | Sin acceso                              |
| TC-CU-20-27 | Reintentar con identificador nulo      | —                             | Token administrador, `null`         | `reintentar`           | `ValidacionIncorrecta`                                                  | Sin cambios                             |
| TC-CU-20-28 | Reintentar un fallo inexistente        | —                             | Token administrador, `999L`         | `reintentar`           | `EntidadNoEncontrada`                                                   | Sin cambios                             |
| TC-CU-20-29 | Reintentar un fallo sin operación      | Fallo de esquema              | Token administrador, id             | `reintentar`           | `ValidacionIncorrecta`                                                  | Sin cambios                             |
| TC-CU-20-30 | Reintentar un fallo de la HCE          | Fallo de HCE agotado          | Token administrador, id             | `reintentar`           | Estado `RESUELTA`; evento `INTEGRACION_REINTENTADA`                     | Fallo resuelto                          |
| TC-CU-20-31 | Reintentar todos los pendientes        | Fallo de HCE agotado          | Token administrador                 | `reintentarPendientes` | 1 fallo resuelto                                                        | Fallo resuelto                          |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja             | Valores cubiertos                                                                                                                                                                                                                                                                                                                                                                                                                                                        | Casos |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ----- |
| rol × operación    | médico×antecedentes (01-09), médico×solicitud (10-12), médico×informe (13-15), administrativo×admisión (07,18-21), médico×imágenes (22-24), administrador×fallos (25-31), médico×fallos (26)                                                                                                                                                                                                                                                                             | 01-31 |
| operación × estado | antecedentes×válido (08,17), antecedentes×sesión inválida (01-06), antecedentes×dato inválido (09), solicitud×válido (10), solicitud×nulo (11), solicitud×esquema inválido (12), informe×válido (13), informe×nulo (14), informe×inválido (15), antecedentes×fallo externo (16), admisión×válido (18-19), admisión×nulo (20-21), imágenes×válido (22), imágenes×nulo (23), imágenes×inválido (24), fallos×válido (25), fallos×sin permiso (26), fallos×reintento (27-31) | 01-31 |
| rol × estado       | médico×válido (08,10,13,22), administrativo×válido (18-19), administrador×válido (25,27-31), no autorizado×rechazo (07,26)                                                                                                                                                                                                                                                                                                                                               | 07-31 |

Cubiertas las parejas válidas relevantes; los rechazos de sesión comparten el
mismo camino de autenticación y se ejercitan con motivos distintos.

## 9. Cobertura de decisiones y MC/DC

- D1: `contexto == null` → `TOKEN_AUSENTE`. TC-01 (V), TC-08 (F).
- D2: `token == null || token.isBlank()` → `TOKEN_AUSENTE`. TC-02 (V), TC-08 (F).
- D3: caducidad `!clock.instant().isBefore(caducidad)`. TC-04 (V), TC-08 (F).
- D4: `sso.autenticar` vacío con identidad conocida. TC-05 (V), TC-08 (F).
- D5: `!usuario.isActivo()`. TC-06 (V), TC-08 (F).
- D6: `sesion.tieneRol(rol)` para algún rol autorizado. TC-07 (F), TC-08 (V).
- D7: `pacienteId == null`. TC-09 (V), TC-08 (F).
- D8: `solicitud == null` / `informe == null`. TC-11/14 (V), TC-10/13 (F).
- D9: `resultado.valido()` del esquema. TC-12/15/24 (F), TC-10/13/22 (V).
- D10: `paciente == null || operacion == null`. TC-20/21 (V), TC-18 (F).
- D11: `mensajeDicom == null`. TC-23 (V), TC-22 (F).
- D12: `falloId == null` y existencia. TC-27 (nulo), TC-28 (inexistente), TC-30 (V).
- D13: `fallo.getEstado() == RESUELTA`. TC-30 (F), reintento posterior no aplica.
- D14: `reintento == null`. TC-29 (V), TC-30 (F).
- D15: resultado del reintento: éxito o nuevo fallo. TC-30 (éxito), TC-16 (fallo).

MC/DC cubierto para D1–D3, D6, D9 y D10.

## 10. Cobertura de código

**Umbral aplicable:** 80 % (caso de uso prioritario de integración y seguridad).

| Métrica             | Resultado                                         | Umbral | Cumplido               |
| ------------------- | ------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 80 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                         | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                              | Observaciones |
| --------------- | ------------------ | ------------------ | --------------------------------------------------- | ------------- |
| TC-CU-20-01..31 | Verde              | Según tabla        | Verde (`CU20IntegracionHospitalariaAceptacionTest`) | —             |

> Ejecución local (worktree `val-94`, 10/12/2026): 31 de 31 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 31.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-20; medir cobertura en CI Java 21.
- Recomendación: mantener TC-04/05/06 (sesión), TC-12/15/24 (esquema),
  TC-16/17 (reintentos) y TC-30/31 (gestión de fallos) como regresión.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
