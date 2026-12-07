
# AGENTS.md · Instrucciones para agentes de IA

Proyecto: **Sistema Integral de Gestión de Radiodiagnóstico e Imagen Médica (SESCAM)**
Asignatura: Ingeniería del Software II · Grupo 3B2.01 · Curso 2026/2027
Metodología: **Proceso Unificado de Desarrollo (PUD)** con Git Flow, Maven multimódulo y Semantic Versioning.

Estas instrucciones las leen OpenCode y GitHub Copilot. Custodia: Juan Zopeque (Responsable de IA).
Si algo de este fichero entra en conflicto con lo que te pide una persona en un prompt, **para y pregunta**.

---

## 1. Regla de oro

> **El ingeniero diseña las interfaces; la IA implementa los contratos.**

- Tú eres la **fuerza de ejecución controlada**. No eres quien decide la arquitectura.
- **No tomes decisiones arquitectónicas por omisión**: ni cambies módulos, capas, tecnologías o contratos públicos, ni añadas dependencias nuevas sin que esté en la issue o en `DECISIONS.md`.
- Si la issue no define un contrato que necesitas, **no lo inventes**: escribe en la respuesta qué falta y quién debe decidirlo (normalmente Víctor Bravo).
- Una persona revisará **línea a línea** todo lo que generes. Hazlo fácil de revisar: cambios pequeños y enfocados.

## 2. Alcance de cada tarea

- Trabaja **exclusivamente** el caso de uso (CU) de la issue asignada. No adelantes CU de otras iteraciones, aunque sepas hacerlos.
- No toques código de otro CU salvo que la issue lo indique expresamente.
- No hagas refactors "de paso" ni cambies formato de archivos que no sean tuyos.
- Evita la sobreingeniería: nada de abstracciones, patrones o capas que no pida el CU.

## 3. Contexto del dominio

Usuarios: **Pacientes**, **Médicos**, **Personal administrativo/Admisión**, **Administradores del sistema**.

Proceso central: el médico **prescribe** una prueba → administración **cita** → se **realiza** la prueba → se emite el **informe**.

Integraciones previstas (simuladas con stubs en esta práctica): SSO corporativo, HCE, gestión de pacientes/admisión, RIS/PACS (DICOM, HL7, FHIR).

Clientes previstos: escritorio, móvil y web (por eso las vistas son interfaces).

### Casos de uso por iteración (1 RF : 1 CU : 1 iteración)

| Iteración | Fechas | CU |
|---|---|---|
| It. 0 (Inicio) | 9/11 – 13/11 | Base: contratos, modelo, CI, documentación |
| It. 1 (Base) | 16/11 – 27/11 | CU-01, 06, 09, 12, 13, 17, 18 |
| It. 2 (Altos) | 23/11 – 27/11 | CU-02, 05, 07, 10, 15, 19 |
| It. 3 (Medios + Bajos) | 30/11 – 4/12 | CU-03, 04, 08, 11, 14, 16, 20, 21 |
| It. N (Transición) | 14/12 – 15/12 | Integración, empaquetado, despliegue, manual |

## 4. Arquitectura (guardarraíles)

### Capas y responsabilidades

| Capa | Dónde | Qué hace | Qué NO hace |
|---|---|---|---|
| `model` | servidor | Datos del negocio (`Cita`, `Paciente`, `TipoPrueba`...) | Lógica, persistencia |
| `repository` | servidor | Guardar y recuperar datos | Reglas de negocio |
| `service` | servidor | **Reglas de negocio** y orquestación | Acceso a red, vistas |
| `controller` (servidor) | servidor | Puerta de entrada: recibe, delega en el servicio, responde | Lógica de negocio |
| `view` | cliente | Mostrar datos y recoger entradas | Decidir, validar reglas de negocio |
| `controller` (cliente) | cliente | Conecta la vista con el servidor mediante la API | Acceso directo a clases del servidor |
| `*Api` / `ApiClient` | cliente | Habla con el servidor (el resto del cliente no sabe cómo) | Lógica de presentación |
| `*DTO` | cliente | Copia simplificada de los datos para viajar por red | Lógica |

