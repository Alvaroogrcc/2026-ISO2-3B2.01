## D-001 · REUNION 1 TOMA DE DECISIONES

Fecha: 11/10 · Acta 1

### 1. Herramientas e Inteligencia Artificial
* **Herramientas de desarrollo y diseño:**
  * **Código:** Visual Studio Code.
  * **Casos de uso:** Visual Paradigm.
* **Inteligencia Artificial:**
  * Uso principal de **OpenCode** y **GitHub Copilot**.

### 2. Planificación de Reuniones
* **Fecha y Hora:** Reuniones semanales todos los **miércoles a las 10:00**.

### 3. Definición de Roles del Equipo
Roles asignados a los miembros del equipo en la primera reunion:

| Miembro | Rol |
| :--- | :--- |
| **Marcelino Izquierdo Molina** | Analista de requisitos |
| **Víctor Bravo Rojo** | Arquitecto o diseñador de interfaces |
| **Álvaro García Cámara** | Coordinador |
| **Raúl Arroyo Cañadas** | Responsable de calidad y pruebas |
| **Juan Zopeque Ginés** | Responsable de IA |
| **Abraham Escalona Seco de Herrera** | Responsable de gestión de configuración |

## D-002 · ASIGNACIÓN DE ESFUERZO Y CASOS DE USO

Fecha: 08/11/2026

### 1. Distribución del esfuerzo por prioridad

Se ha establecido el esfuerzo total para cada nivel de prioridad, con un máximo de 40 horas por semana de trabajo:

- **Prioritarios:** 480 horas 
- **Altos:** 240 horas 
- **Medios y bajos:** 240 horas 

El esfuerzo total del proyecto es de **960 horas** .

### 2. Criterios de asignación de horas

Las horas de cada caso de uso se han estimado según su complejidad técnica:

- **Prioritarios (7 casos de uso):** CU-09 (96h), CU-06 (84h), CU-13 (84h), CU-01 (72h), CU-12 (60h), CU-18 (48h), CU-17 (36h)
- **Altos (6 casos de uso):** CU-15 (54h), CU-10 (48h), CU-07 (42h), CU-02 (36h), CU-05 (30h), CU-19 (30h)
- **Medios y bajos (8 casos de uso):** CU-20 (39h), CU-16 (36h), CU-21 (33h), CU-14 (30h), CU-08 (27h), CU-04 (27h), CU-03 (24h), CU-11 (24h)

### 3. División en equipos

Para equilibrar la carga de trabajo, los casos de uso se han dividido en dos grupos de **480 horas** cada uno:

**Equipo 1 – Raúl, Abraham, Marcelino (480h):**
- Prioritarios: CU-09 (96h), CU-06 (84h), CU-12 (60h) → 240h
- Altos: CU-15 (54h), CU-02 (36h), CU-05 (30h) → 120h
- Medios/bajos: CU-16 (36h), CU-21 (33h), CU-08 (27h), CU-03 (24h) → 120h

**Equipo 2 – Juan, Álvaro, Víctor (480h):**
- Prioritarios: CU-13 (84h), CU-01 (72h), CU-18 (48h), CU-17 (36h) → 240h
- Altos: CU-10 (48h), CU-07 (42h), CU-19 (30h) → 120h
- Medios/bajos: CU-20 (39h), CU-14 (30h), CU-04 (27h), CU-11 (24h) → 120h

### 4. Asignación por persona

Cada caso de uso tiene asignadas **3 personas** del mismo equipo. La carga de trabajo se distribuye equitativamente dentro de cada equipo, de modo que cada miembro tiene aproximadamente **160 horas** asignadas.

Todos los títulos de los issues en GitHub han sido actualizados con el formato: `CU-XX – Nombre (módulo vX.Y.Z) [Xh]` para reflejar el esfuerzo estimado.

## D-003 · ITERACIÓN 0: MÓDULOS, INTERFACES Y COMUNICACIÓN CLIENTE-SERVIDOR

Fecha: 20/11/2026

### 1. Organización de módulos Maven

El enunciado establece **1 CDU : 1 iteración** y **un módulo (componente Maven) por iteración**. Dada la arquitectura **cliente-servidor** (aplicaciones de escritorio, móvil y web), se mantienen dos módulos Maven físicos en el repositorio:

- `servidor`: dominio, repositorios, servicios, controladores y contratos transversales (auditoría, seguridad/SSO).
- `cliente`: controladores de presentación, vistas y cliente de comunicación con el servidor.

**Justificación:** la separación física refleja el despliegue real y el mínimo acoplamiento. El incremento de cada iteración se materializa como evolución versionada y trazable de estos módulos (paquetes/contratos asociados al CDU), siguiendo SemVer y Git Flow. Si más adelante se requiere empaquetado independiente por incremento, se evaluará la extracción a submódulos sin romper esta separación.

