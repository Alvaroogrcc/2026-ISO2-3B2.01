package es.sescam.servidor.http.router;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;

import es.sescam.servidor.http.Json;
import es.sescam.servidor.config.ConfiguracionServidor;
import es.sescam.servidor.integracion.AntecedenteClinico;
import es.sescam.servidor.integracion.FalloIntegracion;
import es.sescam.servidor.model.AgendaMedica;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EncuestaSatisfaccion;
import es.sescam.servidor.model.EntradaHistorialPrueba;
import es.sescam.servidor.model.EstadisticasGlobales;
import es.sescam.servidor.model.EstadisticasMedico;
import es.sescam.servidor.model.ExcepcionAgenda;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.HuecoAgenda;
import es.sescam.servidor.model.ImagenMedica;
import es.sescam.servidor.model.Incidencia;
import es.sescam.servidor.model.IncidenciaPaciente;
import es.sescam.servidor.model.InformacionSeguimiento;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.InformeOperativo;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.ParametroPrioridad;
import es.sescam.servidor.model.PoliticaCitacion;
import es.sescam.servidor.model.Protocolo;
import es.sescam.servidor.model.RegistroAuditoria;
import es.sescam.servidor.model.RegistroRealizacion;
import es.sescam.servidor.model.ReglaSeguimiento;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.model.SolicitudEstado;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Traduce entre el modelo de dominio y el JSON que consume el cliente.
 * <p>
 * El servidor no comparte clases con el cliente: construye mapas con los
 * nombres de campo del contrato y lee las peticiones con {@link JsonNode}.
 * </p>
 */
public final class Mapeador {

    private final ConfiguracionServidor configuracion;

    /**
     * Crea el mapeador sobre la configuración del servidor.
     *
     * @param configuracion grafo de dependencias y repositorios
     */
    public Mapeador(ConfiguracionServidor configuracion) {
        this.configuracion = configuracion;
    }

