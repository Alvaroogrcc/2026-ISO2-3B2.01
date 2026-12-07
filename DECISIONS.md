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

## D-006 · SERVIDOR HTTP REAL Y CONTRATOS COMPARTIDOS

Fecha: 07/12/2026

### 1. Contexto

La suite estaba en verde y la demo por consola recorría los 20 CU, pero no
existía un borde HTTP: los clientes del cliente simulaban las respuestas y el
servidor no escuchaba en ningún puerto. La issue #97 pidió convertir el
prototipo en una aplicación cliente-servidor ejecutable.

### 2. Decisión

- **Stack HTTP:** `com.sun.net.httpserver` del JDK, sin servidor de aplicaciones
  ni dependencias extra de transporte. Se añade **Jackson** (`jackson-databind`,
  `jackson-datatype-jsr310`, `jackson-datatype-jdk8` y
  `jackson-module-parameter-names`) para JSON.
- **Contratos:** sin módulo común. Los DTO siguen en `cliente/model` y el
  servidor construye el JSON en su frontera (`Mapeador` con mapas y
  `JsonNode`); el servidor no importa clases del cliente.
- **API:** punto de entrada actual `POST /api/v1/{recurso}/{operacion}` con
  cuerpo `{"args":[...]}` como puente. La migración a REST por recursos
  (`GET/POST/PUT/DELETE`) se hará CU a CU. Se añaden `GET /health` y
  `GET /version`.
- **Autenticación:** cabecera `Authorization: Bearer <token>` validada por
  `ServicioAutenticacionSSOMemoria`. Los permisos de negocio siguen en los
  servicios y controladores del dominio.
- **Errores:** contrato único `{"codigo","mensaje","estado"}` con 400, 401, 403,
  404, 500 y 502 para fallos de integración. `Optional.empty()` se traduce en 404
  salvo en operaciones de búsqueda que admiten vacío (`buscarHueco`).
- **Cliente:** `ApiClienteProxy` implementa cada interfaz `*ApiClient` con un
  proxy dinámico sobre `java.net.http.HttpClient`. Los stubs de prueba se
  conservan como `*ApiClientDemo` solo cuando los tests los usan.
- **Versionado:** la rama `hotfix/v0.3.1` usa las versiones de release
  `0.3.1` / `1.22.0` para `main`; en `develop` se mantienen con `-SNAPSHOT`
  (`0.3.1-SNAPSHOT` / `1.22.0-SNAPSHOT`). Aunque la rama es un hotfix, el
  cambio es aditivo (nuevos endpoints y contratos), por lo que los módulos suben
  una MINOR; se documenta aquí la excepción.

### 3. Consecuencias

- No existe el módulo `comun`; el proyecto vuelve a dos módulos Maven.
- El servidor arranca con `java -jar servidor/target/servidor-1.22.0.jar`.
- El cliente arranca con `java -jar cliente/target/cliente-1.22.0.jar` y necesita
  el servidor y un token SSO.
- Los tests de integración HTTP usan puerto efímero (`0`) y no dejan puertos
  abiertos.
- Los stubs de HCE, SSO, Admisión, RIS/PACS y notificaciones se mantienen.

## D-007 · INTERFAZ POR ROL, TABLAS Y ADMISIÓN ASUMIDA POR EL ADMINISTRADOR

Fecha: 08/12/2026

### 1. Decisión

- El cliente arranca con un **login modal** y tres usuarios de prueba agrupados
  por rol: Administrador, Médico y Paciente.
- **Admisión no tiene login propio** en esta simulación: el Administrador asume
  los CU 12, 13, 14, 15 y 16.
- Las pestañas y las acciones visibles se filtran por rol.
- Los listados se presentan en una **tabla** (`TablaResultados`) con columnas por
  tipo de dato; la pestaña **Detalle** conserva textos, mensajes y errores.
- El paciente solo puede consultar y modificar sus propios datos: el borde HTTP
  comprueba la propiedad en citas, notificaciones, informes y seguimientos.

### 2. Motivos

- La tabla hace legibles los listados sin tener que leer líneas de texto.
- El filtrado por rol evita que un paciente vea acciones de admisión o
  administración.
- Asumir Admisión con el Administrador simplifica el login de la demo sin perder
  los CU operativos.

### 3. Consecuencias

- Los tests de servicios que esperaban que `ADMINISTRADOR_SISTEMA` no pudiera
  realizar tareas de admisión se han ajustado: ahora sí puede.
- El cliente necesita el servidor para autenticarse; sin él muestra un error de
  conexión en el login.
