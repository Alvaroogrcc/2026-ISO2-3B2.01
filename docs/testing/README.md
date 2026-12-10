# Documentación de pruebas

Este documento describe la suite de pruebas del proyecto, cómo se ejecuta y qué
pruebas cubren cada caso de uso (CU). Se apoya en lo que establece `AGENTS.md`
(apartados 5 y 7) y sirve como evidencia de la trazabilidad RF → CU → módulo →
prueba exigida en la *Definition of Done*.

> Ámbito: issue **#94** (refactorización de la suite de pruebas). Aquí solo se
> documentan pruebas. No se describe código de producción ni se modifican
> contratos.

---

## 1. Marco de calidad (AGENTS.md §5)

Las características críticas del producto, según ISO/IEC 25010, son
**seguridad**, **adecuación funcional** y **eficacia de desempeño**. Cada una se
traduce en requisitos no funcionales que las pruebas deben verificar:

| RNF | Qué implica | Cómo lo cubren las pruebas |
| --- | --- | --- |
| RNF-SEG-01 | Toda operación valida permisos por rol | Cada prueba de aceptación comprueba el rol autorizado y el denegado (`AccesoDenegado`). |
| RNF-SEG-02 | Todo acceso a datos clínicos se audita | Las pruebas verifican eventos de `AuditoriaStub` con usuario, recurso y acción. |
| RNF-SEG-03 | Autenticación SSO y sesiones con caducidad | Se usan usuarios y sesiones simuladas; no se depende del SSO real. |
| RNF-SEG-04 | Sin secretos ni dependencias vulnerables altas/críticas | La issue solo añade pruebas: ni secretos ni dependencias nuevas. |
| RNF-FUN-01 | Cada CU tiene criterios de aceptación y pruebas asociadas | Tabla de trazabilidad de la sección 8 y pruebas de aceptación de la sección 9. |
| RNF-FUN-02 | Intercambios HL7/FHIR/DICOM conformes a esquemas | Se validan con dobles y stubs, sin red. |
| RNF-FUN-03 | Validar preparación, contraste y consentimiento al prescribir y citar | Cubierto por las pruebas de prescripción (CU-06) y citación. |
| RNF-EF-01 | Consultas de agenda y listas de espera con p95 < 2 s | Las pruebas trabajan en memoria; no se mide p95 en unitarias. |
| RNF-EF-02 | El visor de imágenes no bloquea la interfaz | Fuera del alcance de esta issue (cliente de imagen). |

## 2. Reglas de las pruebas (AGENTS.md §5)

- **Java 21** y **JUnit 5**. Una prueba unitaria por componente y una prueba de
  aceptación por CU.
- Se usan **dobles** (implementaciones falsas de las interfaces) y repositorios
  **en memoria**; nunca red ni datos reales.
- **Nunca se debilita una prueba existente** para que pase (ni se borran
  asertos, ni se relajan umbrales, ni se usa `@Disabled`).
- Los datos de prueba son **ficticios y anonimizados**. Jamás datos clínicos
  reales.
- Los nombres de clases, métodos y variables están **en español**, como el
  código existente.
- Una clase pública por archivo, sin `import` con comodines y con Javadoc en
  español.

## 3. Umbrales de calidad (quality gates)

| Gate | Umbral (AGENTS.md) | Estado en esta issue |
| --- | --- | --- |
| Cobertura en CU prioritarios | **≥ 80 %** | ⏳ Pendiente de confirmar con el informe de CI |
| Cobertura en el resto de CU | **≥ 60 %** | ⏳ Pendiente de confirmar con el informe de CI |
| Complejidad ciclomática | **≤ 10** por método | ⏳ Se revisa con análisis estático en la PR |
| Duplicación | **< 3 %** | ⏳ Se revisa con análisis estático en la PR |
| Linter y formateador | Sin avisos | ⏳ No se ejecutan en la validación local; sí en CI |
| Suite de pruebas | En verde | ✅ 920 tests, 0 fallos (sección 12) |