    /**
     * Convierte un resultado de dominio en JSON.
     *
     * @param valor resultado devuelto por un controlador
     * @return valor serializable por la API
     */
    public Object aDto(Object valor) {
        if (valor == null) {
            return null;
        }
        if (valor instanceof Optional<?> optional) {
            return optional.map(this::aDto).orElse(null);
        }
        if (valor instanceof List<?> lista) {
            return lista.stream().map(this::aDto).toList();
        }
        if (valor instanceof Set<?> conjunto) {
            return conjunto.stream().map(this::aDto).toList();
        }
        if (valor instanceof Paciente paciente) {
            return paciente(paciente);
        }
        if (valor instanceof Doctor doctor) {
            return doctor(doctor);
        }
        if (valor instanceof Cita cita) {
            return cita(cita);
        }
        if (valor instanceof TipoPrueba tipo) {
            return tipoPrueba(tipo);
        }
        if (valor instanceof SolicitudPrueba solicitud) {
            return solicitud(solicitud);
        }
        if (valor instanceof AgendaMedica agenda) {
            return mapa("id", agenda.getId(), "doctorId", agenda.getDoctorId(),
                    "fecha", agenda.getFecha(), "horaInicio", agenda.getHoraInicio(),
                    "horaFin", agenda.getHoraFin(), "capacidad", agenda.getCapacidad(),
                    "activa", agenda.getActiva());
        }
        if (valor instanceof ExcepcionAgenda excepcion) {
            return mapa("id", excepcion.getId(), "doctorId", excepcion.getDoctorId(),
                    "fechaInicio", excepcion.getFechaInicio(),
                    "fechaFin", excepcion.getFechaFin(), "motivo", excepcion.getMotivo());
        }
        if (valor instanceof HuecoAgenda hueco) {
            return mapa("fecha", hueco.getFecha(), "horaInicio", hueco.getHoraInicio(),
                    "horaFin", hueco.getHoraFin(), "slotsTotales", hueco.getSlotsTotales(),
                    "slotsOcupados", hueco.getSlotsOcupados(),
                    "slotsLibres", hueco.getSlotsLibres(),
                    "horasLibres", hueco.getHorasLibres());
        }
        if (valor instanceof Protocolo protocolo) {
            return mapa("id", protocolo.getId(), "tipoPruebaId", protocolo.getTipoPruebaId(),
                    "nombre", protocolo.getNombre(), "descripcion", protocolo.getDescripcion(),
                    "pasos", protocolo.getPasos(), "activo", protocolo.getActivo());
        }
        if (valor instanceof HorarioAtencion horario) {
            return mapa("id", horario.getId(), "diaSemana", nombre(horario.getDiaSemana()),
                    "horaInicio", horario.getHoraInicio(), "horaFin", horario.getHoraFin(),
                    "duracionSlotMinutos", horario.getDuracionSlotMinutos(),
                    "activo", horario.getActivo());
        }
        if (valor instanceof PoliticaCitacion politica) {
            return mapa("id", politica.getId(), "nombre", politica.getNombre(),
                    "descripcion", politica.getDescripcion(),
                    "diasAntelacionMinima", politica.getDiasAntelacionMinima(),
                    "diasAntelacionMaxima", politica.getDiasAntelacionMaxima(),
                    "maximoCitasPorFranja", politica.getMaximoCitasPorFranja(),
                    "activa", politica.getActiva());
        }
        if (valor instanceof ParametroPrioridad parametro) {
            return mapa("id", parametro.getId(), "prioridad", nombre(parametro.getPrioridad()),
                    "descripcion", parametro.getDescripcion(),
                    "diasMaximosEspera", parametro.getDiasMaximosEspera(),
                    "activo", parametro.getActivo());
        }
        if (valor instanceof InformeClinico informe) {
            return informeClinico(informe);
        }
        if (valor instanceof ImagenMedica imagen) {
            return mapa("id", imagen.getId(), "estudioId", imagen.getEstudioId(),
                    "serie", imagen.getSerie(), "formato", imagen.getFormato(),
                    "url", imagen.getUrl(), "descripcion", imagen.getDescripcion(),
                    "fechaAdquisicion", imagen.getFechaAdquisicion());
        }
        if (valor instanceof InformeOperativo informe) {
            return mapa("tipo", nombre(informe.getTipo()), "desde", informe.getDesde(),
                    "hasta", informe.getHasta(), "columnas", informe.getColumnas(),
                    "filas", informe.getFilas(), "csv", null);
        }
        if (valor instanceof EstadisticasGlobales estadisticas) {
            return mapa("desde", estadisticas.getDesde(), "hasta", estadisticas.getHasta(),
                    "filas", aDto(estadisticas.getFilas()), "csv", null);
        }
        if (valor instanceof EstadisticasMedico estadisticas) {
            return mapa("doctorId", estadisticas.getDoctorId(),
                    "doctorNombre", estadisticas.getDoctorNombre(),
                    "desde", estadisticas.getDesde(), "hasta", estadisticas.getHasta(),
                    "totalSolicitudes", estadisticas.getTotalSolicitudes(),
                    "solicitudesConEspera", estadisticas.getSolicitudesConEspera(),
                    "tiempoEsperaMedioDias", estadisticas.getTiempoEsperaMedioDias(),
                    "usoRecursos", aDto(estadisticas.getUsoRecursos()),
                    "totalSeguimientos", estadisticas.getTotalSeguimientos(),
                    "seguimientosAdheridos", estadisticas.getSeguimientosAdheridos(),
                    "porcentajeAdherencia", estadisticas.getPorcentajeAdherencia(),
                    "adherenciaPorEstado", aDto(estadisticas.getAdherenciaPorEstado()));
        }
        if (valor instanceof EntradaHistorialPrueba entrada) {
            return mapa("solicitudId", entrada.getSolicitudId(), "citaId", entrada.getCitaId(),
                    "tipoPruebaId", entrada.getTipoPruebaId(),
                    "tipoPruebaNombre", entrada.getTipoPruebaNombre(),
                    "modalidad", entrada.getModalidad(), "fechaSolicitud", entrada.getFechaSolicitud(),
                    "fechaRealizacion", entrada.getFechaRealizacion(),
                    "estado", nombre(entrada.getEstado()), "informeId", entrada.getInformeId(),
                    "informeResumen", entrada.getInformeResumen(),
                    "informeContenido", entrada.getInformeContenido());
        }
        if (valor instanceof SolicitudEstado estado) {
            return mapa("solicitudId", estado.getSolicitudId(), "pacienteId", estado.getPacienteId(),
                    "pacienteNombre", estado.getPacienteNombre(),
                    "tipoPruebaId", estado.getTipoPruebaId(),
                    "tipoPruebaNombre", estado.getTipoPruebaNombre(),
                    "prioridad", nombre(estado.getPrioridad()), "estado", nombre(estado.getEstado()),
                    "fechaSolicitud", estado.getFechaSolicitud(), "citaId", estado.getCitaId(),
                    "fechaCita", estado.getFechaCita(), "horaCita", estado.getHoraCita(),
                    "estadoCita", estado.getEstadoCita());
        }
        if (valor instanceof ListaEspera lista) {
            return mapa("id", lista.getId(), "pacienteId", lista.getPaciente() == null ? null
                            : lista.getPaciente().getId(),
                    "solicitudId", lista.getSolicitud() == null ? null
                            : lista.getSolicitud().getId(),
                    "citaId", lista.getCitaId(),
                    "tipoPruebaId", lista.getTipoPrueba() == null ? null
                            : lista.getTipoPrueba().getId(),
                    "tipoPruebaNombre", lista.getTipoPrueba() == null ? null
                            : lista.getTipoPrueba().getNombre(),
                    "prioridad", nombre(lista.getPrioridad()),
                    "fechaEntrada", lista.getFechaEntrada(), "estado", nombre(lista.getEstado()),
                    "fechaAsignacion", lista.getFechaAsignacion());
        }
        if (valor instanceof Notificacion notificacion) {
            return mapa("id", notificacion.getId(),
                    "pacienteId", notificacion.getPaciente() == null ? null
                            : notificacion.getPaciente().getId(),
                    "tipo", nombre(notificacion.getTipo()), "canal", nombre(notificacion.getCanal()),
                    "destinatario", notificacion.getDestinatario(),
                    "asunto", notificacion.getAsunto(), "mensaje", notificacion.getMensaje(),
                    "fechaCreacion", notificacion.getFechaCreacion(),
                    "fechaEnvio", notificacion.getFechaEnvio(),
                    "estado", nombre(notificacion.getEstado()),
                    "intentos", notificacion.getIntentos(),
                    "referenciaId", notificacion.getReferenciaId(),
                    "error", notificacion.getError());
        }
        if (valor instanceof Seguimiento seguimiento) {
            return mapa("id", seguimiento.getId(), "reglaId", seguimiento.getReglaId(),
                    "citaId", seguimiento.getCitaId(), "pacienteId", seguimiento.getPacienteId(),
                    "numeroOrden", seguimiento.getNumeroOrden(),
                    "fechaPrevista", seguimiento.getFechaPrevista(),
                    "estado", nombre(seguimiento.getEstado()));
        }
        if (valor instanceof ReglaSeguimiento regla) {
            return mapa("id", regla.getId(), "solicitudId", regla.getSolicitudId(),
                    "pacienteId", regla.getPacienteId(), "doctorId", regla.getDoctorId(),
                    "tipoPruebaId", regla.getTipoPruebaId(),
                    "periodicidad", nombre(regla.getPeriodicidad()),
                    "numeroSeguimientos", regla.getNumeroSeguimientos(),
                    "fechaInicio", regla.getFechaInicio(), "estado", nombre(regla.getEstado()),
                    "usuarioCreador", regla.getUsuarioCreador(),
                    "fechaCreacion", regla.getFechaCreacion());
        }
        if (valor instanceof InformacionSeguimiento informacion) {
            return mapa("seguimientoId", informacion.getSeguimientoId(),
                    "reglaId", informacion.getReglaId(), "citaId", informacion.getCitaId(),
                    "pacienteId", informacion.getPacienteId(),
                    "tipoPruebaId", informacion.getTipoPruebaId(),
                    "tipoPruebaNombre", informacion.getTipoPruebaNombre(),
                    "numeroOrden", informacion.getNumeroOrden(),
                    "fechaPrevista", informacion.getFechaPrevista(),
                    "estado", nombre(informacion.getEstado()),
                    "recomendaciones", informacion.getRecomendaciones(),
                    "preparacionPrevia", informacion.getPreparacionPrevia(),
                    "requisitosSeguridad", informacion.getRequisitosSeguridad());
        }
        if (valor instanceof IncidenciaPaciente incidencia) {
            return mapa("id", incidencia.getId(), "pacienteId", incidencia.getPacienteId(),
                    "solicitudId", incidencia.getSolicitudId(),
                    "categoria", incidencia.getCategoria(),
                    "descripcion", incidencia.getDescripcion(),
                    "estado", nombre(incidencia.getEstado()),
                    "fechaRegistro", incidencia.getFechaRegistro());
        }
        if (valor instanceof EncuestaSatisfaccion encuesta) {
            return mapa("id", encuesta.getId(), "pacienteId", encuesta.getPacienteId(),
                    "solicitudId", encuesta.getSolicitudId(),
                    "puntuacion", encuesta.getPuntuacion(),
                    "comentario", encuesta.getComentario(),
                    "fechaRespuesta", encuesta.getFechaRespuesta());
        }
        if (valor instanceof RegistroRealizacion registro) {
            return mapa("id", registro.getId(), "citaId", registro.getCitaId(),
                    "solicitudId", registro.getSolicitudId(),
                    "pacienteId", registro.getPacienteId(),
                    "estadoCita", registro.getEstadoCita(),
                    "fechaHoraRealizacion", registro.getFechaHoraRealizacion(),
                    "incidencias", aDto(registro.getIncidencias()));
        }
        if (valor instanceof Incidencia incidencia) {
            return mapa("id", incidencia.getId(), "citaId", incidencia.getCitaId(),
                    "solicitudId", incidencia.getSolicitudId(),
                    "pacienteId", incidencia.getPacienteId(),
                    "descripcion", incidencia.getDescripcion(),
                    "fechaHora", incidencia.getFechaHora());
        }
        if (valor instanceof RegistroAuditoria registro) {
            return mapa("id", registro.id(), "tipo", registro.tipo(),
                    "usuarioId", registro.usuarioId(), "fechaHora", registro.fechaHora(),
                    "recurso", registro.recurso(), "accion", registro.accion(),
                    "descripcion", registro.descripcion());
        }
        if (valor instanceof FalloIntegracion fallo) {
            return mapa("id", fallo.getId(), "sistema", nombre(fallo.getSistema()),
                    "operacion", fallo.getOperacion(), "tipoMensaje", nombre(fallo.getTipoMensaje()),
                    "detalle", fallo.getDetalle(), "fechaHora", fallo.getFechaHora(),
                    "usuarioId", fallo.getUsuarioId(), "intentos", fallo.getIntentos(),
                    "estado", nombre(fallo.getEstado()));
        }
        if (valor instanceof AntecedenteClinico antecedente) {
            return mapa("id", antecedente.id(), "pacienteId", antecedente.pacienteId(),
                    "descripcion", antecedente.descripcion(), "fecha", antecedente.fecha());
        }
        if (valor instanceof Usuario usuario) {
            return mapa("id", usuario.getId(), "nombreUsuario", usuario.getNombreUsuario(),
                    "nombreCompleto", usuario.getNombreCompleto(), "dni", usuario.getDni(),
                    "roles", usuario.getRoles().stream().map(Enum::name).toList(),
                    "activo", usuario.isActivo());
        }
        if (valor instanceof Enum<?> enumerado) {
            return enumerado.name();
        }
        return valor;
    }