### 2. Interfaces base y contratos transversales

Se aplica **programación orientada a interfaces** en las tres capas:
- **Servidor**: `*Repository`, `*Service` y `*Controller` definidos como interfaces, con implementaciones mínimas (`*RepositoryMemoria`, `*ServiceImpl`, `*ControllerImpl`) que delegan/almacenan lo necesario para compilar y probar (sin lógica de negocio de CU). Métodos base definidos según lo conocido (p. ej. `findById`, `save`, `findAll`).
- **Cliente**: `ApiClient` y `*View` definidos como interfaces (para permitir implementaciones por plataforma: escritorio, móvil, web), con implementaciones mínimas (`ApiClientRest`, `*ViewImpl`); `*Controller` de cliente como interfaz con implementación mínima que depende de `ApiClient` y vistas por interfaz.

**Contratos transversales (uso común a varios CU):** `auditoria.Auditoria` con `AuditoriaStub`, y `seguridad.ServicioAutenticacionSSO`, `seguridad.Usuario` y `seguridad.Rol` (modelo de usuario y roles, RNF-SEG-01).

Las **clases de datos** existentes (`Cita`, `Paciente`, `Doctor`, `Persona` y DTOs de cliente) se tratan como modelos sin lógica y no se modifican en esta iteración.

**Gobierno de interfaces:** añadir métodos nuevos es compatible con la evolución por CU (p. ej. `reprogramarCita(...)` en un CU futuro), pero cambiar o eliminar firmas rompe a otros equipos; cualquier cambio de interfaz debe ser revisado por el responsable de diseño de interfaces (Víctor).

### 3. Comunicación cliente-servidor

- El **cliente** no accede directamente a clases del servidor: se comunica a través de la interfaz `ApiClient` (abstracción del canal) intercambiando **DTOs** (`*DTO`).
- La implementación prevista es una **API remota (p. ej. REST/HTTP)** expuesta por el módulo `servidor`; `ApiClientRest` encapsula el punto de acceso (p. ej. `baseUrl`) y en iteraciones posteriores incorporará las llamadas reales a la red. Las vistas se mantienen como interfaces para desacoplar la UI concreta de cada plataforma.
- El **servidor** expone la funcionalidad mediante sus interfaces de controlador/servicio sobre el modelo de dominio; la adaptación modelo↔DTO se realizará en la frontera cuando se concrete la API. Se pospone un módulo común de contratos/DTOs hasta definir el contrato de API/serialización para evitar acoplamiento prematuro.

### 4. CU-07 — Programar pruebas de seguimiento

Contrato ratificado para la issue #26:

- **Servidor**: nuevos tipos de datos `Periodicidad`, `EstadoReglaSeguimiento`, `EstadoSeguimiento`, `ReglaSeguimiento` y `Seguimiento`; repositorios `ReglaSeguimientoRepository` y `SeguimientoRepository` con implementaciones `*Memoria`; servicio `SeguimientoService` con `SeguimientoServiceImpl` y controlador `SeguimientoController` con `SeguimientoControllerImpl`.
- **Regla**: `programar(medico, solicitudId, periodicidad, numeroSeguimientos, fechaInicio)` crea la regla `ACTIVA`, genera una `Cita` pendiente por seguimiento con fechas `fechaInicio + (orden - 1) * periodicidad.dias`, y deja constancia del evento `REGLA_SEGUIMIENTO` en auditoría.
- **Consulta y cambios**: `listarPorPaciente` y `listarReglasPorPaciente` están permitidos para `PACIENTE`, `MEDICO`, `ADMINISTRATIVO` y `ADMINISTRADOR_SISTEMA`; `cancelar` y `reprogramar` para `MEDICO`, `ADMINISTRATIVO` y `ADMINISTRADOR_SISTEMA`. Cancelar libera la cita asociada; reprogramar cambia la fecha prevista y permite reactivar un seguimiento cancelado.
- **Cliente**: DTOs propios (`PeriodicidadDTO`, `ReglaSeguimientoDTO`, `SeguimientoDTO`), `SeguimientoApiClient` / `SeguimientoApiClientRest`, controlador de presentación, vista `SeguimientoView` y pestaña Swing «Seguimientos». No se importan clases del servidor.
- **Sin cambios de contratos existentes**: no se han modificado firmas, enums ni DTOs preexistentes; los tipos nuevos son aditivos. No se añaden dependencias ni persistencia.
- **Integración con RF-14**: la «agenda médica» se modela como huecos de `Cita` ya existentes; la asignación real de fecha/hora sigue en `CitaService` (CU-01/CU-13). No se implementa configuración de agendas (CU-14) porque pertenece a otra iteración.

## D-004 · VERSIONADO DE MÓDULOS Y RELEASES