Sobre la cobertura: el `pom.xml` ejecuta `jacoco:report` (genera el informe)
pero **no** `jacoco:check`, por lo que el umbral no está automatizado como gate
de Maven. Además, en local con **JDK 25** JaCoCo 0.8.12 no puede instrumentar
clases (`Unsupported class file major version 69`). El porcentaje debe
confirmarse con el informe de CI, que usa **Java 21**. Este documento no
sustituye a ese control ni inventa cifras.

## 4. Definition of Done (AGENTS.md §5)

| # | Criterio | Estado en la issue #94 |
| --- | --- | --- |
| 1 | Se cumplen los criterios de aceptación del CU y tienen pruebas automáticas | ✅ 21 de 21 CU con prueba de aceptación (438 casos) |
| 2 | Linter y formateador pasan sin avisos | ⏳ Pendiente de la ejecución de CI |
| 3 | Control de acceso por rol aplicado y accesos clínicos auditados | ✅ Verificado en los 438 casos de aceptación |
| 4 | Sin secretos ni dependencias vulnerables | ✅ Solo se añadieron ficheros de prueba |
| 5 | Quality gates en verde | ⏳ Suite en verde; cobertura pendiente de CI |
| 6 | Documentación del módulo y `CHANGELOG.md` actualizados | ✅ 21 fichas `CU-NN-diseno-pruebas.md`, matriz de trazabilidad y README de pruebas |
| 7 | PR con doble aprobación | ⏳ No hay commit ni push todavía |

## 5. Organización de la suite

| Ubicación | Contenido |
| --- | --- |
| `servidor/src/test/java/es/sescam/servidor/aceptacion/` | Pruebas de aceptación nuevas, una clase por CU (`CU<NN>...AceptacionTest`). Usan dobles y repositorios en memoria. |
| `servidor/src/test/java/es/sescam/servidor/` | Pruebas de servicio, controlador y repositorio ya existentes, incluidas las clases base de apoyo. |
| `cliente/src/test/java/es/sescam/cliente/` | Pruebas de DTO, controlador, vista, `ApiClient` y aceptación de cliente. |
| `docs/testing/CU-NN-diseno-pruebas.md` | Diseño de pruebas del CU según la sección 12 de `AGENTS.md`: clases de equivalencia, valores, estrategia Each-Use/Pair-Wise, MC/DC, casos `TC-CU-NN-XX` y trazabilidad. |
| `docs/testing/MATRIZ-TRAZABILIDAD.md` | Matriz RF → CU → CA → ID de prueba → clase → método. |

La clase `SoporteAceptacion` centraliza los datos comunes de las pruebas de
aceptación (usuarios por rol, pacientes y médicos ficticios). El doble
`CitaServiceFalso` registra las confirmaciones de cita que necesita el CU-15.

## 6. Cómo ejecutar

```bash
# Toda la suite (padre + módulos)
mvn clean verify

# Un módulo concreto
mvn -pl servidor -B test
mvn -pl cliente -B test

# Solo las pruebas de aceptación nuevas
mvn -pl servidor -B "-Dtest=CU*Test" test
```

Con **JDK 25** en local hay que añadir `-Djacoco.skip=true` para evitar el fallo
de instrumentación de JaCoCo. En CI (Java 21) no es necesario.

## 6.1 Documentación por caso de uso

`AGENTS.md` §5 exige una prueba de aceptación por CU y §7 pide dejar por escrito
qué se ha asumido. Para hacerlo verificable, cada CU tiene un documento propio
en `docs/testing/` con este esquema común:

1. **Contrato ejercitado**: servicio, método y colaboradores.
2. **Parámetros de entrada**: tipo, clases de equivalencia válidas e inválidas
   y valores límite.
3. **Valores de prueba**: casos concretos (V), límites (L) y el método JUnit que
   los ejecuta.
4. **Cálculo pairwise**: factores, producto cartesiano, número de pares, matriz
   mínima y qué casos se automatizan.