    private Map<String, Object> paciente(Paciente paciente) {
        return mapa("id", paciente.getId(), "nombre", paciente.getNombre(),
                "apellidos", paciente.getApellidos(), "dni", paciente.getDni(),
                "fechaNacimiento", paciente.getFechaNacimiento(),
                "telefono", paciente.getTelefono(), "email", paciente.getEmail(),
                "direccion", paciente.getDireccion(),
                "numeroHistoriaClinica", paciente.getNumeroHistoriaClinica(),
                "fechaBaja", paciente.getFechaBaja(), "activo", paciente.getFechaBaja() == null);
    }

    private Map<String, Object> doctor(Doctor doctor) {
        return mapa("id", doctor.getId(), "nombre", doctor.getNombre(),
                "apellidos", doctor.getApellidos(), "dni", doctor.getDni(),
                "numeroColegiado", doctor.getNumeroColegiado(),
                "especialidad", doctor.getEspecialidad(),
                "telefono", doctor.getTelefono(), "email", doctor.getEmail());
    }

    private Map<String, Object> cita(Cita cita) {
        return mapa("id", cita.getId(), "fecha", cita.getFecha(), "hora", cita.getHora(),
                "estado", cita.getEstado(),
                "pacienteId", cita.getPaciente() == null ? null : cita.getPaciente().getId(),
                "doctorId", cita.getDoctor() == null ? null : cita.getDoctor().getId(),
                "fechaSolicitada", cita.getFechaSolicitada(),
                "horaSolicitada", cita.getHoraSolicitada(),
                "motivoCambio", cita.getMotivoCambio());
    }