Fecha: 30/11/2026

### 1. Regla acordada

- Se aplica **Semantic Versioning**.
- Cada caso de uso que modifique un módulo sube **+1 versión menor (MINOR)** de ese módulo. Como los CU afectan a cliente y servidor, ambos módulos avanzan en paralelo.
- `develop` trabaja con versiones `-SNAPSHOT` (`0.3.0-SNAPSHOT` en el padre y `1.21.0-SNAPSHOT` en los módulos) para marcar que el código está en desarrollo.
- El `pom` padre representa la versión del producto y sube una MINOR al cerrar cada iteración/release.
- En la rama `release/X.Y.Z` se elimina el sufijo `-SNAPSHOT`: el `pom` padre y los módulos quedan con la versión publicada.
- Revisión (07/12/2026): se sustituye la regla anterior «sin `-SNAPSHOT` en ningún `pom`» por este flujo con snapshot en `develop`.

### 2. Plan de versiones

| Iteración | Versión padre | Versión `servidor`/`cliente` | Release |
| :--- | :--- | :--- | :--- |
| **It0** | `0.1.0` | `1.0.0` | — |
| **It1** (7 CU) | `0.1.0` | `1.7.0` | `v0.1.0` |
| **It2** (6 CU) | `0.2.0` | `1.13.0` | `v0.2.0` |
| **It3** (8 CU) | `0.3.0` | `1.21.0` | `v0.3.0` |
| **ItN** (cierre) | `1.0.0` | `1.21.0` | `v1.0.0` |

### 3. Reparto de versiones por caso de uso

| Iteración | CU | Versión del módulo |
| :--- | :--- | :--- |
| It1 | CU-01 | `1.1.0` |
| It1 | CU-06 | `1.2.0` |
| It1 | CU-09 | `1.3.0` |
| It1 | CU-12 | `1.4.0` |
| It1 | CU-13 | `1.5.0` |
| It1 | CU-17 | `1.6.0` |
| It1 | CU-18 | `1.7.0` |
| It2 | CU-02 | `1.8.0` |
| It2 | CU-05 | `1.9.0` |
| It2 | CU-07 | `1.10.0` |
| It2 | CU-10 | `1.11.0` |
| It2 | CU-15 | `1.12.0` |
| It2 | CU-19 | `1.13.0` |
| It3 | CU-03 | `1.14.0` |
| It3 | CU-04 | `1.15.0` |
| It3 | CU-08 | `1.16.0` |
| It3 | CU-11 | `1.17.0` |
| It3 | CU-14 | `1.18.0` |
| It3 | CU-16 | `1.19.0` |
| It3 | CU-20 | `1.20.0` |
| It3 | CU-21 | `1.21.0` |

### 4. Estado histórico

- La release `v0.1.0` se publicó con `0.1.0-SNAPSHOT` en el padre y `1.0.0-SNAPSHOT` en los módulos. No se reescribe la historia; la corrección se aplica desde la siguiente release.
- La etiqueta `v.0.1.1` se documenta en la decisión **D-005**.

## D-005 · ETIQUETA v.0.1.1 Y PROCESO DE RELEASE

Fecha: 30/11/2026

### 1. Hecho

La etiqueta `v.0.1.1` se creó el 29/11/2026 sobre el merge `48f4dd1` de `develop` en `main`, sin una rama `release/*`, con un punto de más en el nombre y con el `pom` padre todavía en `0.1.0-SNAPSHOT`.

### 2. Decisión

- Se conserva la etiqueta como registro histórico; no se borra ni se reescribe.
- No se considera la release de la iteración 2.
- La siguiente release planificada es `v0.2.0`, preparada en la rama `release/0.2.0`.
- A partir de ahora, las releases se crean desde `release/X.Y.Z` y se integran en `main` mediante pull request.

### 3. Consecuencias

- El nombre correcto es `vX.Y.Z`, sin punto después de la `v`.
- `main` no recibe merges directos de `develop`; solo de `release/*` o `hotfix/*`.
- El `pom` padre y los módulos quedan sin `-SNAPSHOT` en la release.

## D-006 · REFACTORIZACIÓN DE PRUEBAS (ISSUE #94)

Fecha: 07/12/2026

### 1. Contexto

La suite de pruebas había crecido hasta 494 tests con problemas de mantenibilidad:
- Clases de prueba gigantes (>300 líneas) que mezclaban múltiples responsabilidades
- Test vacío `ArranqueTest` en paquete por defecto
- Validaciones repetidas sin parametrizar
- 36 clases de dobles con nombres similares (`ApiEspia`, `VistaEspia`, `ServicioEspia`)

### 2. Decisiones tomadas

#### 2.1. División de clases grandes

Se dividieron las clases de prueba más grandes en múltiples clases más pequeñas, cada una enfocada en una responsabilidad específica:

- **NotificacionServiceImplTest** (676 líneas) → 6 clases:
  - `NotificacionServiceTestBase` (setup común)
  - `NotificacionRecordatoriosTest` (12 tests)
  - `NotificacionPreparacionTest` (6 tests)
  - `NotificacionInformeDisponibleTest` (5 tests)
  - `NotificacionListarPorPacienteTest` (4 tests)
  - `NotificacionReintentosTest` (10 tests)

- **ListaEsperaServiceImplTest** (658 líneas) → 4 clases:
  - `ListaEsperaServiceTestBase` (setup común)
  - `ListaEsperaAgregarTest` (13 tests)
  - `ListaEsperaListarYReordenarTest` (9 tests)
  - `ListaEsperaHuecosYAsignacionTest` (13 tests)

- **EstadoSolicitudesServiceImplTest** (393 líneas) → 4 clases:
  - `EstadoSolicitudesServiceTestBase` (setup común)
  - `EstadoSolicitudesListadoTest` (6 tests)
  - `EstadoSolicitudesAgendaTest` (8 tests, 1 parametrizado)
  - `EstadoSolicitudesActualizacionTest` (3 tests)

- **InformacionSeguimientoServiceImplTest** (383 líneas) → 3 clases:
  - `InformacionSeguimientoServiceTestBase` (setup común)
  - `InformacionSeguimientoListadoTest` (9 tests)
  - `InformacionSeguimientoRecomendacionesTest` (4 tests)

**Justificación:** mejora la legibilidad, facilita el mantenimiento y permite identificar rápidamente qué funcionalidad falló. Cada clase tiene ahora <200 líneas.

#### 2.2. Extracción de dobles independientes

Se extrajeron como clases independientes los dobles que se usaban en múltiples tests:

- `CitaRepositoryConNulo` (servidor)
- `CitaServiceEspia` (servidor)
- `ListaEsperaRepositoryFalso` (servidor)

**Justificación:** evita la duplicación de código y centraliza el mantenimiento.

#### 2.3. Parametrización de tests

Se parametrizaron las validaciones repetidas usando `@ParameterizedTest` con `@MethodSource` y `@ValueSource`:

- `GestionPacientesServiceTest.altaValidaDatosObligatoriosYFechaFutura` → 5 casos parametrizados
- `EstadoSolicitudesAgendaTest.horarioConDuracionInvalidaLanzaValidacion` → 2 casos parametrizados

**Justificación:** reduce la duplicación de código y hace más claro qué se está probando.

#### 2.4. Eliminación de test vacío

Se eliminó `ArranqueTest` que solo contenía `assertTrue(true)` y estaba en el paquete por defecto.

**Justificación:** no aportaba valor y violaba las convenciones de organización.

#### 2.5. No extracción de `ApiEspia`, `VistaEspia`, `ServicioEspia`

**Decisión:** NO se creó un paquete `soporte` compartido para estas clases.

**Análisis:** Aunque hay 36 clases con nombres similares, el análisis detallado mostró que:
- Cada `ApiEspia` implementa una interfaz diferente (`PacienteApiClient`, `CitaApiClient`, etc.)
- Cada `VistaEspia` implementa una interfaz diferente (`PacienteView`, `CitaView`, etc.)
- Cada `ServicioEspia` implementa una interfaz diferente (`PacienteService`, `CitaService`, etc.)
- Los campos y métodos son específicos de cada interfaz (no hay código común real)
- La coincidencia es solo en el nombre, no en la implementación

**Conclusión:** No son duplicados reales, sino estructuras independientes con nombres similares por convención. Extraer una base común requeriría abstracciones complejas que no aportarían valor real.

**Alternativa considerada:** Crear interfaces genéricas o clases base abstractas, pero se descartó porque:
- Aumentaría la complejidad sin beneficio claro
- Cada test es autocontenido y fácil de entender
- El mantenimiento es aceptable (cada clase es pequeña y específica)

### 3. Resultados

- **Tests totales:** 500 (antes 494, +6 por parametrización)
- **Tests en verde:** 500/500 ✅
- **Clases >300 líneas:** 7 → 3 (quedan las de cobertura/integración)
- **Clase más grande:** 676 líneas → 338 líneas
- **Test vacío:** 1 → 0 ✅
- **Tests parametrizados:** 0 → 2 ✅
- **Dobles extraídos:** 0 → 3 ✅

### 4. Consecuencias

- La suite de pruebas es más mantenible y legible
- Los tests están mejor organizados por responsabilidad
- Se facilita la identificación de fallos
- No se añadió ninguna dependencia nueva (solo JUnit 5 que ya estaba)
- No se modificó código de producción
- La cobertura se mantuvo (83% servidor, 42% cliente)