5. **Cobertura each-use**: flujos del CU (básico, alternativos y excepciones) y
   prueba que los cubre.
6. **Decisión de diseño**: por qué se elige each-use, pairwise o valores límite
   en ese CU.
7. **Trazabilidad y huecos**: qué queda fuera y dónde se cubre.

Los documentos se numeran con el CU y no sustituyen a las pruebas: son su
trazabilidad. Las cifras de tests y los resultados de ejecución se mantienen en
las secciones 8 a 12 de este README.

| Documento | CU | RF | Casos | Prueba de aceptación |
| --- | --- | --- | --- | --- |
| [`CU-01-diseno-pruebas.md`](CU-01-diseno-pruebas.md) | CU-01 · Consultar citas | RF-01 | 3 | `CU01ConsultarCitasAceptacionTest` |
| [`CU-02-diseno-pruebas.md`](CU-02-diseno-pruebas.md) | CU-02 · Notificaciones | RF-02 | 18 | `CU02NotificacionAceptacionTest` |
| [`CU-03-diseno-pruebas.md`](CU-03-diseno-pruebas.md) | CU-03 · Historial de pruebas | RF-03 | 12 | `CU03HistorialPruebasAceptacionTest` |
| [`CU-04-diseno-pruebas.md`](CU-04-diseno-pruebas.md) | CU-04 · Incidencias y encuestas | RF-04 | 20 | `CU04IncidenciaEncuestaAceptacionTest` |
| [`CU-05-diseno-pruebas.md`](CU-05-diseno-pruebas.md) | CU-05 · Información de seguimiento | RF-05 | 12 | `CU05InformacionSeguimientoAceptacionTest` |
| [`CU-06-diseno-pruebas.md`](CU-06-diseno-pruebas.md) | CU-06 · Prescribir pruebas | RF-06 | 16 | `CU06PrescribirPruebasAceptacionTest` |
| [`CU-07-diseno-pruebas.md`](CU-07-diseno-pruebas.md) | CU-07 · Seguimiento periódico | RF-07 | 18 | `CU07SeguimientoAceptacionTest` |
| [`CU-08-diseno-pruebas.md`](CU-08-diseno-pruebas.md) | CU-08 · Estado de solicitudes | RF-08 | 19 | `CU08EstadoSolicitudesAceptacionTest` |
| [`CU-09-diseno-pruebas.md`](CU-09-diseno-pruebas.md) | CU-09 · Informes clínicos | RF-09 | 25 | `CU09InformeClinicoAceptacionTest` |
| [`CU-10-diseno-pruebas.md`](CU-10-diseno-pruebas.md) | CU-10 · Registro de realización | RF-10 | 21 | `CU10RegistroRealizacionAceptacionTest` |
| [`CU-11-diseno-pruebas.md`](CU-11-diseno-pruebas.md) | CU-11 · Estadísticas del médico | RF-11 | 12 | `CU11EstadisticaMedicoAceptacionTest` |
| [`CU-12-diseno-pruebas.md`](CU-12-diseno-pruebas.md) | CU-12 · Gestión de pacientes | RF-12 | 25 | `CU12GestionPacientesAceptacionTest` |
| [`CU-13-diseno-pruebas.md`](CU-13-diseno-pruebas.md) | CU-13 · Gestión de citas | RF-13 | 18 | `CU13GestionCitasAceptacionTest` |
| [`CU-14-diseno-pruebas.md`](CU-14-diseno-pruebas.md) | CU-14 · Agendas médicas | RF-14 | 29 | `CU14AgendaMedicaAceptacionTest` |
| [`CU-15-diseno-pruebas.md`](CU-15-diseno-pruebas.md) | CU-15 · Listas de espera | RF-15 | 32 | `CU15ListaEsperaAceptacionTest` |
| [`CU-16-diseno-pruebas.md`](CU-16-diseno-pruebas.md) | CU-16 · Informes operativos | RF-16 | 19 | `CU16InformeOperativoAceptacionTest` |
| [`CU-17-diseno-pruebas.md`](CU-17-diseno-pruebas.md) | CU-17 · Parámetros maestros | RF-17 | 28 | `CU17ParametrosMaestrosAceptacionTest` |
| [`CU-18-diseno-pruebas.md`](CU-18-diseno-pruebas.md) | CU-18 · Usuarios y roles | RF-18 | 28 | `CU18GestionUsuariosAceptacionTest` |
| [`CU-19-diseno-pruebas.md`](CU-19-diseno-pruebas.md) | CU-19 · Auditoría | RF-19 | 24 | `CU19AuditoriaAceptacionTest` |
| [`CU-20-diseno-pruebas.md`](CU-20-diseno-pruebas.md) | CU-20 · Integración hospitalaria | RF-20 | 31 | `CU20IntegracionHospitalariaAceptacionTest` |
| [`CU-21-diseno-pruebas.md`](CU-21-diseno-pruebas.md) | CU-21 · Estadísticas globales | RF-21 | 28 | `CU21EstadisticaGlobalAceptacionTest` |