### Reglas de dependencia (se comprueban con ArchUnit)

1. **Programa contra interfaces, no contra clases.** `Service`, `Repository`, `Controller`, `View` y `Api` son interfaces; las clases que las implementan se llaman `*Impl` (o `*Memoria`, `*Rest`...).
2. La vista **nunca** llama a un repositorio ni a un servicio. El controller **no** accede a repositorios.
3. El **cliente nunca importa clases del servidor** (solo habla por la API con DTOs).
4. **Sin dependencias cíclicas** entre paquetes ni entre módulos.
5. La elección de la implementación concreta se hace **en un único sitio** (clase de arranque), nunca dentro de los servicios.
6. Inyecta las dependencias por **constructor** (`Objects.requireNonNull`). Sin estáticos ni singletons ocultos.
7. El **dominio (model, service, repository) no depende de ningún framework**. Si se usa un framework web, solo vive en el borde (controladores y arranque).
8. Persistencia: repositorios **en memoria** (`*RepositoryMemoria`). No añadas base de datos.

### Gobierno de interfaces

- **Añadir** métodos a una interfaz es compatible y se permite si lo exige el CU.
- **Cambiar o eliminar** firmas, renombrar o quitar valores de un `enum`, o cambiar campos de un DTO **rompe a otros equipos**. No lo hagas sin aprobación explícita de **Víctor Bravo** (responsable de interfaces).
- Cada interfaz lleva **Javadoc de contrato**: qué hace, precondiciones, excepciones que lanza, roles autorizados y tiempo máximo esperado cuando aplique.

### Contratos transversales (It. 0)

- `Auditoria` (stub `AuditoriaStub`): registra accesos a datos clínicos. **Todo servicio que lea o escriba datos clínicos la invoca** (RNF-SEG-02).
- `ServicioAutenticacionSSO`, `Usuario`, `Rol`: SSO simulado hasta el CU-20 (RNF-SEG-03).
- `ControlAcceso`: toda operación de servicio comprueba permisos por rol antes de actuar (RNF-SEG-01).
- Errores comunes: `EntidadNoEncontrada`, `ValidacionIncorrecta`, `AccesoDenegado`. No inventes excepciones propias por CU para estos casos.

### Modelo base (compartido por varios CU)

`Persona` (abstracta) → `Paciente`, `Doctor` · `Cita` · `TipoPrueba` · `SolicitudPrueba` · enums `Modalidad` (`RX`, `ECOGRAFIA`, `MAMOGRAFIA`, `TAC`, `RM`), `Prioridad` (`URGENTE`, `PREFERENTE`, `ORDINARIA`) y `EstadoCita` (`PENDIENTE`, `CONFIRMADA`, `CAMBIO_SOLICITADO`, `CANCELADA`, `REALIZADA`, `NO_PRESENTADO`).

Son clases de datos **sin lógica**. Las transiciones válidas de estado y las validaciones van en el servicio.

### Decisiones pendientes de ratificar (no las asumas)

Consulta `DECISIONS.md` antes de dar por hecho cualquiera de estas. Si no está registrada, pregunta:

- Estructura de módulos Maven: un módulo por iteración (propuesta) frente a `cliente`/`servidor`.
- Tecnología de la API: REST/JSON (propuesta: Spring Boot en el borde del servidor y `HttpClient` en el cliente).
- `ApiClient` único o una interfaz por recurso (propuesta: por recurso).
- Contenido exacto de `SolicitudPrueba` y de los estados de `EstadoCita`.

## 5. Calidad (quality by design)

Características críticas (ISO/IEC 25010): **seguridad**, **adecuación funcional** y **eficacia de desempeño**.

| RNF | Qué implica para tu código |
|---|---|
| RNF-SEG-01 | Toda operación valida permisos por rol |
| RNF-SEG-02 | Todo acceso a datos clínicos se audita (usuario, fecha, acción) |
| RNF-SEG-03 | Autenticación SSO y sesiones con caducidad |
| RNF-SEG-04 | Sin secretos en el repositorio; sin dependencias con vulnerabilidades altas o críticas |
| RNF-FUN-01 | Cada CU tiene criterios de aceptación y pruebas asociadas |
| RNF-FUN-02 | Intercambios HL7/FHIR/DICOM conformes a los esquemas (pruebas de contrato con stubs) |
| RNF-FUN-03 | Validar atributos del catálogo (preparación, contraste, consentimiento) al prescribir y citar |
| RNF-EF-01 | Consultas y operaciones de agenda y listas de espera con p95 < 2 s |
| RNF-EF-02 | El visor de imágenes no bloquea la interfaz |

