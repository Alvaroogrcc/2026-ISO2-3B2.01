# Changelog

Todas las novedades destacables de este proyecto se documentan en este archivo.
El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el
proyecto sigue [Semantic Versioning](https://semver.org/lang/es/).

## [Unreleased]

## [1.0.0] - 13/12/2026

### Added

- Pruebas de aceptación de CU-01 a CU-21 en el servidor, con fichas de diseño de
  pruebas, matriz de trazabilidad y documentación en `docs/testing/`.
- Diagramas de casos de uso y de secuencia de CU-01 a CU-21 en `docs/diagramas/`.
- Actas de las reuniones 1 a 7 en `docs/reuniones/actas/`.
- Documentación de testing y actualización de `AGENTS.md` con el procedimiento de
  diseño y documentación de pruebas.

### Changed

- Versiones publicadas: `1.0.0` en el POM padre y `1.22.0` en `servidor` y
  `cliente`.
- `GET /version` devuelve `1.0.0`.
- Dependencia de pruebas: JUnit `6.1.3`.
- Entrega final con las interfaces congeladas.

## [0.3.1] - 08/12/2026

### Added

- Servidor HTTP/JSON real sobre `com.sun.net.httpserver`, con autenticación por
  token SSO, contrato de errores 400/401/403/404/500 y endpoints por recurso
  (`POST /api/v1/{recurso}/{operacion}`).
- DTO restaurados en `cliente/model`; el servidor construye el JSON en su
  frontera sin depender de clases del cliente y sin módulo `comun`.
- Clientes API reales en el cliente mediante `ApiClienteProxy` sobre
  `java.net.http.HttpClient`; los antiguos stubs quedan como `*ApiClientDemo`
  para pruebas sin red.
- Datos de demostración en el arranque del servidor (paciente, médico, catálogo,
  agenda, cita, solicitudes e informe).
- Pestaña «Incidencias y encuestas» (CU-04) en el cliente y valores de
  demostración por defecto en los formularios.
- Pruebas de integración HTTP del servidor y del proxy cliente.
- Login con tres usuarios demo agrupados por rol y pestañas filtradas.
- Tabla de resultados y pestaña de detalle en todos los paneles.
- CU-01 paciente: confirmar cita, solicitar cambio y cancelar.
- CU-13: aceptar o rechazar solicitudes de cambio de cita.
- CU-18: pestaña de usuarios, roles y permisos.
- Admisión asumida por el Administrador en la demo.

### Changed

- El cliente ya no simula las respuestas: las peticiones viajan al servidor por
  HTTP y el token del panel de identidad se envía en `Authorization`.
- Versiones: `0.3.1` / `1.22.0` en la rama de release y
  `0.3.1-SNAPSHOT` / `1.22.0-SNAPSHOT` en `develop`.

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