**Criterio de selección:** en cada documento se aplica **each-use** (cada flujo
del CU se ejecuta al menos una vez) y **pairwise** (cada par de valores de los
factores aparece en algún caso). Cuando el producto cartesiano es pequeño, el
conjunto pairwise coincide con el producto; cuando una combinación inválida
determina por sí sola el resultado, se prueba como **valor límite** en lugar de
cruzarla con todos los factores. Los casos pairwise que no se automatizan se
marcan como hueco y se remiten a la suite legacy correspondiente.

## 7. Lógica de las pruebas de aceptación

Cada clase de aceptación sigue el patrón **Arreglo → Actuación → Aserción**
(*given/when/then*) y cubre, como mínimo, estos cuatro ejes:

1. **Criterio de aceptación principal** del CU (flujo feliz con el servicio real
   y repositorios en memoria).
2. **Control de acceso por rol** (RNF-SEG-01): el rol autorizado puede operar y
   el no autorizado recibe `AccesoDenegado`.
3. **Validaciones de entrada** (RNF-FUN-01): datos obligatorios nulos o
   transiciones no permitidas producen `ValidacionIncorrecta`; una entidad
   inexistente produce `EntidadNoEncontrada`.
4. **Auditoría** (RNF-SEG-02): se comprueba que `AuditoriaStub` registró el
   acceso o la operación con la acción esperada.

No se usan frameworks web ni base de datos: el dominio se prueba con dobles, tal
como exige `AGENTS.md`.

## 8. Trazabilidad RF → CU → iteración → prueba

Leyenda de estado:

- **Nueva**: cubierto por una prueba de aceptación nueva en `aceptacion/`.
- **Legacy**: cubierto por pruebas ya existentes en el repositorio.
- **Nueva + legacy**: ambas cosas.
- **Pendiente**: sin pruebas (ver sección 10).

