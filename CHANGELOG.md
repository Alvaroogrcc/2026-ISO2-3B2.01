# Changelog

Todas las novedades destacables de este proyecto se documentan en este archivo.
El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el
proyecto sigue [Semantic Versioning](https://semver.org/lang/es/).

## [Unreleased]

### Changed

- Refactorización de la suite de pruebas (issue #94): eliminado test vacío
  `ArranqueTest`, divididas las clases gigantes `NotificacionServiceImplTest`
  (676 líneas → 6 clases), `ListaEsperaServiceImplTest` (658 líneas → 4 clases),
  `EstadoSolicitudesServiceImplTest` (393 líneas → 4 clases) e
  `InformacionSeguimientoServiceImplTest` (383 líneas → 3 clases), extraídos
  dobles de prueba como clases independientes (`CitaRepositoryConNulo`,
  `CitaServiceEspia`, `ListaEsperaRepositoryFalso`), y parametrizadas las
  validaciones repetidas con `@ParameterizedTest` y `@ValueSource`. La suite
  pasa de 494 a 500 tests, todos en verde, sin eliminar ni relajar ninguna
  comprobación.

## [0.3.0] - 07/12/2026

### Added

- CU-03 (issue #22): historial de pruebas diagnósticas del paciente con consulta
  de pruebas realizadas o informadas, detalle e informe asociado, acceso por DNI
  del paciente y auditoría de cada consulta.
- CU-08 (issue #27): consulta del estado de solicitudes y de la disponibilidad
  de agendas del médico, con actualización del estado por admisión y auditoría
  de cada consulta.
- CU-16 (issue #35): informes operativos de ocupación de agendas, tiempos de
  espera y cancelaciones, con exportación a CSV y auditoría de cada generación.
- CU-21 (issue #40): estadísticas globales y reporte consolidado por módulo, rol,
  tipo de prueba y estado, con filtros, exportación CSV y acceso exclusivo del
  administrador.
- CU-20 (issue #39): integración con sistemas hospitalarios mediante SSO
  corporativo, HCE (HL7/FHIR), Admisión y RIS/PACS (DICOM), con validación de
  esquemas antes de procesar, auditoría centralizada, registro de fallos y
  reintentos automáticos.
- Contratos de servidor `ServicioIntegracionHospitalaria`,
  `ServicioSesionIntegracion`, `ValidadorEsquemaIntegracion`,
  `FalloIntegracionRepository` e `IntegracionHospitalariaController`, con
  implementaciones en memoria, validadores HL7/FHIR/DICOM y stubs de integración.
- Contratos de cliente `IntegracionHospitalariaApiClient`,
  `IntegracionHospitalariaController` e `IntegracionHospitalariaView`, DTOs de
  integración y pestaña Swing «Integración hospitalaria».

### Notes

- La integración real con SSO, HCE, Admisión y RIS/PACS queda pendiente de la
  Iteración 5: el repositorio solo contiene stubs y contratos, sin credenciales
  ni extremos corporativos.

## [0.2.0] - 30/11/2026

### Added

- CU-02 (issue #21): notificaciones y recordatorios con histórico, reintento y
  pestaña Swing de notificaciones.
- CU-05 (issue #24): información de seguimiento y revisiones con consulta,
  recomendaciones y control de permisos.
- CU-15 (issue #34): gestión de listas de espera con prioridades y huecos.
- CU-19 (issue #38): auditoría de actividades y accesos con registro y consulta
  de pistas de auditoría.
- CU-07 (issue #26): programación de pruebas de seguimiento con periodicidad y
  número de seguimientos, generación de necesidades de cita futuras, consulta por
  paciente, cancelación con liberación de cita y reprogramación.
- Contratos de servidor `SeguimientoService`, `SeguimientoController`,
  `ReglaSeguimientoRepository` y `SeguimientoRepository` con implementaciones en
  memoria y auditoría de la regla aplicada.
- Contratos de cliente `SeguimientoApiClient`, `SeguimientoView`, DTOs de
  seguimiento y pestaña Swing «Seguimientos».
- Pruebas automáticas del servicio y del cliente para los criterios de aceptación
  del CU-07.
- CU-10 (issue #29): registro de la realización efectiva de pruebas por parte
  del médico, con documentación de incidencias vinculadas a la prueba y al
  paciente, paso de la cita a `REALIZADA` y registro de fecha y hora.
- Contratos `RegistroRealizacionApiClient`, `RegistroRealizacionController` y
  `RegistroRealizacionView`, con sus implementaciones y DTOs en el cliente.
- Servicio `RegistroRealizacionService` con control de rol `MEDICO`,
  validaciones y auditoría de todos los accesos a datos clínicos.
- Pestaña «Realización de pruebas» en el cliente y etapa de demostración en el
  servidor.
- Pruebas automáticas de criterios de aceptación, permisos, validaciones y
  auditoría del CU-10.
- Matriz de trazabilidad RF → CU → módulo → prueba en `README.md`.

### Changed

- La pestaña «Citas» pasa a identificarse como CU-01/CU-13; el CU-07 corresponde a
  «Seguimientos».

### Notes

- Los contratos del CU-07 quedan registrados en `DECISIONS.md` §4.
- Versiones de la release: `pom` padre `0.2.0`; módulos `servidor` y `cliente` `1.13.0`.