    private Map<String, Object> tipoPrueba(TipoPrueba tipo) {
        return mapa("id", tipo.getId(), "nombre", tipo.getNombre(),
                "modalidad", nombre(tipo.getModalidad()),
                "equipoSalaRequeridos", tipo.getEquipoSalaRequeridos(),
                "duracionEstimadaMinutos", tipo.getDuracionEstimadaMinutos(),
                "preparacionPrevia", tipo.getPreparacionPrevia(),
                "usoContraste", tipo.getUsoContraste(),
                "requiereConsentimientoInformado", tipo.getRequiereConsentimientoInformado(),
                "requisitosSeguridad", tipo.getRequisitosSeguridad(),
                "prioridad", nombre(tipo.getPrioridad()),
                "permiteSeguimientoPeriodico", tipo.getPermiteSeguimientoPeriodico());
    }

    private Map<String, Object> solicitud(SolicitudPrueba solicitud) {
        return mapa("id", solicitud.getId(), "fechaSolicitud", solicitud.getFechaSolicitud(),
                "prioridad", nombre(solicitud.getPrioridad()),
                "indicacionClinica", solicitud.getIndicacionClinica(),
                "justificacion", solicitud.getJustificacion(),
                "estado", nombre(solicitud.getEstado()),
                "pacienteId", solicitud.getPaciente() == null ? null
                        : solicitud.getPaciente().getId(),
                "doctorId", solicitud.getDoctor() == null ? null
                        : solicitud.getDoctor().getId(),
                "tipoPrueba", aDto(solicitud.getTipoPrueba()),
                "consentimientoInformadoAceptado", solicitud.isConsentimientoInformadoAceptado(),
                "preparacionPrevia", solicitud.getPreparacionPrevia(),
                "usoContraste", solicitud.getUsoContraste(),
                "requiereConsentimientoInformado", solicitud.getRequiereConsentimientoInformado(),
                "versionCatalogo", solicitud.getVersionCatalogo(),
                "usuarioValidador", solicitud.getUsuarioValidador());
    }