| CU | RF | Iteración | Nombre | Prueba de aceptación nueva | Otras pruebas (legacy) |
| --- | --- | --- | --- | --- | --- |
| CU-01 | RF-01 | It. 1 | Gestionar citas del paciente | `CU01ConsultarCitasAceptacionTest` | `ConsultarCitasClienteTest` |
| CU-02 | RF-02 | It. 2 | Notificaciones y recordatorios | `CU02NotificacionAceptacionTest` | `NotificacionAceptacionTest`, `Notificacion*Test`, `PlantillasNotificacionTest`, `PoliticaNotificacionStubTest`, `ProveedorNotificacionesStubTest` (servidor); `Notificacion*Test` (cliente) |
| CU-03 | RF-03 | It. 3 | Consultar historial de pruebas | `CU03HistorialPruebasAceptacionTest` | `HistorialPruebasAceptacionTest`, `HistorialPruebasServiceImplTest`, `HistorialPruebasControllerImplTest`, `EntradaHistorialPruebaTest` (servidor); `HistorialPruebas*Test`, `EntradaHistorialPruebaDTOTest` (cliente) |
| CU-04 | RF-04 | It. 3 | Reportar incidencias y encuestas | `CU04IncidenciaEncuestaAceptacionTest` | — |
| CU-05 | RF-05 | It. 2 | Consultar información de seguimiento | `CU05InformacionSeguimientoAceptacionTest` | `InformacionSeguimientoAceptacionTest`, `InformacionSeguimientoListadoTest`, `InformacionSeguimientoRecomendacionesTest`, `InformacionSeguimientoControllerImplTest` (servidor); `InformacionSeguimiento*Test` (cliente) |
| CU-06 | RF-06 | It. 1 | Prescribir pruebas diagnósticas | `CU06PrescribirPruebasAceptacionTest` | `PrescribirPruebasServiceTest`, `PrescribirPruebasControllerTest` (servidor); `PrescribirPruebasClienteTest` (cliente) |
| CU-07 | RF-07 | It. 2 | Programar seguimiento periódico | `CU07SeguimientoAceptacionTest` | `SeguimientoServiceTest` (servidor); `SeguimientoClienteTest` (cliente) |
| CU-08 | RF-08 | It. 3 | Consultar estado de solicitudes y agendas | `CU08EstadoSolicitudesAceptacionTest` | `EstadoSolicitudesAceptacionTest`, `EstadoSolicitudesListadoTest`, `EstadoSolicitudesActualizacionTest`, `EstadoSolicitudesAgendaTest`, `EstadoSolicitudesControllerImplTest`, `SolicitudEstadoTest` (servidor); `EstadoSolicitudes*Test`, `SolicitudEstadoDTOTest` (cliente) |
| CU-09 | RF-09 | It. 1 | Gestionar informes clínicos e imágenes | `CU09InformeClinicoAceptacionTest` | `InformesClinicosServiceTest`, `InformesClinicosControllerTest`, `InformeClinicoRepositoryMemoriaTest` (servidor); `InformesClinicosClienteTest` (cliente) |
| CU-10 | RF-10 | It. 2 | Registrar realización de la prueba e incidencias | `CU10RegistroRealizacionAceptacionTest` | `RegistroRealizacionServiceTest`, `RegistroRealizacionControllerTest` (servidor); `RegistroRealizacionClienteTest` (cliente) |
| CU-11 | RF-11 | It. 3 | Consultar estadísticas del médico | `CU11EstadisticaMedicoAceptacionTest` | — |
| CU-12 | RF-12 | It. 1 | Gestionar ciclo de vida de pacientes | `CU12GestionPacientesAceptacionTest` | `GestionPacientesServiceTest`, `GestionPacientesControllerTest`, `PacienteRepositoryMemoriaTest` (servidor); `GestionPacientesClienteTest` (cliente) |
| CU-13 | RF-13 | It. 1 | Gestionar citas | `CU13GestionCitasAceptacionTest` | `GestionCitasServiceTest`, `GestionCitasControllerTest` (servidor); `GestionCitasClienteTest`, `CitaControllerClienteTest` (cliente) |
| CU-14 | RF-14 | It. 3 | Configurar y gestionar agendas médicas | `CU14AgendaMedicaAceptacionTest` | `HuecoAgendaTest` (servidor); `HuecoAgendaDTOTest` (cliente) |
| CU-15 | RF-15 | It. 2 | Listas de espera, prioridades y huecos | `CU15ListaEsperaAceptacionTest` | `ListaEsperaAceptacionTest`, `ListaEsperaAgregarTest`, `ListaEsperaListarYReordenarTest`, `ListaEsperaHuecosYAsignacionTest`, `ListaEsperaControllerImplTest`, `ListaEsperaRepositoryMemoriaTest`, `ListaEsperaTest` (servidor); `ListaEspera*Test` (cliente) |
| CU-16 | RF-16 | It. 3 | Generar informes operativos | `CU16InformeOperativoAceptacionTest` | `InformeOperativoAceptacionTest`, `InformeOperativoServiceImplTest`, `InformeOperativoControllerImplTest`, `InformeOperativoTest` (servidor); `InformeOperativo*Test` (cliente) |
| CU-17 | RF-17 | It. 1 | Configurar parámetros maestros | `CU17ParametrosMaestrosAceptacionTest` | `ParametrosMaestrosServiceTest`, `ParametrosMaestrosControllerTest`, `ParametrosMaestrosRepositoryMemoriaTest`, `ParametrosMaestrosCoberturaTest` (servidor); `ConfigurarParametrosMaestrosClienteTest`, `ConfigurarParametrosMaestrosCoberturaTest` (cliente) |
| CU-18 | RF-18 | It. 1 | Gestionar usuarios, roles y permisos | `CU18GestionUsuariosAceptacionTest` | `GestionUsuariosServiceTest`, `GestionUsuariosControllerTest`, `ServicioAutenticacionSSOMemoriaTest`, `AuditoriaStubTest` (servidor) |
| CU-19 | RF-19 | It. 2 | Registrar y consultar pistas de auditoría | `CU19AuditoriaAceptacionTest` | `AuditoriaServiceImplTest`, `AuditoriaControllerImplTest`, `AuditoriaStubTest` (servidor); `AuditoriaApiClientRestTest`, `AuditoriaControllerTest` (cliente) |
| CU-20 | RF-20 | It. 3 | Integrar con sistemas hospitalarios | `CU20IntegracionHospitalariaAceptacionTest` | `ServicioIntegracionHospitalariaImpl` (prueba de integración) |
| CU-21 | RF-21 | It. 3 | Generar estadísticas globales | `CU21EstadisticaGlobalAceptacionTest` | `EstadisticaGlobalAceptacionTest`, `EstadisticaGlobalServiceImplTest`, `EstadisticaGlobalControllerImplTest`, `EstadisticasGlobalesTest`, `FilaEstadisticaTest` (servidor); `EstadisticaGlobal*Test`, `EstadisticasGlobalesDTOTest`, `FilaEstadisticaDTOTest` (cliente) |