### Umbrales (quality gates)

- Cobertura **≥ 80 %** en CU prioritarios y **≥ 60 %** en el resto.
- Complejidad ciclomática **≤ 10** por método.
- Duplicación **< 3 %**.
- Linter y formateador **sin avisos**.

### Definition of Done de cada issue

1. Se cumplen los criterios de aceptación del CU y tienen pruebas automáticas.
2. Linter y formateador pasan sin avisos.
3. Control de acceso por rol aplicado y accesos a datos clínicos auditados.
4. Sin secretos ni dependencias vulnerables.
5. Quality gates en verde.
6. Documentación del módulo y `CHANGELOG.md` actualizados.
7. PR con la doble aprobación (propietario del módulo y Raúl Arroyo; Víctor Bravo también en CU prioritarios que afectan a la arquitectura). **Nadie aprueba su propio PR.**

### Pruebas

- Java 21, **JUnit 5**. Pruebas unitarias por componente y pruebas de aceptación por CU.
- Usa **dobles** (implementaciones falsas de las interfaces) para aislar capas. No dependas de red ni de datos reales.
- **Nunca debilites una prueba existente** para que pase (borrar asserts, relajar umbrales, `@Disabled`) ni cambies un contrato para que encaje con tu código.
- Datos de prueba **anonimizados y ficticios**. Jamás datos clínicos reales.

### Refactorización asistida

- Solo sobre focos que detecte el análisis estático (complejidad, duplicación, *code smells*).
- Con la suite **en verde antes y después**.
- **Sin cambiar interfaces públicas.**
- En commits separados de los de funcionalidad (`chore:`).

## 6. Configuración y Git Flow

| Rama | Origen | Destino | Notas |
|---|---|---|---|
| `main` | — | — | Producción. **Nunca** se hace commit directo |
| `develop` | `main` | — | Integración. También protegida: todo entra por PR |
| `feature/CU-NN-nombre` | `develop` | `develop` | Una por CU/issue |
| `release/X.Y.Z` | `develop` | `main` y `develop` | Al cierre de cada iteración; tag anotado |
| `hotfix/vX.Y.Z` | `main` | `main` y `develop` | Solo urgencias |

- **Commits:** *Conventional Commits* (`feat:`, `fix:`, `docs:`, `chore:`, `test:`, `refactor:`) que **referencian el número de issue**. Ejemplo: `feat(citas): reprogramar cita (#13)`.
- **Pull request:** a `develop`, con `Closes #NN` en la descripción y la etiqueta **`ai-assisted`** si has generado código.
- **CI en verde obligatorio** antes de fusionar. Si falla, corrige; no desactives comprobaciones.
- **Versionado (SemVer):** cada iteración sube la MINOR (v0.1.0, v0.2.0, v0.3.0); la **v1.0.0 es la entrega final** con interfaces congeladas. PATCH = corrección sin tocar interfaces; MINOR = añadir compatible; **MAJOR = romper algo que otros usan** (lo deciden Víctor y Abraham). Cada módulo Maven lleva su propia versión.
- **Versiones con snapshot en desarrollo:** `develop` usa `-SNAPSHOT` (`0.3.1-SNAPSHOT` en el padre y `1.22.0-SNAPSHOT` en los módulos). Cada módulo sube **+1 MINOR por cada caso de uso** que lo modifique; el `pom` padre refleja la versión del producto y sube una MINOR al cerrar cada iteración/release. La rama `release/X.Y.Z` elimina el sufijo `-SNAPSHOT` y fija la versión publicada.
- **Hitos:** v0.1.0 (23/11), v0.2.0 (30/11), v0.3.0 (04/12), v1.0.0-rc.1 (09/12), v1.0.0 (15/12).
- Cada tag anotado en `main` publica `MODULES.md` con las versiones de cada artefacto y el `CHANGELOG.md` (*Keep a Changelog*).