    private Map<String, Object> informeClinico(InformeClinico informe) {
        return mapa("id", informe.getId(), "fecha", informe.getFecha(),
                "contenido", informe.getContenido(), "conclusion", informe.getConclusion(),
                "estado", nombre(informe.getEstado()),
                "solicitudId", informe.getSolicitud() == null ? null
                        : informe.getSolicitud().getId(),
                "pacienteId", informe.getPaciente() == null ? null
                        : informe.getPaciente().getId(),
                "doctorId", informe.getDoctor() == null ? null : informe.getDoctor().getId());
    }

    /**
     * Convierte un nodo JSON en el tipo de dominio que espera el controlador.
     *
     * @param nodo nodo JSON recibido
     * @param tipo tipo destino
     * @return instancia de dominio
     */
    public Object aDominio(JsonNode nodo, Class<?> tipo) {
        if (nodo == null || nodo.isNull()) {
            return null;
        }
        if (tipo == Cita.class) {
            Paciente paciente = configuracion.pacienteRepository
                    .findById(largo(nodo, "pacienteId")).orElse(null);
            Doctor doctor = configuracion.doctorRepository
                    .findById(largo(nodo, "doctorId")).orElse(null);
            return new Cita(largo(nodo, "id"), fecha(nodo, "fecha"), hora(nodo, "hora"),
                    texto(nodo, "estado"), paciente, doctor);
        }
        if (tipo == SolicitudPrueba.class) {
            SolicitudPrueba solicitud = new SolicitudPrueba();
            solicitud.setId(largo(nodo, "id"));
            solicitud.setFechaSolicitud(instante(nodo, "fechaSolicitud"));
            solicitud.setPrioridad(enumerado(nodo, "prioridad",
                    es.sescam.servidor.model.Prioridad.class));
            solicitud.setIndicacionClinica(texto(nodo, "indicacionClinica"));
            solicitud.setJustificacion(texto(nodo, "justificacion"));
            solicitud.setEstado(enumerado(nodo, "estado",
                    es.sescam.servidor.model.EstadoSolicitud.class));
            solicitud.setPaciente(configuracion.pacienteRepository
                    .findById(largo(nodo, "pacienteId")).orElse(null));
            solicitud.setDoctor(configuracion.doctorRepository
                    .findById(largo(nodo, "doctorId")).orElse(null));
            solicitud.setTipoPrueba(tipoPrueba(nodo.get("tipoPrueba")));
            solicitud.setConsentimientoInformadoAceptado(booleano(nodo,
                    "consentimientoInformadoAceptado"));
            solicitud.setPreparacionPrevia(texto(nodo, "preparacionPrevia"));
            solicitud.setUsoContraste(booleanoObjeto(nodo, "usoContraste"));
            solicitud.setRequiereConsentimientoInformado(booleanoObjeto(nodo,
                    "requiereConsentimientoInformado"));
            solicitud.setVersionCatalogo(texto(nodo, "versionCatalogo"));
            solicitud.setUsuarioValidador(texto(nodo, "usuarioValidador"));
            return solicitud;
        }
        if (tipo == InformeClinico.class) {
            SolicitudPrueba solicitud = configuracion.solicitudRepository
                    .findById(largo(nodo, "solicitudId")).orElse(null);
            Paciente paciente = configuracion.pacienteRepository
                    .findById(largo(nodo, "pacienteId")).orElse(null);
            Doctor doctor = configuracion.doctorRepository
                    .findById(largo(nodo, "doctorId")).orElse(null);
            es.sescam.servidor.model.EstadoInforme estado = enumerado(nodo, "estado",
                    es.sescam.servidor.model.EstadoInforme.class);
            return new InformeClinico(largo(nodo, "id"), instante(nodo, "fecha"),
                    texto(nodo, "contenido"), texto(nodo, "conclusion"),
                    estado == null ? es.sescam.servidor.model.EstadoInforme.BORRADOR : estado,
                    solicitud, paciente, doctor);
        }
        return Json.MAPPER.convertValue(nodo, tipo);
    }