## 9. Pruebas de aceptación nuevas

Estas **21 clases** suman **438 casos de aceptación** y viven en
`servidor/src/test/java/es/sescam/servidor/aceptacion/`:

| Clase | CU | Casos | Criterio principal |
| --- | --- | --- | --- |
| `CU01ConsultarCitasAceptacionTest` | CU-01 | 3 | Listar las citas del paciente y validar el identificador |
| `CU02NotificacionAceptacionTest` | CU-02 | 18 | Recordatorios, preparación, aviso de informe y control de acceso |
| `CU03HistorialPruebasAceptacionTest` | CU-03 | 12 | Historial propio, detalle del informe y aislamiento entre pacientes |
| `CU04IncidenciaEncuestaAceptacionTest` | CU-04 | 20 | Registro de incidencias y encuestas |
| `CU05InformacionSeguimientoAceptacionTest` | CU-05 | 12 | Seguimientos, revisiones y recomendaciones |
| `CU06PrescribirPruebasAceptacionTest` | CU-06 | 16 | Prescripción con validación de preparación/contraste |
| `CU07SeguimientoAceptacionTest` | CU-07 | 18 | Programación y reprogramación del seguimiento |
| `CU08EstadoSolicitudesAceptacionTest` | CU-08 | 19 | Estado de solicitudes y disponibilidad de agenda |
| `CU09InformeClinicoAceptacionTest` | CU-09 | 25 | Emisión y consulta de informes clínicos |
| `CU10RegistroRealizacionAceptacionTest` | CU-10 | 21 | Registro de la realización y de incidencias |
| `CU11EstadisticaMedicoAceptacionTest` | CU-11 | 12 | Estadísticas del médico |
| `CU12GestionPacientesAceptacionTest` | CU-12 | 25 | Alta, modificación y consulta de pacientes |
| `CU13GestionCitasAceptacionTest` | CU-13 | 18 | Asignación, reprogramación y cancelación de citas |
| `CU14AgendaMedicaAceptacionTest` | CU-14 | 29 | Configuración de agendas y huecos |
| `CU15ListaEsperaAceptacionTest` | CU-15 | 32 | Prioridades, huecos y asignación de la siguiente entrada |
| `CU16InformeOperativoAceptacionTest` | CU-16 | 19 | Ocupación, tiempos de espera, cancelaciones y exportación |
| `CU17ParametrosMaestrosAceptacionTest` | CU-17 | 28 | Configuración de parámetros maestros |
| `CU18GestionUsuariosAceptacionTest` | CU-18 | 28 | Usuarios, roles y permisos |
| `CU19AuditoriaAceptacionTest` | CU-19 | 24 | Registro y consulta de pistas de auditoría |
| `CU20IntegracionHospitalariaAceptacionTest` | CU-20 | 31 | SSO, esquemas HL7/FHIR/DICOM, auditoría y reintentos |
| `CU21EstadisticaGlobalAceptacionTest` | CU-21 | 28 | Estadísticas globales y exportación consolidada |