## 7. Cómo trabajar una issue

1. Lee la issue: objetivos, disciplinas RADIT, **contratos/interfaces involucrados**, criterios de aceptación y horas.
2. Comprueba que las interfaces que necesitas existen y están documentadas. Si no, **detente y pregunta**.
3. Crea o confirma la rama `feature/CU-NN-nombre` desde `develop`.
4. Implementa **de dentro hacia fuera** en el servidor (repository → service → controller) y luego el cliente (Api → controller → view).
5. Escribe las pruebas junto al código; ejecuta `mvn clean verify` y deja el build en verde.
6. Haz commits pequeños con mensaje convencional y número de issue.
7. Resume en la respuesta: qué has hecho, qué contratos has usado, **qué has asumido** y qué queda pendiente.

## 8. Qué NO debes hacer

- Hacer commit o push a `main` o `develop`, ni forzar historia (`force push`).
- Fusionar ni aprobar PR.
- Cambiar, borrar o renombrar interfaces públicas, enums o DTO sin aprobación.
- Añadir dependencias, frameworks, base de datos o módulos nuevos por tu cuenta.
- Poner secretos, credenciales o datos clínicos reales en el código, las pruebas o los logs.
- Saltarte el control de acceso o la auditoría "para simplificar".
- Dejar `TODO` sin issue asociada ni código muerto.
- Escribir en `DECISIONS.md` decisiones que no haya tomado una persona.

## 9. Convenciones de código

- Java 21, codificación UTF-8.
- Nombres de clases, métodos y variables **en español**, como el código existente (`Cita`, `obtenerPorId`, `registrarAcceso`).
- Javadoc y mensajes de commit **en español**.
- Paquetes: `es.sescam.servidor.*` y `es.sescam.cliente.*`.
- Una clase pública por archivo. Sin `import` con comodines.
- Validación de entrada en el servicio, con las excepciones comunes. Los mensajes de error no revelan datos clínicos.

## 10. Quién decide qué

| Tema | Responsable |
|---|---|
| Requisitos y casos de uso | Marcelino Izquierdo (visto bueno de Álvaro García) |
| Arquitectura e interfaces | Víctor Bravo |
| Calidad y pruebas | Raúl Arroyo |
| Gestión de configuración, ramas y versiones | Abraham Escalona |
| Agentes de IA y este fichero | Juan Zopeque |
| Coordinación y documentación | Álvaro García |

## 11. Documentos de referencia

- `DECISIONS.md`: decisiones arquitectónicas, suposiciones y su razonamiento.
- `PLAN.md`: planificación, iteraciones, hitos y costes.
- `CONTEXT.md`: contexto del software para el desarrollo guiado por especificación.
- `README.md` y la wiki: enunciado resumido, actas y guía de lectura.

## 12. Diseño y documentación de pruebas (Tema 04)

Esta sección **complementa** la subsección «Pruebas» de la sección 5 y la definition of done: no las sustituye. Se aplica a **todo test** que escribas (unitario, integración, aceptación) y se basa en el temario de *Gestión de Pruebas* de la asignatura (T.04). **No escribas ningún test sin haber elaborado antes su ficha de diseño (12.7).**

> **Reparto de papeles (enunciado):** las personas **diseñan** los casos de prueba unitarios y de integración; tú **implementas y ejecutas** esas pruebas. Por eso el diseño que generes es una **PROPUESTA**: debe **validarla una persona** (Raúl Arroyo, responsable de calidad) antes de cerrar el CU. Si algo no está claro en un criterio de aceptación, **pregunta; no lo interpretes por tu cuenta**.

### 12.1 Principios (T.04.01)