    private TipoPrueba tipoPrueba(JsonNode nodo) {
        if (nodo == null || nodo.isNull()) {
            return null;
        }
        Long id = largo(nodo, "id");
        if (id != null) {
            Optional<TipoPrueba> existente = configuracion.parametrosRepository
                    .findTipoPruebaById(id);
            if (existente.isPresent()) {
                return existente.get();
            }
        }
        TipoPrueba tipo = new TipoPrueba();
        tipo.setId(id);
        tipo.setNombre(texto(nodo, "nombre"));
        tipo.setModalidad(enumerado(nodo, "modalidad",
                es.sescam.servidor.model.Modalidad.class));
        tipo.setEquipoSalaRequeridos(texto(nodo, "equipoSalaRequeridos"));
        JsonNode duracion = nodo.get("duracionEstimadaMinutos");
        tipo.setDuracionEstimadaMinutos(duracion == null || duracion.isNull()
                ? null : duracion.asInt());
        tipo.setPreparacionPrevia(texto(nodo, "preparacionPrevia"));
        tipo.setUsoContraste(booleanoObjeto(nodo, "usoContraste"));
        tipo.setRequiereConsentimientoInformado(booleanoObjeto(nodo,
                "requiereConsentimientoInformado"));
        tipo.setRequisitosSeguridad(texto(nodo, "requisitosSeguridad"));
        tipo.setPrioridad(enumerado(nodo, "prioridad",
                es.sescam.servidor.model.Prioridad.class));
        tipo.setPermiteSeguimientoPeriodico(booleanoObjeto(nodo,
                "permiteSeguimientoPeriodico"));
        return tipo;
    }

