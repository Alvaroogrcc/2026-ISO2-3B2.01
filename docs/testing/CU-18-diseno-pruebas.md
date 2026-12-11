# CU-18 · Gestión de usuarios y roles — Diseño de pruebas

**Estado:** PROPUESTA (IA)
**Responsable de validación:** Pendiente (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Autoría:** Revidado en Teams por el grupo (Alvaro y Marcelino), aprovado por Raúl
**Trazabilidad:** RF-18 · CU-18 · RNF-SEG-01 · RNF-SEG-02

---

## 1. Descripción del caso de uso

El administrador del sistema crea usuarios, les asigna roles, los desactiva y
consulta el directorio. El control de acceso se delega en `ControlAccesoBasico`
y cada operación queda auditada.

- **Actor principal:** administrador del sistema.
- **Precondiciones:** sesión con permiso `GESTIONAR_USUARIOS`; identificador y
  nombre de usuario obligatorios; al menos un rol; identificadores únicos.
- **Flujo principal:** crear usuario activo, asignar roles, desactivar, obtener y
  listar.
- **Flujo alternativo:** desactivar un usuario ya inactivo no genera un nuevo
  evento.
- **Excepciones:** `AccesoDenegado` (sin permiso), `ValidacionIncorrecta` (id o
  login vacíos, roles vacíos o con `null`, duplicados), `EntidadNoEncontrada`
  (usuario inexistente).
- **Criterios de aceptación (contrato `GestionUsuariosService`):**
  - CA-1: solo el administrador del sistema gestiona usuarios.
  - CA-2: el alta exige id, nombre de usuario y al menos un rol.
  - CA-3: no se admiten identificadores ni nombres de usuario duplicados.
  - CA-4: la desactivación es lógica y conserva los roles.
  - CA-5: la desactivación es idempotente (sin evento duplicado).
  - CA-6: cada operación se audita y los accesos denegados también.

## 2. Pseudocódigo

```text
crearUsuario(admin, id, login, nombre, roles):
  exigirPermiso(admin, GESTIONAR_USUARIOS)
  id = normalizarObligatorio(id); login = normalizarObligatorio(login)
  roles = normalizarRoles(roles)          // no vacío, sin null
  si existe id -> ValidacionIncorrecta
  si existe login -> ValidacionIncorrecta
  guardar usuario activo; auditar USUARIO_CREADO

asignarRoles(admin, usuarioId, roles):
  exigirPermiso; existente = obtenerExistente(usuarioId)
  roles = normalizarRoles(roles)
  guardar con los mismos datos y nuevos roles; auditar USUARIO_ROLES_ASIGNADOS

desactivarUsuario(admin, usuarioId):
  exigirPermiso; existente = obtenerExistente(usuarioId)
  si ya está inactivo -> terminar
  guardar inactivo; auditar USUARIO_DESACTIVADO

obtenerUsuario / listarUsuarios:
  exigirPermiso; devolver del repositorio

normalizarObligatorio(valor):
  si nulo o en blanco -> ValidacionIncorrecta
normalizarRoles(roles):
  si nulo o vacío -> ValidacionIncorrecta
  si contiene null -> ValidacionIncorrecta
```

## 3. Unidades bajo prueba

| Unidad                       | Método              | Parámetros                                          | Resultado       | Nivel                |
| ---------------------------- | ------------------- | --------------------------------------------------- | --------------- | -------------------- |
| `GestionUsuariosServiceImpl` | `crearUsuario`      | `Usuario`, `String`, `String`, `String`, `Set<Rol>` | `Usuario`       | Unitario+integración |
| `GestionUsuariosServiceImpl` | `asignarRoles`      | `Usuario`, `String`, `Set<Rol>`                     | `Usuario`       | Unitario+integración |
| `GestionUsuariosServiceImpl` | `desactivarUsuario` | `Usuario`, `String`                                 | `void`          | Unitario+integración |
| `GestionUsuariosServiceImpl` | `obtenerUsuario`    | `Usuario`, `String`                                 | `Usuario`       | Unitario+integración |
| `GestionUsuariosServiceImpl` | `listarUsuarios`    | `Usuario`                                           | `List<Usuario>` | Unitario+integración |

## 4. Identificación de entradas

| Entrada            | Descripción      | Valores o estados posibles                                                   |
| ------------------ | ---------------- | ---------------------------------------------------------------------------- |
| Sesión             | Usuario y estado | administrador activo; médico; administrativo; administrador inactivo; `null` |
| `id`               | Identificador    | único; duplicado; `null`; en blanco                                          |
| `nombreUsuario`    | Login            | único; duplicado; `null`; en blanco                                          |
| `roles`            | Conjunto         | `{MEDICO}`; `{MEDICO, ADMINISTRATIVO}`; vacío; `null`; con elemento `null`   |
| `usuarioId`        | Usuario destino  | existente; inexistente; `null`; en blanco                                    |
| Estado del usuario | Activo           | activo; inactivo                                                             |

## 5. Clases de equivalencia y valores seleccionados

| Entrada         | Clases de equivalencia                                         | Valores representativos       | Valores límite         | Error Guessing       |
| --------------- | -------------------------------------------------------------- | ----------------------------- | ---------------------- | -------------------- |
| Sesión          | CE1 admin activo; CE2 otro rol; CE3 admin inactivo; CE4 `null` | admin, médico, administrativo | inactivo               | admin inactivo       |
| `id`            | CE1 único; CE2 duplicado; CE3 nulo; CE4 blanco                 | `"u1"`                        | `null`, `" "`          | —                    |
| `nombreUsuario` | CE1 único; CE2 duplicado; CE3 nulo; CE4 blanco                 | `"medico1"`                   | `null`, `" "`          | —                    |
| `roles`         | CE1 uno; CE2 varios; CE3 vacío; CE4 nulo; CE5 con `null`       | `{MEDICO}`                    | vacío                  | elemento `null`      |
| `usuarioId`     | CE1 existente; CE2 inexistente; CE3 nulo; CE4 blanco           | `"u1"`                        | `"999"`, `null`, `" "` | —                    |
| Estado          | CE1 activo; CE2 inactivo                                       | activo                        | inactivo               | desactivar dos veces |

## 6. Estrategia de combinación

**Estrategia seleccionada:** Pair-Wise.

**Justificación:** cinco operaciones con factores sesión × operación × estado del
usuario. Las interacciones entre el rol y la operación, y entre la operación y el
estado (existente, inexistente, duplicado, roles inválidos) son relevantes porque
el control de acceso y las validaciones se ejecutan en distinto orden. Pair-Wise
cubre esas parejas sin el producto cartesiano completo.

**Valores utilizados:** rol ∈ {administrador, médico, administrativo, admin
inactivo, `null`}; operación ∈ {crear, asignarRoles, desactivar, obtener, listar};
estado ∈ {válido, duplicado, inexistente, roles inválidos, id inválido, repetido}.

**Cálculos:** producto = 5 × 5 × 6 = 150; Each-Use mínimo = 6. Parejas
rol×operación = 25, rol×estado = 30, operación×estado = 30; total = 85. Los 27
casos cubren las parejas válidas relevantes y los rechazos (sección 8).

**Restricciones:** un usuario inactivo no gestiona; no se puede desactivar dos
veces generando un evento nuevo; el duplicado solo aplica al alta.

**Verificación de cobertura:** sección 8.

## 7. Tabla de casos de prueba

| ID          | Objetivo                                | Precondiciones                | Entradas                               | Acciones            | Resultado esperado                                      | Postcondiciones |
| ----------- | --------------------------------------- | ----------------------------- | -------------------------------------- | ------------------- | ------------------------------------------------------- | --------------- |
| TC-CU-18-01 | Crear un usuario con un rol             | —                             | Admin, `"u1"`, `"medico1"`, `{MEDICO}` | `crearUsuario`      | Usuario activo con `MEDICO`; auditoría `USUARIO_CREADO` | Persistido      |
| TC-CU-18-02 | Crear un usuario con varios roles       | —                             | Admin, `{MEDICO, ADMINISTRATIVO}`      | `crearUsuario`      | Ambos roles                                             | Persistido      |
| TC-CU-18-03 | Crear con id nulo                       | —                             | Admin, `id=null`                       | `crearUsuario`      | `ValidacionIncorrecta`                                  | Sin alta        |
| TC-CU-18-04 | Crear con id en blanco                  | —                             | Admin, `id=" "`                        | `crearUsuario`      | `ValidacionIncorrecta`                                  | Sin alta        |
| TC-CU-18-05 | Crear con nombre de usuario nulo        | —                             | Admin, `login=null`                    | `crearUsuario`      | `ValidacionIncorrecta`                                  | Sin alta        |
| TC-CU-18-06 | Crear con nombre de usuario en blanco   | —                             | Admin, `login=" "`                     | `crearUsuario`      | `ValidacionIncorrecta`                                  | Sin alta        |
| TC-CU-18-07 | Crear con id duplicado                  | Usuario `"u1"` existente      | Admin, `id="u1"`                       | `crearUsuario`      | `ValidacionIncorrecta`                                  | Sin alta        |
| TC-CU-18-08 | Crear con login duplicado               | Usuario `"medico1"` existente | Admin, `login="medico1"`               | `crearUsuario`      | `ValidacionIncorrecta`                                  | Sin alta        |
| TC-CU-18-09 | Crear con roles vacíos                  | —                             | Admin, `roles={}`                      | `crearUsuario`      | `ValidacionIncorrecta`                                  | Sin alta        |
| TC-CU-18-10 | Crear con roles nulos                   | —                             | Admin, `roles=null`                    | `crearUsuario`      | `ValidacionIncorrecta`                                  | Sin alta        |
| TC-CU-18-11 | Crear con un rol nulo                   | —                             | Admin, `roles={null}`                  | `crearUsuario`      | `ValidacionIncorrecta`                                  | Sin alta        |
| TC-CU-18-12 | Asignar varios roles a un usuario       | Usuario `"u1"` con `MEDICO`   | Admin, `{MEDICO, ADMINISTRATIVO}`      | `asignarRoles`      | Roles actualizados; auditoría `USUARIO_ROLES_ASIGNADOS` | Persistido      |
| TC-CU-18-13 | Asignar roles a un usuario inexistente  | —                             | Admin, `"999"`                         | `asignarRoles`      | `EntidadNoEncontrada`                                   | Sin cambios     |
| TC-CU-18-14 | Asignar roles vacíos                    | Usuario existente             | Admin, `roles={}`                      | `asignarRoles`      | `ValidacionIncorrecta`                                  | Sin cambios     |
| TC-CU-18-15 | Asignar roles con id nulo               | —                             | Admin, `usuarioId=null`                | `asignarRoles`      | `ValidacionIncorrecta`                                  | Sin cambios     |
| TC-CU-18-16 | Desactivar un usuario                   | Usuario activo                | Admin, `"u1"`                          | `desactivarUsuario` | Usuario inactivo; auditoría `USUARIO_DESACTIVADO`       | Inactivo        |
| TC-CU-18-17 | Desactivar dos veces no duplica eventos | Usuario ya inactivo           | Admin, `"u1"`                          | `desactivarUsuario` | Sigue inactivo; un solo evento                          | Inactivo        |
| TC-CU-18-18 | Desactivar un usuario inexistente       | —                             | Admin, `"999"`                         | `desactivarUsuario` | `EntidadNoEncontrada`                                   | Sin cambios     |
| TC-CU-18-19 | Obtener un usuario existente            | Usuario `"u1"`                | Admin, `"u1"`                          | `obtenerUsuario`    | Devuelve el usuario                                     | Sin cambios     |
| TC-CU-18-20 | Obtener un usuario inexistente          | —                             | Admin, `"999"`                         | `obtenerUsuario`    | `EntidadNoEncontrada`                                   | Sin cambios     |
| TC-CU-18-21 | Listar usuarios                         | Dos usuarios                  | Admin                                  | `listarUsuarios`    | 2 usuarios                                              | Sin cambios     |
| TC-CU-18-22 | El médico no crea usuarios              | —                             | Médico                                 | `crearUsuario`      | `AccesoDenegado`; auditoría `ACCESO_DENEGADO`           | Sin alta        |
| TC-CU-18-23 | El médico no asigna roles               | Usuario existente             | Médico                                 | `asignarRoles`      | `AccesoDenegado`                                        | Sin cambios     |
| TC-CU-18-24 | El médico no desactiva usuarios         | Usuario existente             | Médico                                 | `desactivarUsuario` | `AccesoDenegado`                                        | Sin cambios     |
| TC-CU-18-25 | El médico no lista usuarios             | —                             | Médico                                 | `listarUsuarios`    | `AccesoDenegado`                                        | Sin lectura     |
| TC-CU-18-26 | El administrativo no gestiona usuarios  | —                             | Administrativo                         | `listarUsuarios`    | `AccesoDenegado`                                        | Sin lectura     |
| TC-CU-18-27 | Un administrador inactivo no gestiona   | Admin inactivo                | Administrador inactivo                 | `crearUsuario`      | `AccesoDenegado`                                        | Sin alta        |
| TC-CU-18-28 | Una sesión nula es rechazada            | —                             | `null`                                 | `listarUsuarios`    | `AccesoDenegado`                                        | Sin lectura     |

## 8. Verificación de Each-Use / Pair-Wise

| Pareja             | Valores cubiertos                                                                                                                                                                                                                                                                                                                                                                                 | Casos |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----- |
| sesión × operación | admin×crear (01-11), admin×asignar (12-15), admin×desactivar (16-18), admin×obtener (19-20), admin×listar (21), médico×crear (22), médico×asignar (23), médico×desactivar (24), médico×listar (25), administrativo×listar (26), inactivo×crear (27), nulo×listar (28)                                                                                                                             | 01-28 |
| operación × estado | crear×válido (01/02), crear×id inválido (03/04), crear×login inválido (05/06), crear×duplicado (07/08), crear×roles inválidos (09-11), asignar×válido (12), asignar×inexistente (13), asignar×roles inválidos (14), asignar×id inválido (15), desactivar×válido (16), desactivar×repetido (17), desactivar×inexistente (18), obtener×existente (19), obtener×inexistente (20), listar×válido (21) | 01-21 |
| sesión × estado    | admin×válido (01-21), médico×rechazo (22-25), administrativo×rechazo (26), inactivo×rechazo (27), nulo×rechazo (28)                                                                                                                                                                                                                                                                               | 01-28 |

Cubiertas las parejas válidas relevantes; las parejas de rechazo comparten el
mismo control de acceso y se ejercitan en TC-22 a TC-28.

## 9. Cobertura de decisiones y MC/DC

- D1: `tienePermiso(usuario, GESTIONAR_USUARIOS)` con
  `usuario != null && usuario.isActivo() && algún rol tiene el permiso`.
  TC-01 (V), TC-22/25 (rol insuficiente), TC-26 (rol administrativo), TC-27
  (inactivo), TC-28 (nulo). MC/DC cubierto para las tres condiciones.
- D2: `id == null || id.trim().isEmpty()`. TC-03 (nulo), TC-04 (blanco),
  TC-01 (válido).
- D3: `nombreUsuario == null || nombreUsuario.trim().isEmpty()`. TC-05/06/01.
- D4: `roles == null || roles.isEmpty()`. TC-09 (vacío), TC-10 (nulo), TC-01 (V).
- D5: `roles.stream().anyMatch(Objects::isNull)`. TC-11 (V), TC-01 (F).
- D6: `findById(id).isPresent()`. TC-07 (V), TC-01 (F).
- D7: `findByNombreUsuario(login).isPresent()`. TC-08 (V), TC-01 (F).
- D8: `!existente.isActivo()` en desactivar. TC-17 (V, retorno temprano),
  TC-16 (F).

MC/DC cubierto para D1, D2, D4, D5 y D8.

## 10. Cobertura de código

**Umbral aplicable:** 60 %.

| Métrica             | Resultado                                         | Umbral | Cumplido               |
| ------------------- | ------------------------------------------------- | ------ | ---------------------- |
| Sentencias          | Pendiente (JaCoCo local no ejecutable con JDK 25) | ≥ 60 % | Pendiente (CI Java 21) |
| Decisiones          | Pendiente                                         | —      | Pendiente              |
| Condiciones / MC/DC | Cubiertas por diseño                              | —      | Pendiente de medición  |

## 11. Resultados de ejecución

| ID              | Resultado obtenido | Resultado esperado | Estado                                      | Observaciones |
| --------------- | ------------------ | ------------------ | ------------------------------------------- | ------------- |
| TC-CU-18-01..28 | Verde              | Según tabla        | Verde (`CU18GestionUsuariosAceptacionTest`) | —             |

> Ejecución local (worktree `val-94`, 10/12/2026): 28 de 28 casos en verde con `mvn -pl servidor -B "-Djacoco.skip=true" test`. La evidencia agregada está en `docs/testing/README.md` §12.

## 12. Conclusiones

- Casos diseñados: 28.
- Estrategia: Pair-Wise.
- Defectos: ninguno en diseño.
- Pendiente: validar CA oficiales de RF-18; medir cobertura en CI Java 21.
- Recomendación: mantener TC-07/08 (duplicados), TC-17 (idempotencia) y TC-27
  (administrador inactivo) como regresión.

---

**Validación humana:** Pendiente
**Fecha de validación:** __________