- **El objetivo de las pruebas es encontrar fallos, no demostrar que el programa funciona.** Actúa con mentalidad destructiva: un caso es bueno si es probable que descubra un defecto. Asume siempre que hay defectos.
- **MINIMAX:** máxima eficacia (más defectos detectados) con el mínimo número de casos. Prohibido generar casos "por volumen", repetidos o aleatorios sin criterio.
- **Terminología:** *error* (de la persona) → *defecto* (en el software) → *fallo* (desviación observable del comportamiento requerido).
- **Caso de prueba** = valores de entrada + precondiciones + resultado esperado + postcondiciones + objetivo. **Conjunto de pruebas (test suite)** = casos con un propósito común ejecutados juntos (una clase de test por componente o CU).
- **Oráculo:** el resultado esperado se obtiene del **requisito o criterio de aceptación**, **nunca ejecutando el código y copiando lo que devuelve**. El veredicto (pasa/falla) compara lo esperado con lo obtenido. Las salidas incluyen: valor devuelto, **excepciones**, estado resultante (repositorio) y efectos laterales (auditoría registrada, notificación enviada).
- **Metodología (T.04.07):** siempre que sea viable, ciclo **TDD** (escribir el test que falla → implementación mínima → refactor), con el commit `test:` antes del `feat:`. Los criterios de aceptación se redactan en **Given-When-Then** (BDD/ABDD): son la definición del cliente y de ellos salen las pruebas de aceptación.

### 12.2 Niveles de prueba aplicados a nuestra arquitectura (T.04.02)

| Nivel | Caja | Qué se prueba | Colaboradores | Dónde |
|---|---|---|---|---|
| **Unitaria** | Blanca (estructural) | Una clase o método: `*ServiceImpl`, `*RepositoryMemoria`, `*ControllerImpl`, modelo, controladores y `*ApiClient` del cliente | **Dobles** de las interfaces vecinas: repositorio falso, `Auditoria` espía, `*ApiClient` falso, `*View` espía | `*/src/test/java`, clase `<Componente>Test` |
| **Integración** | Negra (a veces blanca para ver el flujo entre capas) | Varias unidades juntas: Controller → Service → Repository en memoria; en el cliente, Controller → ApiClient → View | Implementaciones reales en memoria; **stubs** solo para integraciones externas (SSO, HCE, RIS/PACS) | Clase `<Caso>IntegracionTest` |
| **Sistema** | Negra | Rendimiento (RNF-EF-01, p95 < 2 s), seguridad (RNF-SEG-*), resistencia (estrés), recuperación y contratos HL7/FHIR/DICOM (RNF-FUN-02) | Aplicación completa con stubs externos | It. 2 e It. N |
| **Aceptación** | Negra | **Un test por criterio de aceptación** de la issue, redactado en Given-When-Then | Pila completa en memoria a través del controlador | Clase `<Caso>AceptacionTest`; la valida Raúl. No sustituye la aceptación real del cliente |

### 12.3 Procedimiento obligatorio (antes de escribir el código del test)

Para **cada operación pública** del CU bajo prueba:

1. **Identifica la unidad** y su firma (parámetros, retorno, excepciones).
2. **Enumera todas las entradas, incluido el estado:** los parámetros del método **y el estado de `this` y de los colaboradores** (contenido del repositorio, rol del `Usuario`, estado de la `Cita`, fecha actual). El estado influye en el escenario igual que los argumentos.
3. **Clases de equivalencia** por entrada: divide su dominio en conjuntos **disjuntos** (válidos e inválidos). Se asume que el programa se comporta igual para cualquier valor de la clase.
4. **Valores concretos** de cada clase: un representante, los **valores límite** y los de **conjetura de errores** (12.5).
   - Límite **ligera** (por defecto): los límites de cada clase y los valores adyacentes de las clases vecinas.
   - Límite **pesada** (CU prioritarios y reglas críticas: fechas/horas, solapes de agenda, consentimiento, permisos): además el valor inmediatamente inferior al límite dentro de la clase.
