# Matriz de trazabilidad de pruebas

**Estado:** PROPUESTA (IA) — pendiente de validación humana (calidad: Raúl Arroyo)
**Fecha:** 10/12/2026
**Ámbito:** rediseño de pruebas por CU según la sección 12 de `AGENTS.md` (issue #94)

Esta matriz relaciona cada requisito funcional (RF) con su caso de uso (CU), el
módulo, el criterio de aceptación documentado en la ficha de diseño, el
identificador `TC-CU-NN-XX`, la clase de prueba y el método JUnit. El detalle de
cada criterio de aceptación (CA-1, CA-2, …) figura en la sección 1 de la ficha
`docs/testing/CU-NN-diseno-pruebas.md`; aquí se referencia para no duplicar texto.

## Resumen por caso de uso

| CU | Nombre | Módulo | Nº de casos | Ficha de diseño | Clase de aceptación |
|---|---|---|---|---|---|
| CU-01 | Gestionar citas del paciente | `servidor` | 3 | [`CU-01-diseno-pruebas.md`](CU-01-diseno-pruebas.md) | `CU01ConsultarCitasAceptacionTest` |
| CU-02 | Notificaciones y recordatorios | `servidor` | 18 | [`CU-02-diseno-pruebas.md`](CU-02-diseno-pruebas.md) | `CU02NotificacionAceptacionTest` |
| CU-03 | Consultar historial de pruebas | `servidor` | 12 | [`CU-03-diseno-pruebas.md`](CU-03-diseno-pruebas.md) | `CU03HistorialPruebasAceptacionTest` |
| CU-04 | Reportar incidencias y encuestas | `servidor` | 20 | [`CU-04-diseno-pruebas.md`](CU-04-diseno-pruebas.md) | `CU04IncidenciaEncuestaAceptacionTest` |
| CU-05 | Consultar información de seguimiento | `servidor` | 12 | [`CU-05-diseno-pruebas.md`](CU-05-diseno-pruebas.md) | `CU05InformacionSeguimientoAceptacionTest` |
| CU-06 | Prescribir pruebas diagnósticas | `servidor` | 16 | [`CU-06-diseno-pruebas.md`](CU-06-diseno-pruebas.md) | `CU06PrescribirPruebasAceptacionTest` |
| CU-07 | Programar seguimiento periódico | `servidor` | 18 | [`CU-07-diseno-pruebas.md`](CU-07-diseno-pruebas.md) | `CU07SeguimientoAceptacionTest` |
| CU-08 | Consultar estado de solicitudes y agendas | `servidor` | 19 | [`CU-08-diseno-pruebas.md`](CU-08-diseno-pruebas.md) | `CU08EstadoSolicitudesAceptacionTest` |
| CU-09 | Gestionar informes clínicos e imágenes | `servidor` | 25 | [`CU-09-diseno-pruebas.md`](CU-09-diseno-pruebas.md) | `CU09InformeClinicoAceptacionTest` |
| CU-10 | Registrar realización de la prueba e incidencias | `servidor` | 21 | [`CU-10-diseno-pruebas.md`](CU-10-diseno-pruebas.md) | `CU10RegistroRealizacionAceptacionTest` |
| CU-11 | Consultar estadísticas del médico | `servidor` | 12 | [`CU-11-diseno-pruebas.md`](CU-11-diseno-pruebas.md) | `CU11EstadisticaMedicoAceptacionTest` |
| CU-12 | Gestionar ciclo de vida de pacientes | `servidor` | 25 | [`CU-12-diseno-pruebas.md`](CU-12-diseno-pruebas.md) | `CU12GestionPacientesAceptacionTest` |
| CU-13 | Gestionar citas | `servidor` | 18 | [`CU-13-diseno-pruebas.md`](CU-13-diseno-pruebas.md) | `CU13GestionCitasAceptacionTest` |
| CU-14 | Configurar y gestionar agendas médicas | `servidor` | 29 | [`CU-14-diseno-pruebas.md`](CU-14-diseno-pruebas.md) | `CU14AgendaMedicaAceptacionTest` |
| CU-15 | Listas de espera, prioridades y huecos | `servidor` | 32 | [`CU-15-diseno-pruebas.md`](CU-15-diseno-pruebas.md) | `CU15ListaEsperaAceptacionTest` |
| CU-16 | Generar informes operativos | `servidor` | 19 | [`CU-16-diseno-pruebas.md`](CU-16-diseno-pruebas.md) | `CU16InformeOperativoAceptacionTest` |
| CU-17 | Configurar parámetros maestros | `servidor` | 28 | [`CU-17-diseno-pruebas.md`](CU-17-diseno-pruebas.md) | `CU17ParametrosMaestrosAceptacionTest` |
| CU-18 | Gestionar usuarios, roles y permisos | `servidor` | 28 | [`CU-18-diseno-pruebas.md`](CU-18-diseno-pruebas.md) | `CU18GestionUsuariosAceptacionTest` |
| CU-19 | Registrar y consultar pistas de auditoría | `servidor` | 24 | [`CU-19-diseno-pruebas.md`](CU-19-diseno-pruebas.md) | `CU19AuditoriaAceptacionTest` |
| CU-20 | Integrar con sistemas hospitalarios | `servidor` | 31 | [`CU-20-diseno-pruebas.md`](CU-20-diseno-pruebas.md) | `CU20IntegracionHospitalariaAceptacionTest` |
| CU-21 | Generar estadísticas globales | `servidor` | 28 | [`CU-21-diseno-pruebas.md`](CU-21-diseno-pruebas.md) | `CU21EstadisticaGlobalAceptacionTest` |

**Total de casos de aceptación:** 438.

> Nota: la trazabilidad por método se completa en la tabla siguiente. Los métodos
> `@ParameterizedTest`, si existen, comparten identificador documental por escenario.
> Esta matriz debe actualizarse cuando se añada o modifique un caso de uso.

## Trazabilidad detallada

| RF | CU | Módulo | Criterio de aceptación (ficha) | ID de prueba | Escenario | Clase de test | Método |
|---|---|---|---|---|---|---|---|
| RF-01 | CU-01 | `servidor` | CU-01 §1 | TC-CU-01-01 | Lista citas del paciente y filtra las de otros pacientes | `CU01ConsultarCitasAceptacionTest` | `listaCitasDelPacienteYFiltraOtros` |
| RF-01 | CU-01 | `servidor` | CU-01 §1 | TC-CU-01-02 | Rechaza identificador de paciente nulo | `CU01ConsultarCitasAceptacionTest` | `rechazaIdentificadorPacienteNulo` |
| RF-01 | CU-01 | `servidor` | CU-01 §1 | TC-CU-01-03 | Devuelve lista vacía cuando el paciente no tiene citas | `CU01ConsultarCitasAceptacionTest` | `devuelveListaVaciaCuandoNoHayCitas` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-01 | Un recordatorio por cita, sin duplicados, con auditoría | `CU02NotificacionAceptacionTest` | `procesaRecordatoriosUnaSolaVezYAudita` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-02 | El administrador del sistema también procesa recordatorios | `CU02NotificacionAceptacionTest` | `administradorSistemaProcesaRecordatorios` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-03 | El médico no puede procesar recordatorios | `CU02NotificacionAceptacionTest` | `medicoNoProcesaRecordatorios` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-04 | Fecha de referencia nula | `CU02NotificacionAceptacionTest` | `fechaNulaRechazada` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-05 | Una cita cancelada no genera recordatorio | `CU02NotificacionAceptacionTest` | `citaCanceladaNoGeneraRecordatorio` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-06 | El médico envía la preparación previa | `CU02NotificacionAceptacionTest` | `medicoEnviaPreparacion` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-07 | El administrativo envía la preparación previa | `CU02NotificacionAceptacionTest` | `administrativoEnviaPreparacion` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-08 | Una prueba sin preparación previa no se notifica | `CU02NotificacionAceptacionTest` | `pruebaSinPreparacionNoSeNotifica` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-09 | Identificador de solicitud nulo | `CU02NotificacionAceptacionTest` | `solicitudNulaRechazada` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-10 | Aviso de informe disponible al paciente | `CU02NotificacionAceptacionTest` | `notificaInformeDisponible` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-11 | El paciente consulta su propio histórico | `CU02NotificacionAceptacionTest` | `pacienteConsultaSuHistorico` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-12 | El administrador consulta cualquier histórico | `CU02NotificacionAceptacionTest` | `administradorConsultaHistorico` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-13 | El médico no consulta el histórico de notificaciones | `CU02NotificacionAceptacionTest` | `medicoNoConsultaHistorico` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-14 | Un paciente no consulta el histórico de otro paciente | `CU02NotificacionAceptacionTest` | `pacienteNoConsultaHistoricoAjeno` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-15 | Identificador de paciente nulo en el histórico | `CU02NotificacionAceptacionTest` | `pacienteNuloEnHistoricoRechazado` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-16 | Reintento de una notificación fallida | `CU02NotificacionAceptacionTest` | `reintentaNotificacionFallida` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-17 | No se reintenta una notificación no fallida | `CU02NotificacionAceptacionTest` | `noReintentaNotificacionEnviada` |
| RF-02 | CU-02 | `servidor` | CU-02 §1 | TC-CU-02-18 | Reintento masivo de notificaciones pendientes | `CU02NotificacionAceptacionTest` | `reintentaPendientes` |
| RF-03 | CU-03 | `servidor` | CU-03 §1 | TC-CU-03-01 | El paciente lista sus pruebas completadas y se audita | `CU03HistorialPruebasAceptacionTest` | `listaPruebasCompletadas` |
| RF-03 | CU-03 | `servidor` | CU-03 §1 | TC-CU-03-02 | El detalle incluye el contenido del informe y audita | `CU03HistorialPruebasAceptacionTest` | `detalleIncluyeContenido` |
| RF-03 | CU-03 | `servidor` | CU-03 §1 | TC-CU-03-03 | Un paciente sin pruebas completadas obtiene lista vacía | `CU03HistorialPruebasAceptacionTest` | `pacienteSinPruebasListaVacia` |
| RF-03 | CU-03 | `servidor` | CU-03 §1 | TC-CU-03-04 | El historial se ordena de más reciente a más antigua | `CU03HistorialPruebasAceptacionTest` | `ordenDescendente` |
| RF-03 | CU-03 | `servidor` | CU-03 §1 | TC-CU-03-05 | El resumen se trunca y el detalle conserva el contenido completo | `CU03HistorialPruebasAceptacionTest` | `resumenTruncado` |
| RF-03 | CU-03 | `servidor` | CU-03 §1 | TC-CU-03-06 | El médico no accede al historial | `CU03HistorialPruebasAceptacionTest` | `medicoNoAccede` |
| RF-03 | CU-03 | `servidor` | CU-03 §1 | TC-CU-03-07 | Un usuario nulo es rechazado | `CU03HistorialPruebasAceptacionTest` | `usuarioNuloRechazado` |
| RF-03 | CU-03 | `servidor` | CU-03 §1 | TC-CU-03-08 | Un paciente sin registro asociado es rechazado | `CU03HistorialPruebasAceptacionTest` | `pacienteNoIdentificable` |
| RF-03 | CU-03 | `servidor` | CU-03 §1 | TC-CU-03-09 | No se consulta el detalle de otro paciente | `CU03HistorialPruebasAceptacionTest` | `detalleAjenoDenegado` |
| RF-03 | CU-03 | `servidor` | CU-03 §1 | TC-CU-03-10 | Identificador nulo en el detalle | `CU03HistorialPruebasAceptacionTest` | `idNuloEnDetalle` |
| RF-03 | CU-03 | `servidor` | CU-03 §1 | TC-CU-03-11 | Detalle de una prueba inexistente | `CU03HistorialPruebasAceptacionTest` | `detalleInexistente` |
| RF-03 | CU-03 | `servidor` | CU-03 §1 | TC-CU-03-12 | Detalle de una prueba no completada | `CU03HistorialPruebasAceptacionTest` | `detalleNoCompletado` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-01 | El paciente registra una incidencia normalizada | `CU04IncidenciaEncuestaAceptacionTest` | `registraIncidenciaNormalizada` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-02 | El paciente consulta su incidencia | `CU04IncidenciaEncuestaAceptacionTest` | `consultaIncidenciaPropia` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-03 | La administración lista las incidencias | `CU04IncidenciaEncuestaAceptacionTest` | `administracionListaIncidencias` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-04 | La administración cambia el estado de la incidencia | `CU04IncidenciaEncuestaAceptacionTest` | `administracionCambiaEstado` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-05 | Solo el paciente registra incidencias | `CU04IncidenciaEncuestaAceptacionTest` | `soloPacienteRegistra` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-06 | Categoría en blanco rechazada | `CU04IncidenciaEncuestaAceptacionTest` | `categoriaBlancaRechazada` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-07 | Descripción nula rechazada | `CU04IncidenciaEncuestaAceptacionTest` | `descripcionNulaRechazada` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-08 | No se registra una incidencia sobre una prueba ajena | `CU04IncidenciaEncuestaAceptacionTest` | `incidenciaSobrePruebaAjena` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-09 | No se registra una incidencia sobre una prueba inexistente | `CU04IncidenciaEncuestaAceptacionTest` | `incidenciaSobrePruebaInexistente` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-10 | Un paciente no consulta la incidencia de otro | `CU04IncidenciaEncuestaAceptacionTest` | `pacienteNoConsultaIncidenciaAjena` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-11 | Identificador de incidencia nulo | `CU04IncidenciaEncuestaAceptacionTest` | `incidenciaIdNulo` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-12 | Incidencia inexistente | `CU04IncidenciaEncuestaAceptacionTest` | `incidenciaInexistente` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-13 | El paciente no lista incidencias | `CU04IncidenciaEncuestaAceptacionTest` | `pacienteNoListaIncidencias` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-14 | El paciente valora una prueba realizada | `CU04IncidenciaEncuestaAceptacionTest` | `respondeEncuestaValida` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-15 | Una prueba solo se valora una vez | `CU04IncidenciaEncuestaAceptacionTest` | `encuestaDuplicadaRechazada` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-16 | Puntuación 0 rechazada | `CU04IncidenciaEncuestaAceptacionTest` | `puntuacionCeroRechazada` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-17 | Puntuación 6 rechazada | `CU04IncidenciaEncuestaAceptacionTest` | `puntuacionSeisRechazada` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-18 | No se valora una prueba no realizada | `CU04IncidenciaEncuestaAceptacionTest` | `pruebaPendienteNoSeValora` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-19 | No se valora una prueba de otro paciente | `CU04IncidenciaEncuestaAceptacionTest` | `pruebaAjenaNoSeValora` |
| RF-04 | CU-04 | `servidor` | CU-04 §1 | TC-CU-04-20 | La administración no responde encuestas | `CU04IncidenciaEncuestaAceptacionTest` | `administracionNoRespondeEncuestas` |
| RF-05 | CU-05 | `servidor` | CU-05 §1 | TC-CU-05-01 | El paciente lista sus seguimientos ordenados | `CU05InformacionSeguimientoAceptacionTest` | `listaSeguimientosPropios` |
| RF-05 | CU-05 | `servidor` | CU-05 §1 | TC-CU-05-02 | El paciente lista sus revisiones programadas | `CU05InformacionSeguimientoAceptacionTest` | `listaRevisionesProgramadas` |
| RF-05 | CU-05 | `servidor` | CU-05 §1 | TC-CU-05-03 | El paciente consulta el detalle de su seguimiento | `CU05InformacionSeguimientoAceptacionTest` | `detalleSeguimientoPropio` |
| RF-05 | CU-05 | `servidor` | CU-05 §1 | TC-CU-05-04 | El médico consulta los seguimientos de un paciente | `CU05InformacionSeguimientoAceptacionTest` | `medicoListaPorPaciente` |
| RF-05 | CU-05 | `servidor` | CU-05 §1 | TC-CU-05-05 | El administrativo consulta los seguimientos de un paciente | `CU05InformacionSeguimientoAceptacionTest` | `administrativoListaPorPaciente` |
| RF-05 | CU-05 | `servidor` | CU-05 §1 | TC-CU-05-06 | El médico no usa la consulta de seguimientos propios | `CU05InformacionSeguimientoAceptacionTest` | `medicoNoUsaConsultaPropia` |
| RF-05 | CU-05 | `servidor` | CU-05 §1 | TC-CU-05-07 | Un paciente no lista seguimientos ajenos | `CU05InformacionSeguimientoAceptacionTest` | `pacienteNoListaAjenos` |
| RF-05 | CU-05 | `servidor` | CU-05 §1 | TC-CU-05-08 | Un paciente no consulta el detalle de un seguimiento ajeno | `CU05InformacionSeguimientoAceptacionTest` | `pacienteNoConsultaDetalleAjeno` |
| RF-05 | CU-05 | `servidor` | CU-05 §1 | TC-CU-05-09 | Identificador de seguimiento nulo | `CU05InformacionSeguimientoAceptacionTest` | `idSeguimientoNulo` |
| RF-05 | CU-05 | `servidor` | CU-05 §1 | TC-CU-05-10 | Identificador de paciente nulo | `CU05InformacionSeguimientoAceptacionTest` | `idPacienteNulo` |
| RF-05 | CU-05 | `servidor` | CU-05 §1 | TC-CU-05-11 | Detalle de un seguimiento inexistente | `CU05InformacionSeguimientoAceptacionTest` | `seguimientoInexistente` |
| RF-05 | CU-05 | `servidor` | CU-05 §1 | TC-CU-05-12 | Las revisiones excluyen los seguimientos cancelados | `CU05InformacionSeguimientoAceptacionTest` | `revisionesExcluyenCancelados` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-01 | Prescribir correctamente, aplicar catálogo y enviar a la HCE | `CU06PrescribirPruebasAceptacionTest` | `prescripcionCorrecta` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-02 | Se aplican preparación, contraste y consentimiento del catálogo | `CU06PrescribirPruebasAceptacionTest` | `aplicaAtributosDelCatalogo` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-03 | Un tipo con consentimiento obligatorio no se prescribe sin aceptarlo | `CU06PrescribirPruebasAceptacionTest` | `consentimientoObligatorio` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-04 | El administrativo no prescribe | `CU06PrescribirPruebasAceptacionTest` | `administrativoNoPrescribe` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-05 | Un usuario nulo no prescribe | `CU06PrescribirPruebasAceptacionTest` | `usuarioNuloNoPrescribe` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-06 | Prioridad nula rechazada | `CU06PrescribirPruebasAceptacionTest` | `prioridadNulaRechazada` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-07 | Indicación clínica en blanco rechazada | `CU06PrescribirPruebasAceptacionTest` | `indicacionBlancaRechazada` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-08 | Justificación en blanco rechazada | `CU06PrescribirPruebasAceptacionTest` | `justificacionBlancaRechazada` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-09 | Paciente inexistente | `CU06PrescribirPruebasAceptacionTest` | `pacienteInexistente` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-10 | Paciente dado de baja | `CU06PrescribirPruebasAceptacionTest` | `pacienteInactivo` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-11 | Médico inexistente | `CU06PrescribirPruebasAceptacionTest` | `medicoInexistente` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-12 | Tipo de prueba inexistente | `CU06PrescribirPruebasAceptacionTest` | `tipoInexistente` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-13 | El médico lista las solicitudes pendientes | `CU06PrescribirPruebasAceptacionTest` | `listaPendientes` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-14 | Identificador nulo en la consulta de solicitud | `CU06PrescribirPruebasAceptacionTest` | `obtenerIdNulo` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-15 | El médico lista el catálogo de pruebas | `CU06PrescribirPruebasAceptacionTest` | `listaCatalogo` |
| RF-06 | CU-06 | `servidor` | CU-06 §1 | TC-CU-06-16 | Un paciente no consulta solicitudes pendientes | `CU06PrescribirPruebasAceptacionTest` | `pacienteNoListaPendientes` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-01 | Programar genera citas y seguimientos consultables | `CU07SeguimientoAceptacionTest` | `programarGeneraCitasYSeguimientos` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-02 | Solo el médico programa seguimientos | `CU07SeguimientoAceptacionTest` | `soloMedicoPrograma` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-03 | Número de seguimientos no positivo | `CU07SeguimientoAceptacionTest` | `numeroNoPositivo` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-04 | Periodicidad nula | `CU07SeguimientoAceptacionTest` | `periodicidadNula` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-05 | Fecha de inicio nula | `CU07SeguimientoAceptacionTest` | `fechaInicioNula` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-06 | Identificador de solicitud nulo | `CU07SeguimientoAceptacionTest` | `solicitudIdNula` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-07 | Solicitud inexistente | `CU07SeguimientoAceptacionTest` | `solicitudInexistente` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-08 | Solicitud sin tipo de prueba | `CU07SeguimientoAceptacionTest` | `solicitudSinTipo` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-09 | Solicitud sin paciente | `CU07SeguimientoAceptacionTest` | `solicitudSinPaciente` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-10 | Solicitud sin médico | `CU07SeguimientoAceptacionTest` | `solicitudSinMedico` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-11 | Listar seguimientos con identificador nulo | `CU07SeguimientoAceptacionTest` | `listarConPacienteNulo` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-12 | Listar las reglas de seguimiento del paciente | `CU07SeguimientoAceptacionTest` | `listarReglas` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-13 | Cancelar un seguimiento libera su cita | `CU07SeguimientoAceptacionTest` | `cancelarSeguimiento` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-14 | Un seguimiento no se cancela dos veces | `CU07SeguimientoAceptacionTest` | `noCancelaDosVeces` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-15 | Reprogramar un seguimiento actualiza fecha y estado | `CU07SeguimientoAceptacionTest` | `reprogramarSeguimiento` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-16 | Un seguimiento no se reprograma dos veces | `CU07SeguimientoAceptacionTest` | `noReprogramaDosVeces` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-17 | Fecha de reprogramación nula | `CU07SeguimientoAceptacionTest` | `fechaReprogramacionNula` |
| RF-07 | CU-07 | `servidor` | CU-07 §1 | TC-CU-07-18 | Un usuario nulo no lista seguimientos | `CU07SeguimientoAceptacionTest` | `usuarioNuloNoLista` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-01 | El médico lista sus solicitudes de más reciente a más antigua | `CU08EstadoSolicitudesAceptacionTest` | `listaSolicitudesOrdenadas` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-02 | Un médico sin solicitudes obtiene una lista vacía | `CU08EstadoSolicitudesAceptacionTest` | `listaVaciaSinSolicitudes` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-03 | El médico consulta el detalle de su solicitud | `CU08EstadoSolicitudesAceptacionTest` | `detallePropio` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-04 | La agenda excluye las citas canceladas y calcula huecos | `CU08EstadoSolicitudesAceptacionTest` | `agendaExcluyeCanceladas` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-05 | Admisión asigna cita y el médico ve el nuevo estado | `CU08EstadoSolicitudesAceptacionTest` | `administrativoAsignaCita` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-06 | El administrador cancela una solicitud citada | `CU08EstadoSolicitudesAceptacionTest` | `administradorCancela` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-07 | Admisión marca una cita citada como realizada | `CU08EstadoSolicitudesAceptacionTest` | `administrativoMarcaRealizada` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-08 | Una transición de estado no permitida se rechaza | `CU08EstadoSolicitudesAceptacionTest` | `transicionNoPermitida` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-09 | Admisión no consulta las solicitudes del médico | `CU08EstadoSolicitudesAceptacionTest` | `administrativoNoLista` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-10 | El médico no puede cambiar el estado de una solicitud | `CU08EstadoSolicitudesAceptacionTest` | `medicoNoCambiaEstado` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-11 | No se consulta el detalle de otro médico | `CU08EstadoSolicitudesAceptacionTest` | `detalleDeOtroMedico` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-12 | Identificador nulo en el detalle | `CU08EstadoSolicitudesAceptacionTest` | `detalleIdNulo` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-13 | Detalle de una solicitud inexistente | `CU08EstadoSolicitudesAceptacionTest` | `detalleInexistente` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-14 | Identificador nulo al actualizar el estado | `CU08EstadoSolicitudesAceptacionTest` | `actualizarIdNulo` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-15 | Estado nulo al actualizar | `CU08EstadoSolicitudesAceptacionTest` | `actualizarEstadoNulo` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-16 | El periodo de agenda invertido se rechaza | `CU08EstadoSolicitudesAceptacionTest` | `periodoInvertido` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-17 | Fecha de inicio de agenda nula | `CU08EstadoSolicitudesAceptacionTest` | `fechaInicioAgendaNula` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-18 | Un usuario nulo no lista solicitudes | `CU08EstadoSolicitudesAceptacionTest` | `usuarioNuloNoLista` |
| RF-08 | CU-08 | `servidor` | CU-08 §1 | TC-CU-08-19 | Un médico con DNI no registrado no puede consultar | `CU08EstadoSolicitudesAceptacionTest` | `medicoNoRegistrado` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-01 | El médico crea un informe en borrador normalizando textos | `CU09InformeClinicoAceptacionTest` | `creaInformeNormalizado` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-02 | Contenido en blanco rechazado | `CU09InformeClinicoAceptacionTest` | `contenidoBlancoRechazado` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-03 | El administrativo no crea informes | `CU09InformeClinicoAceptacionTest` | `administrativoNoCrea` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-04 | El paciente no crea informes | `CU09InformeClinicoAceptacionTest` | `pacienteNoCrea` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-05 | Crear un informe sin solicitud | `CU09InformeClinicoAceptacionTest` | `crearSinSolicitud` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-06 | Crear un informe con solicitud inexistente | `CU09InformeClinicoAceptacionTest` | `crearSolicitudInexistente` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-07 | El médico sin relación clínica no consulta un informe ajeno | `CU09InformeClinicoAceptacionTest` | `medicoSinRelacionNoConsulta` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-08 | El médico actualiza el contenido y la conclusión de un borrador | `CU09InformeClinicoAceptacionTest` | `actualizaBorrador` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-09 | Un informe firmado no se modifica | `CU09InformeClinicoAceptacionTest` | `firmadoNoSeModifica` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-10 | Actualizar con contenido en blanco | `CU09InformeClinicoAceptacionTest` | `actualizarContenidoBlanco` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-11 | Actualizar un informe inexistente | `CU09InformeClinicoAceptacionTest` | `actualizarInexistente` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-12 | Firmar un borrador y enviarlo a la HCE | `CU09InformeClinicoAceptacionTest` | `firmaEnviaHce` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-13 | Un informe no se firma dos veces | `CU09InformeClinicoAceptacionTest` | `noFirmaDosVeces` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-14 | Firmar un informe inexistente | `CU09InformeClinicoAceptacionTest` | `firmarInexistente` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-15 | El médico con relación consulta un informe | `CU09InformeClinicoAceptacionTest` | `medicoConsultaInforme` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-16 | El administrador consulta cualquier informe | `CU09InformeClinicoAceptacionTest` | `administradorConsultaInforme` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-17 | El administrativo no consulta informes | `CU09InformeClinicoAceptacionTest` | `administrativoNoConsulta` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-18 | Identificador nulo al consultar un informe | `CU09InformeClinicoAceptacionTest` | `consultaIdNulo` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-19 | El médico lista los informes del paciente | `CU09InformeClinicoAceptacionTest` | `medicoListaPorPaciente` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-20 | El administrativo no lista informes | `CU09InformeClinicoAceptacionTest` | `administrativoNoLista` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-21 | Identificador de paciente nulo en el listado | `CU09InformeClinicoAceptacionTest` | `listadoPacienteNulo` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-22 | El médico consulta las imágenes de la prueba | `CU09InformeClinicoAceptacionTest` | `consultaImagenes` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-23 | Identificador de solicitud nulo en imágenes | `CU09InformeClinicoAceptacionTest` | `imagenesIdNulo` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-24 | Solicitud inexistente al consultar imágenes | `CU09InformeClinicoAceptacionTest` | `imagenesSolicitudInexistente` |
| RF-09 | CU-09 | `servidor` | CU-09 §1 | TC-CU-09-25 | El administrativo no consulta imágenes | `CU09InformeClinicoAceptacionTest` | `administrativoNoConsultaImagenes` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-01 | Registrar la realización actualiza la cita y vincula incidencias | `CU10RegistroRealizacionAceptacionTest` | `registrarRealizacion` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-02 | Registrar sin incidencias es válido | `CU10RegistroRealizacionAceptacionTest` | `registrarSinIncidencias` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-03 | El administrativo no registra realizaciones | `CU10RegistroRealizacionAceptacionTest` | `administrativoNoRegistra` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-04 | Un usuario nulo no registra realizaciones | `CU10RegistroRealizacionAceptacionTest` | `usuarioNuloNoRegistra` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-05 | Datos de realización nulos | `CU10RegistroRealizacionAceptacionTest` | `realizacionNula` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-06 | Identificador de cita nulo | `CU10RegistroRealizacionAceptacionTest` | `citaIdNulo` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-07 | Identificador de solicitud nulo | `CU10RegistroRealizacionAceptacionTest` | `solicitudIdNulo` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-08 | Cita inexistente | `CU10RegistroRealizacionAceptacionTest` | `citaInexistente` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-09 | Solicitud inexistente | `CU10RegistroRealizacionAceptacionTest` | `solicitudInexistente` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-10 | Una cita pendiente no se registra | `CU10RegistroRealizacionAceptacionTest` | `citaPendienteNoSeRegistra` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-11 | Una cita cancelada no se registra | `CU10RegistroRealizacionAceptacionTest` | `citaCanceladaNoSeRegistra` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-12 | La solicitud debe corresponder al paciente de la cita | `CU10RegistroRealizacionAceptacionTest` | `solicitudDeOtroPaciente` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-13 | Incidencia con descripción en blanco | `CU10RegistroRealizacionAceptacionTest` | `incidenciaBlanca` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-14 | La descripción de la incidencia se normaliza | `CU10RegistroRealizacionAceptacionTest` | `incidenciaNormalizada` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-15 | Consultar el registro de una cita realizada | `CU10RegistroRealizacionAceptacionTest` | `obtenerPorCita` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-16 | Una cita no registrada devuelve vacío | `CU10RegistroRealizacionAceptacionTest` | `obtenerPorCitaSinRegistro` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-17 | Identificador de cita nulo en la consulta | `CU10RegistroRealizacionAceptacionTest` | `obtenerPorCitaIdNulo` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-18 | Listar incidencias de una solicitud | `CU10RegistroRealizacionAceptacionTest` | `listarIncidenciasPorSolicitud` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-19 | Listar incidencias de un paciente | `CU10RegistroRealizacionAceptacionTest` | `listarIncidenciasPorPaciente` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-20 | Identificador nulo al listar incidencias | `CU10RegistroRealizacionAceptacionTest` | `listarIncidenciasIdNulo` |
| RF-10 | CU-10 | `servidor` | CU-10 §1 | TC-CU-10-21 | El administrativo no consulta incidencias | `CU10RegistroRealizacionAceptacionTest` | `administrativoNoConsultaIncidencias` |
| RF-11 | CU-11 | `servidor` | CU-11 §1 | TC-CU-11-01 | El médico consulta tiempos de espera, recursos y adherencia | `CU11EstadisticaMedicoAceptacionTest` | `consultaEstadisticasCompletas` |
| RF-11 | CU-11 | `servidor` | CU-11 §1 | TC-CU-11-02 | Un periodo sin datos devuelve métricas a cero | `CU11EstadisticaMedicoAceptacionTest` | `periodoSinDatos` |
| RF-11 | CU-11 | `servidor` | CU-11 §1 | TC-CU-11-03 | Las solicitudes fuera del periodo se excluyen | `CU11EstadisticaMedicoAceptacionTest` | `solicitudesFueraDelPeriodo` |
| RF-11 | CU-11 | `servidor` | CU-11 §1 | TC-CU-11-04 | Un periodo de un solo día incluye el límite | `CU11EstadisticaMedicoAceptacionTest` | `periodoDeUnDia` |
| RF-11 | CU-11 | `servidor` | CU-11 §1 | TC-CU-11-05 | El administrativo no consulta estadísticas del médico | `CU11EstadisticaMedicoAceptacionTest` | `administrativoNoConsulta` |
| RF-11 | CU-11 | `servidor` | CU-11 §1 | TC-CU-11-06 | Un médico no identificable no consulta estadísticas | `CU11EstadisticaMedicoAceptacionTest` | `medicoNoIdentificable` |
| RF-11 | CU-11 | `servidor` | CU-11 §1 | TC-CU-11-07 | Un usuario nulo es rechazado | `CU11EstadisticaMedicoAceptacionTest` | `usuarioNulo` |
| RF-11 | CU-11 | `servidor` | CU-11 §1 | TC-CU-11-08 | Fecha desde nula | `CU11EstadisticaMedicoAceptacionTest` | `desdeNula` |
| RF-11 | CU-11 | `servidor` | CU-11 §1 | TC-CU-11-09 | Fecha hasta nula | `CU11EstadisticaMedicoAceptacionTest` | `hastaNula` |
| RF-11 | CU-11 | `servidor` | CU-11 §1 | TC-CU-11-10 | Periodo invertido | `CU11EstadisticaMedicoAceptacionTest` | `periodoInvertido` |
| RF-11 | CU-11 | `servidor` | CU-11 §1 | TC-CU-11-11 | Una solicitud sin registro no cuenta en la espera | `CU11EstadisticaMedicoAceptacionTest` | `solicitudSinRegistro` |
| RF-11 | CU-11 | `servidor` | CU-11 §1 | TC-CU-11-12 | Los seguimientos de otro médico se excluyen | `CU11EstadisticaMedicoAceptacionTest` | `seguimientosDeOtroMedico` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-01 | Alta de paciente y sincronización con admisión | `CU12GestionPacientesAceptacionTest` | `altaPaciente` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-02 | Datos de paciente nulos | `CU12GestionPacientesAceptacionTest` | `datosNulos` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-03 | Nombre en blanco | `CU12GestionPacientesAceptacionTest` | `nombreBlanco` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-04 | Apellidos nulos | `CU12GestionPacientesAceptacionTest` | `apellidosNulos` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-05 | DNI en blanco | `CU12GestionPacientesAceptacionTest` | `dniBlanco` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-06 | Fecha de nacimiento futura | `CU12GestionPacientesAceptacionTest` | `fechaNacimientoFutura` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-07 | DNI duplicado | `CU12GestionPacientesAceptacionTest` | `dniDuplicado` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-08 | Historia clínica duplicada | `CU12GestionPacientesAceptacionTest` | `historiaClinicaDuplicada` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-09 | El médico no da de alta pacientes | `CU12GestionPacientesAceptacionTest` | `medicoNoDaDeAlta` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-10 | El administrador del sistema no escribe altas | `CU12GestionPacientesAceptacionTest` | `administradorNoDaDeAlta` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-11 | Modificación correcta y sincronización | `CU12GestionPacientesAceptacionTest` | `modificacionCorrecta` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-12 | Modificar un paciente inexistente | `CU12GestionPacientesAceptacionTest` | `modificarInexistente` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-13 | No se modifica un paciente dado de baja | `CU12GestionPacientesAceptacionTest` | `modificarPacienteDeBaja` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-14 | No se puede usar el DNI de otro paciente al modificar | `CU12GestionPacientesAceptacionTest` | `modificarConDniAjeno` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-15 | Se conserva el propio DNI al modificar | `CU12GestionPacientesAceptacionTest` | `modificarConPropioDni` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-16 | Baja lógica y sincronización | `CU12GestionPacientesAceptacionTest` | `bajaLogica` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-17 | No se da de baja dos veces | `CU12GestionPacientesAceptacionTest` | `bajaDosVeces` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-18 | Baja de un paciente inexistente | `CU12GestionPacientesAceptacionTest` | `bajaInexistente` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-19 | Consulta por identificador | `CU12GestionPacientesAceptacionTest` | `consultaPorId` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-20 | Identificador nulo en la consulta | `CU12GestionPacientesAceptacionTest` | `consultaIdNulo` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-21 | El paciente no consulta datos de gestión | `CU12GestionPacientesAceptacionTest` | `pacienteNoConsulta` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-22 | Búsqueda por DNI con espacios | `CU12GestionPacientesAceptacionTest` | `busquedaPorDniConEspacios` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-23 | Búsqueda con DNI en blanco | `CU12GestionPacientesAceptacionTest` | `busquedaDniBlanco` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-24 | El listado incluye pacientes dados de baja | `CU12GestionPacientesAceptacionTest` | `listadoIncluyeBaja` |
| RF-12 | CU-12 | `servidor` | CU-12 §1 | TC-CU-12-25 | El paciente no lista pacientes | `CU12GestionPacientesAceptacionTest` | `pacienteNoLista` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-01 | Asignar cita pendiente la confirma y audita | `CU13GestionCitasAceptacionTest` | `asignaCitaPendienteYAudita` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-02 | Reprogramar cita confirmada actualiza fecha/hora y audita | `CU13GestionCitasAceptacionTest` | `reprogramaCitaConfirmadaYAudita` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-03 | Cancelar cita pendiente la marca cancelada y audita | `CU13GestionCitasAceptacionTest` | `cancelaCitaPendienteYAudita` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-04 | Cancelar cita confirmada la marca cancelada y audita | `CU13GestionCitasAceptacionTest` | `cancelaCitaConfirmadaYAudita` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-05 | Rechaza rol no administrativo al asignar | `CU13GestionCitasAceptacionTest` | `rechazaRolNoAdministrativoAlAsignar` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-06 | Rechaza usuario nulo al cancelar | `CU13GestionCitasAceptacionTest` | `rechazaUsuarioNuloAlCancelar` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-07 | Rechaza citaId nulo al asignar | `CU13GestionCitasAceptacionTest` | `rechazaCitaIdNulo` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-08 | Rechaza fecha nula al asignar | `CU13GestionCitasAceptacionTest` | `rechazaFechaNula` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-09 | Rechaza hora nula al reprogramar | `CU13GestionCitasAceptacionTest` | `rechazaHoraNulaEnReprogramacion` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-10 | Rechaza cita inexistente al cancelar | `CU13GestionCitasAceptacionTest` | `rechazaCitaInexistente` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-11 | Rechaza asignar cita no pendiente | `CU13GestionCitasAceptacionTest` | `rechazaAsignarCitaNoPendiente` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-12 | Rechaza reprogramar cita no confirmada | `CU13GestionCitasAceptacionTest` | `rechazaReprogramarCitaNoConfirmada` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-13 | Rechaza cancelar cita ya cancelada | `CU13GestionCitasAceptacionTest` | `rechazaCancelarCitaYaCancelada` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-14 | Rechaza solape con otra cita confirmada del mismo doctor | `CU13GestionCitasAceptacionTest` | `rechazaSolapeConCitaConfirmada` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-15 | Permite asignar cuando la cita del slot está cancelada | `CU13GestionCitasAceptacionTest` | `permiteAsignarCuandoSlotEstaCancelado` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-16 | Asigna cita sin doctor sin comprobar agenda | `CU13GestionCitasAceptacionTest` | `asignaCitaSinDoctorSinComprobarAgenda` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-17 | Lista citas por paciente válido | `CU13GestionCitasAceptacionTest` | `listaCitasPorPacienteValido` |
| RF-13 | CU-13 | `servidor` | CU-13 §1 | TC-CU-13-18 | Rechaza listar por paciente nulo | `CU13GestionCitasAceptacionTest` | `rechazaListarPorPacienteNulo` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-01 | Crear una agenda y auditarla | `CU14AgendaMedicaAceptacionTest` | `crearAgenda` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-02 | Una agenda inactiva puede solapar con una activa | `CU14AgendaMedicaAceptacionTest` | `agendaInactivaSolapa` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-03 | Listar las agendas de un médico | `CU14AgendaMedicaAceptacionTest` | `listarAgendasDoctor` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-04 | Listar todas las agendas | `CU14AgendaMedicaAceptacionTest` | `listarTodasLasAgendas` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-05 | Obtener una agenda existente | `CU14AgendaMedicaAceptacionTest` | `obtenerAgenda` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-06 | Actualizar una agenda | `CU14AgendaMedicaAceptacionTest` | `actualizarAgenda` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-07 | Eliminar una agenda | `CU14AgendaMedicaAceptacionTest` | `eliminarAgenda` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-08 | Bloquear una excepción y listarla | `CU14AgendaMedicaAceptacionTest` | `bloquearExcepcion` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-09 | Eliminar una excepción | `CU14AgendaMedicaAceptacionTest` | `eliminarExcepcion` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-10 | La disponibilidad descuenta las citas no canceladas | `CU14AgendaMedicaAceptacionTest` | `disponibilidadConCitas` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-11 | Un día bloqueado no tiene disponibilidad | `CU14AgendaMedicaAceptacionTest` | `diaBloqueadoSinDisponibilidad` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-12 | El médico no crea agendas | `CU14AgendaMedicaAceptacionTest` | `medicoNoCrea` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-13 | El médico no lista agendas | `CU14AgendaMedicaAceptacionTest` | `medicoNoLista` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-14 | El médico no consulta disponibilidad | `CU14AgendaMedicaAceptacionTest` | `medicoNoConsultaDisponibilidad` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-15 | Agenda nula | `CU14AgendaMedicaAceptacionTest` | `agendaNula` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-16 | Hora de inicio no anterior al fin | `CU14AgendaMedicaAceptacionTest` | `horasInvertidas` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-17 | Capacidad no positiva | `CU14AgendaMedicaAceptacionTest` | `capacidadNoPositiva` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-18 | Médico nulo en la agenda | `CU14AgendaMedicaAceptacionTest` | `medicoNuloEnAgenda` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-19 | Médico inexistente | `CU14AgendaMedicaAceptacionTest` | `medicoInexistente` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-20 | Agenda solapada rechazada | `CU14AgendaMedicaAceptacionTest` | `agendaSolapada` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-21 | Actualizar una agenda inexistente | `CU14AgendaMedicaAceptacionTest` | `actualizarInexistente` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-22 | Excepción nula | `CU14AgendaMedicaAceptacionTest` | `excepcionNula` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-23 | Motivo de excepción en blanco | `CU14AgendaMedicaAceptacionTest` | `excepcionMotivoBlanco` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-24 | Periodo de excepción invertido | `CU14AgendaMedicaAceptacionTest` | `excepcionPeriodoInvertido` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-25 | Disponibilidad sin médico | `CU14AgendaMedicaAceptacionTest` | `disponibilidadSinMedico` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-26 | Periodo de disponibilidad invertido | `CU14AgendaMedicaAceptacionTest` | `disponibilidadPeriodoInvertido` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-27 | Eliminar una agenda inexistente | `CU14AgendaMedicaAceptacionTest` | `eliminarAgendaInexistente` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-28 | Eliminar una excepción inexistente | `CU14AgendaMedicaAceptacionTest` | `eliminarExcepcionInexistente` |
| RF-14 | CU-14 | `servidor` | CU-14 §1 | TC-CU-14-29 | El administrador del sistema también configura agendas | `CU14AgendaMedicaAceptacionTest` | `administradorConfigura` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-01 | Alta en lista con prioridad urgente | `CU15ListaEsperaAceptacionTest` | `altaListaUrgente` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-02 | Prioridad nula usa la de la solicitud | `CU15ListaEsperaAceptacionTest` | `prioridadNulaUsaLaSolicitud` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-03 | Prioridad indeterminada rechazada | `CU15ListaEsperaAceptacionTest` | `prioridadIndeterminada` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-04 | El listado se ordena por prioridad clínica | `CU15ListaEsperaAceptacionTest` | `listadoOrdenadoPorPrioridad` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-05 | El listado filtra por tipo de prueba | `CU15ListaEsperaAceptacionTest` | `listadoFiltraPorTipo` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-06 | Reordenación de prioridad | `CU15ListaEsperaAceptacionTest` | `reordenarPrioridad` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-07 | Reordenar con identificador nulo | `CU15ListaEsperaAceptacionTest` | `reordenarIdNulo` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-08 | Reordenar con prioridad nula | `CU15ListaEsperaAceptacionTest` | `reordenarPrioridadNula` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-09 | Reordenar una entrada inexistente | `CU15ListaEsperaAceptacionTest` | `reordenarInexistente` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-10 | No se reordena una entrada retirada | `CU15ListaEsperaAceptacionTest` | `reordenarRetirada` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-11 | Retirar una entrada y auditarla | `CU15ListaEsperaAceptacionTest` | `retirarEntrada` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-12 | Retirar con identificador nulo | `CU15ListaEsperaAceptacionTest` | `retirarIdNulo` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-13 | No se retira dos veces la misma entrada | `CU15ListaEsperaAceptacionTest` | `retirarDosVeces` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-14 | Retirar una entrada inexistente | `CU15ListaEsperaAceptacionTest` | `retirarInexistente` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-15 | El primer hueco libre de la agenda | `CU15ListaEsperaAceptacionTest` | `primerHuecoLibre` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-16 | Una cita no cancelada ocupa el hueco | `CU15ListaEsperaAceptacionTest` | `citaNoCanceladaOcupa` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-17 | Una cita cancelada no ocupa el hueco | `CU15ListaEsperaAceptacionTest` | `citaCanceladaNoOcupa` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-18 | Un día sin horario no tiene huecos | `CU15ListaEsperaAceptacionTest` | `diaSinHorario` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-19 | Buscar hueco sin doctor | `CU15ListaEsperaAceptacionTest` | `huecoSinDoctor` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-20 | Buscar hueco sin fecha | `CU15ListaEsperaAceptacionTest` | `huecoSinFecha` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-21 | Asignar la siguiente entrada a un hueco | `CU15ListaEsperaAceptacionTest` | `asignarSiguiente` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-22 | Asignar sin tipo de prueba | `CU15ListaEsperaAceptacionTest` | `asignarSinTipo` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-23 | Asignar sin entradas en espera | `CU15ListaEsperaAceptacionTest` | `asignarSinEntradas` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-24 | Asignar sin hueco disponible | `CU15ListaEsperaAceptacionTest` | `asignarSinHueco` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-25 | Alta con solicitud inexistente | `CU15ListaEsperaAceptacionTest` | `altaSolicitudInexistente` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-26 | Alta con cita inexistente | `CU15ListaEsperaAceptacionTest` | `altaCitaInexistente` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-27 | Alta con cita no pendiente | `CU15ListaEsperaAceptacionTest` | `altaCitaNoPendiente` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-28 | Alta con cita de otro paciente | `CU15ListaEsperaAceptacionTest` | `altaCitaOtroPaciente` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-29 | No se admite un duplicado activo | `CU15ListaEsperaAceptacionTest` | `altaDuplicada` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-30 | Una entrada sin cita no se asigna | `CU15ListaEsperaAceptacionTest` | `asignarEntradaSinCita` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-31 | El médico no añade entradas a la lista | `CU15ListaEsperaAceptacionTest` | `medicoNoAgrega` |
| RF-15 | CU-15 | `servidor` | CU-15 §1 | TC-CU-15-32 | El médico no consulta huecos de agenda | `CU15ListaEsperaAceptacionTest` | `medicoNoConsultaHuecos` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-01 | Ocupación de un día con una cita confirmada | `CU16InformeOperativoAceptacionTest` | `ocupacionDeUnDia` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-02 | Un día con horario y sin citas | `CU16InformeOperativoAceptacionTest` | `diaSinCitas` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-03 | Un día sin horario no genera fila | `CU16InformeOperativoAceptacionTest` | `diaSinHorario` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-04 | Tiempos de espera por prueba y prioridad | `CU16InformeOperativoAceptacionTest` | `tiemposDeEspera` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-05 | Una asignación fuera del periodo se excluye | `CU16InformeOperativoAceptacionTest` | `asignacionFueraDelPeriodo` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-06 | Una entrada no asignada se excluye | `CU16InformeOperativoAceptacionTest` | `entradaNoAsignada` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-07 | Cancelaciones del periodo | `CU16InformeOperativoAceptacionTest` | `cancelacionesDelPeriodo` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-08 | Una cita confirmada no es una cancelación | `CU16InformeOperativoAceptacionTest` | `confirmadaNoEsCancelacion` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-09 | Una cancelación fuera del periodo se excluye | `CU16InformeOperativoAceptacionTest` | `cancelacionFueraDelPeriodo` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-10 | Exportar un informe a CSV | `CU16InformeOperativoAceptacionTest` | `exportarCsv` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-11 | Exportar un informe vacío | `CU16InformeOperativoAceptacionTest` | `exportarInformeVacio` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-12 | Exportar un informe nulo | `CU16InformeOperativoAceptacionTest` | `exportarInformeNulo` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-13 | El administrador del sistema genera informes | `CU16InformeOperativoAceptacionTest` | `administradorGenera` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-14 | El médico no genera ocupación | `CU16InformeOperativoAceptacionTest` | `medicoNoGenera` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-15 | El médico no exporta informes | `CU16InformeOperativoAceptacionTest` | `medicoNoExporta` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-16 | Periodo invertido en ocupación | `CU16InformeOperativoAceptacionTest` | `periodoInvertido` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-17 | Fecha desde nula en tiempos de espera | `CU16InformeOperativoAceptacionTest` | `desdeNula` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-18 | Fecha hasta nula en cancelaciones | `CU16InformeOperativoAceptacionTest` | `hastaNula` |
| RF-16 | CU-16 | `servidor` | CU-16 §1 | TC-CU-16-19 | Un usuario nulo es rechazado | `CU16InformeOperativoAceptacionTest` | `usuarioNulo` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-01 | Crear un tipo de prueba y auditar | `CU17ParametrosMaestrosAceptacionTest` | `crearTipoPrueba` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-02 | Listar tipos de prueba | `CU17ParametrosMaestrosAceptacionTest` | `listarTiposPrueba` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-03 | Obtener un tipo existente | `CU17ParametrosMaestrosAceptacionTest` | `obtenerTipoPrueba` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-04 | Actualizar un tipo de prueba | `CU17ParametrosMaestrosAceptacionTest` | `actualizarTipoPrueba` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-05 | Tipo de prueba nulo | `CU17ParametrosMaestrosAceptacionTest` | `tipoPruebaNulo` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-06 | Nombre de tipo en blanco | `CU17ParametrosMaestrosAceptacionTest` | `nombreTipoBlanco` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-07 | Modalidad nula | `CU17ParametrosMaestrosAceptacionTest` | `modalidadNula` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-08 | Duración no positiva | `CU17ParametrosMaestrosAceptacionTest` | `duracionNoPositiva` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-09 | Contraste sin requisitos de seguridad | `CU17ParametrosMaestrosAceptacionTest` | `contrasteSinRequisitos` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-10 | Consentimiento sin preparación previa | `CU17ParametrosMaestrosAceptacionTest` | `consentimientoSinPreparacion` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-11 | Actualizar un tipo inexistente | `CU17ParametrosMaestrosAceptacionTest` | `actualizarTipoInexistente` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-12 | Crear un protocolo y listarlo | `CU17ParametrosMaestrosAceptacionTest` | `crearProtocolo` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-13 | Protocolo con tipo inexistente | `CU17ParametrosMaestrosAceptacionTest` | `protocoloTipoInexistente` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-14 | Protocolo sin nombre | `CU17ParametrosMaestrosAceptacionTest` | `protocoloSinNombre` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-15 | Protocolo sin estado | `CU17ParametrosMaestrosAceptacionTest` | `protocoloSinEstado` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-16 | Crear un horario y listarlo | `CU17ParametrosMaestrosAceptacionTest` | `crearHorario` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-17 | Horario con horas invertidas | `CU17ParametrosMaestrosAceptacionTest` | `horarioInvertido` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-18 | Horario solapado | `CU17ParametrosMaestrosAceptacionTest` | `horarioSolapado` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-19 | Actualizar un horario conservando su identificador | `CU17ParametrosMaestrosAceptacionTest` | `actualizarHorarioMismoId` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-20 | Crear una política de citación y listarla | `CU17ParametrosMaestrosAceptacionTest` | `crearPolitica` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-21 | Antelación máxima menor que la mínima | `CU17ParametrosMaestrosAceptacionTest` | `antelacionMaximaMenor` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-22 | Máximo de citas por franja no positivo | `CU17ParametrosMaestrosAceptacionTest` | `maximoCitasNoPositivo` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-23 | Configurar prioridad sin id reutiliza el existente | `CU17ParametrosMaestrosAceptacionTest` | `configurarPrioridadReutiliza` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-24 | Parámetro de prioridad con días negativos | `CU17ParametrosMaestrosAceptacionTest` | `parametroDiasNegativos` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-25 | Actualizar un parámetro de prioridad inexistente | `CU17ParametrosMaestrosAceptacionTest` | `parametroInexistente` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-26 | Listar los niveles de prioridad | `CU17ParametrosMaestrosAceptacionTest` | `listarNivelesPrioridad` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-27 | El médico no configura parámetros | `CU17ParametrosMaestrosAceptacionTest` | `medicoNoConfigura` |
| RF-17 | CU-17 | `servidor` | CU-17 §1 | TC-CU-17-28 | Un usuario nulo es rechazado | `CU17ParametrosMaestrosAceptacionTest` | `usuarioNulo` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-01 | Crear un usuario con un rol | `CU18GestionUsuariosAceptacionTest` | `crearUsuario` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-02 | Crear un usuario con varios roles | `CU18GestionUsuariosAceptacionTest` | `crearUsuarioVariosRoles` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-03 | Crear con id nulo | `CU18GestionUsuariosAceptacionTest` | `crearIdNulo` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-04 | Crear con id en blanco | `CU18GestionUsuariosAceptacionTest` | `crearIdBlanco` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-05 | Crear con nombre de usuario nulo | `CU18GestionUsuariosAceptacionTest` | `crearLoginNulo` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-06 | Crear con nombre de usuario en blanco | `CU18GestionUsuariosAceptacionTest` | `crearLoginBlanco` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-07 | Crear con id duplicado | `CU18GestionUsuariosAceptacionTest` | `crearIdDuplicado` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-08 | Crear con nombre de usuario duplicado | `CU18GestionUsuariosAceptacionTest` | `crearLoginDuplicado` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-09 | Crear con roles vacíos | `CU18GestionUsuariosAceptacionTest` | `crearRolesVacios` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-10 | Crear con roles nulos | `CU18GestionUsuariosAceptacionTest` | `crearRolesNulos` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-11 | Crear con un rol nulo | `CU18GestionUsuariosAceptacionTest` | `crearRolNulo` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-12 | Asignar varios roles a un usuario | `CU18GestionUsuariosAceptacionTest` | `asignarRoles` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-13 | Asignar roles a un usuario inexistente | `CU18GestionUsuariosAceptacionTest` | `asignarRolesInexistente` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-14 | Asignar roles vacíos | `CU18GestionUsuariosAceptacionTest` | `asignarRolesVacios` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-15 | Asignar roles con id nulo | `CU18GestionUsuariosAceptacionTest` | `asignarRolesIdNulo` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-16 | Desactivar un usuario | `CU18GestionUsuariosAceptacionTest` | `desactivarUsuario` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-17 | Desactivar dos veces no duplica eventos | `CU18GestionUsuariosAceptacionTest` | `desactivarDosVeces` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-18 | Desactivar un usuario inexistente | `CU18GestionUsuariosAceptacionTest` | `desactivarInexistente` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-19 | Obtener un usuario existente | `CU18GestionUsuariosAceptacionTest` | `obtenerUsuario` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-20 | Obtener un usuario inexistente | `CU18GestionUsuariosAceptacionTest` | `obtenerInexistente` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-21 | Listar usuarios | `CU18GestionUsuariosAceptacionTest` | `listarUsuarios` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-22 | El médico no crea usuarios | `CU18GestionUsuariosAceptacionTest` | `medicoNoCrea` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-23 | El médico no asigna roles | `CU18GestionUsuariosAceptacionTest` | `medicoNoAsignaRoles` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-24 | El médico no desactiva usuarios | `CU18GestionUsuariosAceptacionTest` | `medicoNoDesactiva` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-25 | El médico no lista usuarios | `CU18GestionUsuariosAceptacionTest` | `medicoNoLista` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-26 | El administrativo no gestiona usuarios | `CU18GestionUsuariosAceptacionTest` | `administrativoNoLista` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-27 | Un administrador inactivo no gestiona | `CU18GestionUsuariosAceptacionTest` | `administradorInactivo` |
| RF-18 | CU-18 | `servidor` | CU-18 §1 | TC-CU-18-28 | Una sesión nula es rechazada | `CU18GestionUsuariosAceptacionTest` | `sesionNula` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-01 | Registrar un acceso con todos los datos | `CU19AuditoriaAceptacionTest` | `registrarAcceso` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-02 | Un acceso sin usuario usa anonimo | `CU19AuditoriaAceptacionTest` | `accesoUsuarioAnonimo` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-03 | Un acceso sin recurso usa desconocido | `CU19AuditoriaAceptacionTest` | `accesoRecursoDesconocido` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-04 | Un acceso sin acción usa DESCONOCIDA | `CU19AuditoriaAceptacionTest` | `accesoAccionDesconocida` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-05 | Un acceso sin fecha usa el reloj | `CU19AuditoriaAceptacionTest` | `accesoSinFecha` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-06 | Registrar un evento con descripción | `CU19AuditoriaAceptacionTest` | `registrarEvento` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-07 | Un evento sin tipo usa DESCONOCIDO | `CU19AuditoriaAceptacionTest` | `eventoSinTipo` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-08 | Un evento sin descripción queda vacío | `CU19AuditoriaAceptacionTest` | `eventoSinDescripcion` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-09 | Un evento sin fecha usa el reloj | `CU19AuditoriaAceptacionTest` | `eventoSinFecha` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-10 | Consultar todas las pistas | `CU19AuditoriaAceptacionTest` | `consultarListadoCompleto` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-11 | Un filtro nulo equivale a todo | `CU19AuditoriaAceptacionTest` | `filtroNulo` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-12 | Filtrar por usuario | `CU19AuditoriaAceptacionTest` | `filtrarPorUsuario` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-13 | Filtrar por recurso sin distinguir mayúsculas | `CU19AuditoriaAceptacionTest` | `filtrarPorRecurso` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-14 | Filtrar por acción | `CU19AuditoriaAceptacionTest` | `filtrarPorAccion` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-15 | Filtrar por rango inclusivo | `CU19AuditoriaAceptacionTest` | `filtrarPorRango` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-16 | Un rango invertido es rechazado | `CU19AuditoriaAceptacionTest` | `rangoInvertido` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-17 | La consulta registra su propio acceso | `CU19AuditoriaAceptacionTest` | `consultaAuditaSuAcceso` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-18 | Un filtro en blanco no filtra | `CU19AuditoriaAceptacionTest` | `filtroEnBlanco` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-19 | El médico no consulta la auditoría | `CU19AuditoriaAceptacionTest` | `medicoNoConsulta` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-20 | El administrativo no consulta la auditoría | `CU19AuditoriaAceptacionTest` | `administrativoNoConsulta` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-21 | Un administrador inactivo no consulta | `CU19AuditoriaAceptacionTest` | `administradorInactivo` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-22 | Una sesión nula es rechazada | `CU19AuditoriaAceptacionTest` | `sesionNula` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-23 | La retención descarta pistas antiguas | `CU19AuditoriaAceptacionTest` | `retencionDescarta` |
| RF-19 | CU-19 | `servidor` | CU-19 §1 | TC-CU-19-24 | La retención conserva pistas recientes | `CU19AuditoriaAceptacionTest` | `retencionConserva` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-01 | Un contexto nulo es rechazado | `CU20IntegracionHospitalariaAceptacionTest` | `contextoNulo` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-02 | Un token en blanco es rechazado | `CU20IntegracionHospitalariaAceptacionTest` | `tokenEnBlanco` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-03 | Un token desconocido es rechazado | `CU20IntegracionHospitalariaAceptacionTest` | `tokenDesconocido` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-04 | Un token caducado es rechazado | `CU20IntegracionHospitalariaAceptacionTest` | `tokenCaducado` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-05 | Un token revocado es rechazado | `CU20IntegracionHospitalariaAceptacionTest` | `tokenRevocado` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-06 | Un usuario inactivo es rechazado | `CU20IntegracionHospitalariaAceptacionTest` | `usuarioInactivo` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-07 | Un rol insuficiente es rechazado | `CU20IntegracionHospitalariaAceptacionTest` | `rolInsuficiente` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-08 | El médico obtiene antecedentes | `CU20IntegracionHospitalariaAceptacionTest` | `obtenerAntecedentes` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-09 | Identificador de paciente nulo | `CU20IntegracionHospitalariaAceptacionTest` | `pacienteIdNulo` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-10 | Enviar una solicitud válida | `CU20IntegracionHospitalariaAceptacionTest` | `enviarSolicitudValida` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-11 | Enviar una solicitud nula | `CU20IntegracionHospitalariaAceptacionTest` | `enviarSolicitudNula` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-12 | Solicitud con esquema inválido | `CU20IntegracionHospitalariaAceptacionTest` | `solicitudEsquemaInvalido` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-13 | Enviar un informe válido | `CU20IntegracionHospitalariaAceptacionTest` | `enviarInformeValido` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-14 | Enviar un informe nulo | `CU20IntegracionHospitalariaAceptacionTest` | `enviarInformeNulo` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-15 | Informe con esquema inválido | `CU20IntegracionHospitalariaAceptacionTest` | `informeEsquemaInvalido` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-16 | Fallo de la HCE tras agotar reintentos | `CU20IntegracionHospitalariaAceptacionTest` | `falloHceTrasReintentos` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-17 | Recuperación tras fallos transitorios | `CU20IntegracionHospitalariaAceptacionTest` | `recuperacionTrasFallos` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-18 | Sincronizar el alta de un paciente | `CU20IntegracionHospitalariaAceptacionTest` | `sincronizarAlta` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-19 | Sincronizar modificación y baja | `CU20IntegracionHospitalariaAceptacionTest` | `sincronizarModificacionYBaja` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-20 | Sincronizar un paciente nulo | `CU20IntegracionHospitalariaAceptacionTest` | `sincronizarPacienteNulo` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-21 | Sincronizar sin operación | `CU20IntegracionHospitalariaAceptacionTest` | `sincronizarSinOperacion` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-22 | Listar imágenes de un estudio | `CU20IntegracionHospitalariaAceptacionTest` | `listarImagenes` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-23 | Listar imágenes sin mensaje | `CU20IntegracionHospitalariaAceptacionTest` | `listarImagenesSinMensaje` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-24 | Mensaje DICOM incompleto | `CU20IntegracionHospitalariaAceptacionTest` | `mensajeDicomIncompleto` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-25 | El administrador consulta los fallos | `CU20IntegracionHospitalariaAceptacionTest` | `consultarFallos` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-26 | El médico no consulta los fallos | `CU20IntegracionHospitalariaAceptacionTest` | `medicoNoConsultaFallos` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-27 | Reintentar con identificador nulo | `CU20IntegracionHospitalariaAceptacionTest` | `reintentarIdNulo` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-28 | Reintentar un fallo inexistente | `CU20IntegracionHospitalariaAceptacionTest` | `reintentarInexistente` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-29 | Reintentar un fallo sin operación | `CU20IntegracionHospitalariaAceptacionTest` | `reintentarFalloNoReintentable` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-30 | Reintentar un fallo de la HCE | `CU20IntegracionHospitalariaAceptacionTest` | `reintentarFalloHce` |
| RF-20 | CU-20 | `servidor` | CU-20 §1 | TC-CU-20-31 | Reintentar todos los pendientes | `CU20IntegracionHospitalariaAceptacionTest` | `reintentarPendientes` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-01 | Agregar pacientes y médicos | `CU21EstadisticaGlobalAceptacionTest` | `agregarPacientesYMedicos` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-02 | Agregar usuarios por rol | `CU21EstadisticaGlobalAceptacionTest` | `agregarUsuariosPorRol` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-03 | Agregar solicitudes del periodo | `CU21EstadisticaGlobalAceptacionTest` | `agregarSolicitudesPeriodo` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-04 | Excluir solicitudes fuera del periodo | `CU21EstadisticaGlobalAceptacionTest` | `excluirSolicitudesFuera` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-05 | Agregar citas del periodo | `CU21EstadisticaGlobalAceptacionTest` | `agregarCitasPeriodo` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-06 | Agregar informes del periodo por estado | `CU21EstadisticaGlobalAceptacionTest` | `agregarInformesPeriodo` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-07 | Agregar notificaciones del periodo | `CU21EstadisticaGlobalAceptacionTest` | `agregarNotificacionesPeriodo` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-08 | Agregar listas de espera del periodo | `CU21EstadisticaGlobalAceptacionTest` | `agregarListasEsperaPeriodo` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-09 | Agregar seguimientos del periodo | `CU21EstadisticaGlobalAceptacionTest` | `agregarSeguimientosPeriodo` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-10 | Filtrar por módulo exacto | `CU21EstadisticaGlobalAceptacionTest` | `filtrarPorModuloExacto` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-11 | Filtrar por módulo sin distinguir mayúsculas | `CU21EstadisticaGlobalAceptacionTest` | `filtrarPorModuloOtraCaja` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-12 | Un módulo en blanco no filtra | `CU21EstadisticaGlobalAceptacionTest` | `moduloEnBlanco` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-13 | Filtrar por rol | `CU21EstadisticaGlobalAceptacionTest` | `filtrarPorRol` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-14 | Filtrar por tipo de prueba existente | `CU21EstadisticaGlobalAceptacionTest` | `filtrarPorTipoExistente` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-15 | Filtrar por tipo inexistente | `CU21EstadisticaGlobalAceptacionTest` | `filtrarPorTipoInexistente` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-16 | Periodo invertido | `CU21EstadisticaGlobalAceptacionTest` | `periodoInvertido` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-17 | Fecha desde nula | `CU21EstadisticaGlobalAceptacionTest` | `desdeNula` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-18 | Fecha hasta nula | `CU21EstadisticaGlobalAceptacionTest` | `hastaNula` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-19 | El médico no consulta estadísticas | `CU21EstadisticaGlobalAceptacionTest` | `medicoNoConsulta` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-20 | El administrativo no consulta estadísticas | `CU21EstadisticaGlobalAceptacionTest` | `administrativoNoConsulta` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-21 | Una sesión nula es rechazada | `CU21EstadisticaGlobalAceptacionTest` | `sesionNula` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-22 | Las filas se ordenan por módulo, rol, tipo y estado | `CU21EstadisticaGlobalAceptacionTest` | `filasOrdenadas` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-23 | Agregar varias filas del mismo módulo | `CU21EstadisticaGlobalAceptacionTest` | `agregarVariosPacientes` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-24 | Los datos sin tipo o estado usan marcadores | `CU21EstadisticaGlobalAceptacionTest` | `datosSinTipoNiEstado` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-25 | Exportar el reporte a CSV | `CU21EstadisticaGlobalAceptacionTest` | `exportarCsv` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-26 | Exportar un reporte vacío | `CU21EstadisticaGlobalAceptacionTest` | `exportarVacio` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-27 | Exportar estadísticas nulas | `CU21EstadisticaGlobalAceptacionTest` | `exportarNulo` |
| RF-21 | CU-21 | `servidor` | CU-21 §1 | TC-CU-21-28 | El médico no exporta estadísticas | `CU21EstadisticaGlobalAceptacionTest` | `medicoNoExporta` |
