# Changelog

Todas las novedades destacables de este proyecto se documentan en este archivo.
El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el
proyecto sigue [Semantic Versioning](https://semver.org/lang/es/).

## [Unreleased]

### Added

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

### Changed

- La pestaña «Citas» pasa a identificarse como CU-01/CU-13; el CU-07 corresponde a
  «Seguimientos».

### Notes

- Los contratos del CU-07 son una propuesta de IA pendiente de ratificación por
  Víctor Bravo; véase `DECISIONS.md` §4.