5. **Aplica las mismas técnicas a la salida:** cada clase de salida, **incluidas las excepciones** (`EntidadNoEncontrada`, `ValidacionIncorrecta`, `AccesoDenegado`), debe producirse en al menos un caso.
6. **Elige la estrategia de combinación** (12.4) y **justifícala por escrito**.
7. **Genera los casos** combinando los valores y completa precondiciones y resultado esperado de cada uno.
8. **Decisiones compuestas:** si una regla tiene ≥ 3 condiciones (por ejemplo `a && (b || c)`), documenta su tabla de verdad y aplica MC/DC (12.6).
9. **Pide validación** a una persona (campo *Estado* de la ficha); después implementa los tests tal cual y ejecútalos.
10. **Mide la cobertura.** Si no se alcanza el umbral, añade casos sobre lo no cubierto y vuelve a medir (bucle de T.04.03).

### 12.4 Estrategia de combinación de valores (T.04.05)

Los valores de cada entrada hay que **combinarlos** en casos de prueba. Elige la **menos costosa que cubra el riesgo** (MINIMAX):

| Estrategia | Qué garantiza | Nº de casos | Úsala cuando |
|---|---|---|---|
| **Cada uso** (*each use* / *each choice*) | Cada valor seleccionado aparece en **al menos un** caso | Mínimo = tamaño de la lista de valores más larga | CU de prioridad Media/Baja; entradas independientes entre sí |
| **Todos los pares** (*pairwise*) | **Todo par** de valores de dos entradas cualesquiera aparece al menos una vez | Al menos el producto de las dos listas más largas | **Por defecto en CU Prioritarios y Altos** con ≥ 3 entradas que interactúan |
| **Todas las combinaciones** (*n-wise*: todas las tuplas de n elementos; con n = nº de entradas es el producto cartesiano) | **Todas** las combinaciones | Producto de todas las listas | Solo si el producto es pequeño (**≤ 16**) o la regla es crítica (permisos RNF-SEG-01, consentimiento RNF-FUN-03, solapes de agenda) |

Reglas:

- **Valores inválidos: uno por caso**, con el resto de entradas válidas, para saber qué validación se está probando. Combina entre sí **solo los valores válidos**. Documenta aparte el **orden de validación** si importa (qué error se lanza primero).
- Excluye **explícitamente** las combinaciones imposibles (como hace PROW con restricciones) y deja constancia en la ficha.
- Si usas *pairwise*, **comprueba y anota que todos los pares quedan cubiertos** (tabla de pares o script reproducible).
- Existen otras estrategias (AETG, PROW, aleatoria, antirandom). **No las uses** salvo que se apruebe. Los umbrales de esta tabla (≤ 16, prioridad → estrategia) son criterio del equipo y los ajusta Raúl.

### 12.5 Catálogo de conjeturas de error del proyecto (error guessing)

Incluye siempre los que apliquen a la operación:

- **Identificadores:** `null`, `0`, negativo, inexistente, ya borrado.
- **Cadenas:** vacía, solo espacios, > 255 caracteres, acentos y `ñ`. **DNI:** en blanco, mal formado, duplicado.
- **Fechas y horas:** fecha pasada, hoy, 29/02 en año bisiesto, cambio de mes y de año; `00:00`, `23:59`, fuera de jornada.
- **Agenda:** misma hora, hora adyacente (fin de una = inicio de otra), solape parcial, cita contenida en otra, citas en otro día o de otro doctor.
- **Repetición y estado:** guardar o cancelar dos veces, reprogramar una cita cancelada, transición de estado imposible.
- **Seguridad:** usuario `null`, sin rol, rol insuficiente, varios roles.
- **Colecciones:** vacía, un elemento, muchas.
- **Concurrencia:** dos asignaciones simultáneas al mismo hueco.
- **Auditoría y mensajes:** la auditoría registra usuario, acción y fecha; los mensajes de error **no revelan datos clínicos**.

### 12.6 Cobertura (T.04.03)