    private static Long largo(JsonNode nodo, String campo) {
        JsonNode valor = nodo.get(campo);
        return valor == null || valor.isNull() ? null : valor.asLong();
    }

    private static String texto(JsonNode nodo, String campo) {
        JsonNode valor = nodo.get(campo);
        return valor == null || valor.isNull() ? null : valor.asText();
    }

    private static boolean booleano(JsonNode nodo, String campo) {
        JsonNode valor = nodo.get(campo);
        return valor != null && !valor.isNull() && valor.asBoolean();
    }

    private static Boolean booleanoObjeto(JsonNode nodo, String campo) {
        JsonNode valor = nodo.get(campo);
        return valor == null || valor.isNull() ? null : valor.asBoolean();
    }

    private static java.time.LocalDate fecha(JsonNode nodo, String campo) {
        String valor = texto(nodo, campo);
        return valor == null ? null : java.time.LocalDate.parse(valor);
    }

    private static java.time.LocalTime hora(JsonNode nodo, String campo) {
        String valor = texto(nodo, campo);
        return valor == null ? null : java.time.LocalTime.parse(valor);
    }

    private static java.time.Instant instante(JsonNode nodo, String campo) {
        String valor = texto(nodo, campo);
        return valor == null ? null : java.time.Instant.parse(valor);
    }

    private static <E extends Enum<E>> E enumerado(JsonNode nodo, String campo, Class<E> tipo) {
        String valor = texto(nodo, campo);
        return valor == null ? null : Enum.valueOf(tipo, valor);
    }

    private static String nombre(Enum<?> valor) {
        return valor == null ? null : valor.name();
    }

    private static Map<String, Object> mapa(Object... pares) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        for (int i = 0; i < pares.length; i += 2) {
            mapa.put((String) pares[i], pares[i + 1]);
        }
        return mapa;
    }
}