Todas las clases verifican además el control de acceso por rol (RNF-SEG-01),
las validaciones con las excepciones comunes (`ValidacionIncorrecta`,
`AccesoDenegado`, `EntidadNoEncontrada`) y, cuando aplica, la auditoría del
acceso (RNF-SEG-02).

## 10. Integración hospitalaria (CU-20)

CU-20 (integración con sistemas hospitalarios) queda cubierto por
`CU20IntegracionHospitalariaAceptacionTest` (31 casos) sobre el contrato
`ServicioIntegracionHospitalaria` y su implementación
`ServicioIntegracionHospitalariaImpl`, versionados en esta rama. La prueba usa
los stubs de HCE, Admisión y RIS/PACS, un `ServicioSesionIntegracionSSO` sobre
`ServicioAutenticacionSSOMemoria`, un `Clock` fijo y un repositorio de fallos en
memoria; no hay red ni datos clínicos reales.

## 11. Pruebas legacy y plan de retirada

Las pruebas marcadas como **legacy** siguen siendo válidas y no se han tocado en
la issue #94. Su división, parametrización y posibles solapes con las pruebas de
aceptación nuevas se resolverán en issues posteriores. No se elimina ninguna
prueba mientras no exista una equivalente que cubra los mismos criterios y sin
debilitar comprobaciones.

## 12. Evidencia de ejecución

Validación realizada sobre `HEAD` de la rama `feature/refactor-tests-94` en un
*worktree* aislado (`val-94`), con `-Djacoco.skip=true` por el JDK 25 local:

| Módulo | Tests | Fallos | Errores | Omitidos |
| --- | --- | --- | --- | --- |
| `servidor` | 742 | 0 | 0 | 0 |
| `cliente` | 178 | 0 | 0 | 0 |
| **Total** | **920** | **0** | **0** | **0** |

De los 742 tests del servidor, **438** corresponden a las pruebas de aceptación
de la sección 9. El resto son pruebas de servicio, controlador, repositorio y
aceptación ya existentes que se mantienen sin debilitar.

Comando ejecutado:

```bash
mvn -B "-Djacoco.skip=true" test
```

## 13. Resumen de pendientes

- Confirmar en CI (Java 21) el cumplimiento de los umbrales de cobertura
  (≥ 80 % / ≥ 60 %) con el informe de JaCoCo; en local con JDK 25 no es
  certificable.
- Validación humana de las 21 fichas de diseño (marcadas como `PROPUESTA (IA)`)
  por parte de calidad (Raúl Arroyo).
- Abrir la PR a `develop` con `Closes #94` y la etiqueta `ai-assisted`.