- **Métrica principal: cobertura de sentencias** (la más usada). Umbrales de C.2: **≥ 80 %** en CU prioritarios y **≥ 60 %** en el resto.
- En reglas de negocio con `if`: además **cobertura de decisiones** (cada decisión evaluada a `true` y a `false`) y de **condiciones**. Una no implica la otra.
- Decisiones compuestas: **MC/DC** (cada condición determina por sí sola el resultado al menos una vez): tabla de verdad con la **condición dominante** y el mínimo número de casos.
- **La cobertura no demuestra ausencia de errores.** Prohibido escribir tests sin aserciones significativas solo para subir el porcentaje.
- **Medición:** JaCoCo ya está en el `pom` raíz (informe de cada módulo en `target/site/jacoco/` tras `mvn test`). Sus **líneas/instrucciones** equivalen a la cobertura de sentencias y sus **ramas (*branch*)** a la de decisiones. No hay regla `check` que haga fallar el build: **tú** debes comprobar el umbral y anotar el resultado en la ficha. La cobertura de **condiciones** y MC/DC no la mide JaCoCo: justifícala **por análisis** (qué caso cubre cada condición). No añadas ni cambies herramientas ni reglas del `pom` sin aprobación.
- **Autocomprobación de mutantes** (T.04.06) en los servicios de CU prioritarios: lista 3-5 mutaciones plausibles (cambiar `<` por `<=`, quitar la llamada a `Auditoria`, invertir una condición, devolver otro estado) y comprueba que **al menos un test falla** con cada una. Anota el resultado en la ficha. No añadas herramientas de mutación sin aprobación (son costosas).

### 12.7 Dónde se registra todo: la ficha de diseño de pruebas

El enunciado exige que toda la documentación esté enlazada desde la wiki, y RNF-FUN-01 exige trazabilidad RF → CU → módulo → prueba. Por eso **todo lo que elijas queda registrado por escrito**:

- **Una ficha por CU:** `docs/pruebas/CU-NN-diseno-pruebas.md`, enlazada desde la wiki (sección Pruebas).
- **Matriz de trazabilidad:** `docs/pruebas/MATRIZ-TRAZABILIDAD.md` con *RF → CU → módulo → criterio de aceptación → ID del caso → clase y método de test*. Se actualiza al cerrar la issue.
- **Cada test se enlaza con su caso:** ID `TC-<CU>-<nn>` en `@DisplayName("TC-13-04 · ...")` y Javadoc con la ruta de la ficha. **Un test = un caso** (un solo motivo de fallo). Usa `@ParameterizedTest` cuando varios casos solo cambian los valores (por ejemplo los límites), conservando un ID por fila.
- La ficha es parte del PR. Se etiqueta `ai-assisted` si la has generado tú.

Plantilla (copia esta estructura):

````markdown
# CU-NN · <nombre> — Diseño de pruebas

Estado: PROPUESTA (IA) | VALIDADA por <persona> el <fecha>
Autoría: <persona> con agente <modelo> · ai-assisted
Trazabilidad: RF-NN · CU-NN · RNF-... · criterios de aceptación CA-1..CA-n

## 1. Unidades bajo prueba
| Unidad | Firma | Nivel | Caja |
|---|---|---|---|

## 2. Entradas, clases de equivalencia y valores (una tabla por operación)
| Entrada (parámetro o estado) | Clases de equivalencia | Valores seleccionados | Técnica |
|---|---|---|---|
| ... | EQ1 ... · EQ2 ... | ... | EQ · LÍM-ligera · LÍM-pesada · CONJ |

| Clase de salida | Resultado esperado (valor, excepción, estado, efecto) |
|---|---|

## 3. Estrategia de combinación
Estrategia: each use | pairwise | n-wise · Justificación: ...
Combinaciones posibles: X · Casos generados: Y · Combinaciones excluidas y motivo: ...
(Si pairwise: tabla de pares cubiertos)

## 4. Casos de prueba
| ID | Criterio / RNF | Nombre | Objetivo | Precondiciones | Acciones | Datos de entrada | Resultado esperado (oráculo) | Postcondiciones |
|---|---|---|---|---|---|---|---|---|

## 5. Decisiones compuestas (MC/DC)
Tabla de verdad y condición dominante, o «No aplica».

## 6. Cobertura
Objetivo (≥ 80 % / ≥ 60 %) y ramas o condiciones cubiertas por cada caso.

## 7. Mutantes (CU prioritarios)
| Mutación | Test que la detecta |
|---|---|

## 8. Registro de ejecución
Fecha · resultado · defectos encontrados.
````

### 12.8 Ejemplo ilustrativo (extracto, valores por validar)

Operación `CitaService.asignarCita(Long citaId, LocalDate fecha, LocalTime hora, Usuario usuario)` · nivel unitario, caja blanca, con `CitaRepositoryMemoria` y `AuditoriaStub`.

| Entrada | Clases de equivalencia | Valores seleccionados | Técnica |
|---|---|---|---|
| `usuario` | EQ1 nulo · EQ2 sin rol ADMINISTRATIVO · EQ3 con rol ADMINISTRATIVO | `null`; usuario PACIENTE; usuario ADMINISTRATIVO | EQ · CONJ (nulo) |
| `citaId` | EQ1 nulo · EQ2 no existe · EQ3 existe y PENDIENTE · EQ4 existe y no PENDIENTE | `null`; `999L`; id de cita PENDIENTE; id de cita CONFIRMADA | EQ · CONJ |
| `fecha` | EQ1 nula · EQ2 válida | `null`; `2026-11-23` | EQ · CONJ |
| `hora` | EQ1 nula · EQ2 válida | `null`; `10:00` | EQ · CONJ |
| Agenda del doctor (estado del colaborador) | EQ1 sin citas confirmadas ese día · EQ2 con cita confirmada a otra hora · EQ3 con cita confirmada a la misma hora | vacía; confirmada a `09:00`; confirmada a `10:00` | EQ · LÍM (igual / distinta) |

Salidas: cita asignada con estado `CONFIRMADA` y **un** evento de auditoría con usuario y acción `ASIGNAR` · `AccesoDenegado` · `ValidacionIncorrecta` (id nulo, fecha u hora nulas, cita no pendiente, hora ocupada) · `EntidadNoEncontrada`.

**Combinación:** 3 × 4 × 2 × 2 × 3 = **144** combinaciones posibles. Se usa **cada uso** sobre las clases válidas más **un valor inválido por caso**: 2 casos positivos (agenda vacía / con otra hora) + 8 negativos = **10 casos**.

| ID | Criterio | Nombre | Precondiciones | Datos de entrada | Resultado esperado |
|---|---|---|---|---|---|
| TC-13-01 | CA-1 | Asigna cita pendiente con agenda vacía | Cita PENDIENTE; agenda vacía | ADMINISTRATIVO, id pendiente, `2026-11-23`, `10:00` | Estado `CONFIRMADA`; 1 evento de auditoría (`ASIGNAR`) |
| TC-13-03 | RNF-SEG-01 | Rechaza usuario sin rol administrativo | Cita PENDIENTE | PACIENTE, id pendiente, fecha y hora válidas | `AccesoDenegado`; cita sin cambios; sin evento de auditoría |
| TC-13-07 | CA-1 | Rechaza cita no pendiente | Cita CONFIRMADA | ADMINISTRATIVO, id confirmada, fecha y hora válidas | `ValidacionIncorrecta` |
| TC-13-10 | CA-4 | Rechaza hora ocupada | Otra cita CONFIRMADA del doctor el mismo día a `10:00` | ADMINISTRATIVO, id pendiente, `2026-11-23`, `10:00` | `ValidacionIncorrecta` |

**Aviso de oráculo:** el criterio *«el sistema impide solapar citas en la misma agenda»* no dice si "solapar" es la **misma hora de inicio** o el **intervalo según la duración de la prueba**. El valor límite `10:01` debe aceptarse o rechazarse según la interpretación. **Si el criterio es ambiguo, pregunta; no decidas el resultado esperado mirando lo que hace el código.**

### 12.9 Prohibiciones y cierre al probar

- **No escribas un test sin su ficha de diseño**, ni con valores elegidos al azar o "los que pasan".
- **No calcules el resultado esperado ejecutando el código** y copiando su salida: el oráculo sale del criterio de aceptación.
- **No generes más casos de los necesarios** (combinación cartesiana indiscriminada) **ni tests sin aserciones** solo para subir la cobertura.
- **No marques la ficha como VALIDADA:** eso lo hace una persona.
- **Complemento a la definition of done:** además de lo indicado en la sección 5, la issue solo se cierra con la ficha `docs/pruebas/CU-NN-diseno-pruebas.md` validada por una persona y la matriz de trazabilidad actualizada.
