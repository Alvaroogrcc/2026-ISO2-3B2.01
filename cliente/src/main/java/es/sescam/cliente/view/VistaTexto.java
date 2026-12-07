package es.sescam.cliente.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import es.sescam.cliente.controller.AgendaMedicaController;
import es.sescam.cliente.controller.AgendaMedicaControllerImpl;
import es.sescam.cliente.controller.AuditoriaController;
import es.sescam.cliente.controller.AuditoriaControllerImpl;
import es.sescam.cliente.controller.CitaController;
import es.sescam.cliente.controller.CitaControllerImpl;
import es.sescam.cliente.controller.DoctorController;
import es.sescam.cliente.controller.DoctorControllerImpl;
import es.sescam.cliente.controller.EstadisticaGlobalController;
import es.sescam.cliente.controller.EstadisticaGlobalControllerImpl;
import es.sescam.cliente.controller.EstadisticaMedicoController;
import es.sescam.cliente.controller.EstadisticaMedicoControllerImpl;
import es.sescam.cliente.controller.EstadoSolicitudesController;
import es.sescam.cliente.controller.EstadoSolicitudesControllerImpl;
import es.sescam.cliente.controller.HistorialPruebasController;
import es.sescam.cliente.controller.HistorialPruebasControllerImpl;
import es.sescam.cliente.controller.IncidenciaEncuestaController;
import es.sescam.cliente.controller.IncidenciaEncuestaControllerImpl;
import es.sescam.cliente.controller.InformacionSeguimientoController;
import es.sescam.cliente.controller.InformacionSeguimientoControllerImpl;
import es.sescam.cliente.controller.InformeClinicoController;
import es.sescam.cliente.controller.InformeClinicoControllerImpl;
import es.sescam.cliente.controller.InformeOperativoController;
import es.sescam.cliente.controller.InformeOperativoControllerImpl;
import es.sescam.cliente.controller.IntegracionHospitalariaController;
import es.sescam.cliente.controller.IntegracionHospitalariaControllerImpl;
import es.sescam.cliente.controller.ListaEsperaController;
import es.sescam.cliente.controller.ListaEsperaControllerImpl;
import es.sescam.cliente.controller.NotificacionController;
import es.sescam.cliente.controller.NotificacionControllerImpl;
import es.sescam.cliente.controller.PacienteController;
import es.sescam.cliente.controller.PacienteControllerImpl;
import es.sescam.cliente.controller.ParametrosMaestrosController;
import es.sescam.cliente.controller.ParametrosMaestrosControllerImpl;
import es.sescam.cliente.controller.RegistroRealizacionController;
import es.sescam.cliente.controller.RegistroRealizacionControllerImpl;
import es.sescam.cliente.controller.SeguimientoController;
import es.sescam.cliente.controller.SeguimientoControllerImpl;
import es.sescam.cliente.controller.SolicitudPruebaController;
import es.sescam.cliente.controller.SolicitudPruebaControllerImpl;
import es.sescam.cliente.model.AuditoriaDTO;
import es.sescam.cliente.model.AgendaMedicaDTO;
import es.sescam.cliente.model.CitaDTO;
import es.sescam.cliente.model.ExcepcionAgendaDTO;
import es.sescam.cliente.model.FiltroAuditoriaDTO;
import es.sescam.cliente.model.DoctorDTO;
import es.sescam.cliente.model.EntradaHistorialPruebaDTO;
import es.sescam.cliente.model.EncuestaSatisfaccionDTO;
import es.sescam.cliente.model.IncidenciaPacienteDTO;
import es.sescam.cliente.model.EstadisticasGlobalesDTO;
import es.sescam.cliente.model.EstadisticasMedicoDTO;
import es.sescam.cliente.model.EstadoSolicitud;
import es.sescam.cliente.model.FilaEstadisticaDTO;
import es.sescam.cliente.model.RolEstadistica;
import es.sescam.cliente.model.HorarioAtencionDTO;
import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.model.SolicitudEstadoDTO;
import es.sescam.cliente.model.AntecedenteClinicoDTO;
import es.sescam.cliente.model.FalloIntegracionDTO;
import es.sescam.cliente.model.ImagenMedicaDTO;
import es.sescam.cliente.model.IncidenciaDTO;
import es.sescam.cliente.model.InformacionSeguimientoDTO;
import es.sescam.cliente.model.InformeClinicoDTO;
import es.sescam.cliente.model.InformeOperativoDTO;
import es.sescam.cliente.model.ListaEsperaDTO;
import es.sescam.cliente.model.MensajeIntegracionDTO;
import es.sescam.cliente.model.NotificacionDTO;
import es.sescam.cliente.model.OperacionAdmision;
import es.sescam.cliente.model.PacienteDTO;
import es.sescam.cliente.model.RegistroRealizacionDTO;
import es.sescam.cliente.model.ParametroPrioridadDTO;
import es.sescam.cliente.model.PeriodicidadDTO;
import es.sescam.cliente.model.PoliticaCitacionDTO;
import es.sescam.cliente.model.PrioridadSolicitud;
import es.sescam.cliente.model.ProtocoloDTO;
import es.sescam.cliente.model.ReglaSeguimientoDTO;
import es.sescam.cliente.model.SeguimientoDTO;
import es.sescam.cliente.model.SolicitudPruebaDTO;
import es.sescam.cliente.model.TipoMensajeIntegracion;
import es.sescam.cliente.model.TipoPruebaDTO;
import es.sescam.cliente.model.UsuarioDTO;
import es.sescam.cliente.model.UsoRecursoMedicoDTO;
import es.sescam.cliente.model.AdherenciaSeguimientoMedicoDTO;
import es.sescam.cliente.service.http.ApiClienteProxy;
import es.sescam.cliente.service.AuditoriaApiClient;
import es.sescam.cliente.service.AgendaMedicaApiClient;
import es.sescam.cliente.service.CitaApiClient;
import es.sescam.cliente.service.DoctorApiClient;
import es.sescam.cliente.service.EstadisticaGlobalApiClient;
import es.sescam.cliente.service.EstadisticaMedicoApiClient;
import es.sescam.cliente.service.EstadoSolicitudesApiClient;
import es.sescam.cliente.service.HistorialPruebasApiClient;
import es.sescam.cliente.service.IncidenciaEncuestaApiClient;
import es.sescam.cliente.service.InformeClinicoApiClient;
import es.sescam.cliente.service.InformeOperativoApiClient;
import es.sescam.cliente.service.InformacionSeguimientoApiClient;
import es.sescam.cliente.service.IntegracionHospitalariaApiClient;
import es.sescam.cliente.service.ListaEsperaApiClient;
import es.sescam.cliente.service.NotificacionApiClient;
import es.sescam.cliente.service.PacienteApiClient;
import es.sescam.cliente.service.ParametrosMaestrosApiClient;
import es.sescam.cliente.service.RegistroRealizacionApiClient;
import es.sescam.cliente.service.SeguimientoApiClient;
import es.sescam.cliente.service.SolicitudPruebaApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.view.AuditoriaView;
import es.sescam.cliente.view.AgendaMedicaView;
import es.sescam.cliente.view.CitaView;
import es.sescam.cliente.view.DoctorView;
import es.sescam.cliente.view.EstadisticaGlobalView;
import es.sescam.cliente.view.EstadisticaMedicoView;
import es.sescam.cliente.view.EstadoSolicitudesView;
import es.sescam.cliente.view.HistorialPruebasView;
import es.sescam.cliente.view.IncidenciaEncuestaView;
import es.sescam.cliente.view.InformeClinicoView;
import es.sescam.cliente.view.InformeOperativoView;
import es.sescam.cliente.view.InformacionSeguimientoView;
import es.sescam.cliente.view.IntegracionHospitalariaView;
import es.sescam.cliente.view.ListaEsperaView;
import es.sescam.cliente.view.NotificacionView;
import es.sescam.cliente.view.PacienteView;
import es.sescam.cliente.view.ParametrosMaestrosView;
import es.sescam.cliente.view.RegistroRealizacionView;
import es.sescam.cliente.view.SeguimientoView;
import es.sescam.cliente.view.SolicitudPruebaView;

public final class VistaTexto implements PacienteView, CitaView, DoctorView,
        EstadisticaGlobalView, EstadoSolicitudesView, HistorialPruebasView,
        EstadisticaMedicoView,
        IncidenciaEncuestaView,
        InformeClinicoView, InformeOperativoView, InformacionSeguimientoView,
        SolicitudPruebaView, ListaEsperaView,
        SeguimientoView, NotificacionView, ParametrosMaestrosView, AuditoriaView,
        AgendaMedicaView, IntegracionHospitalariaView, RegistroRealizacionView, UsuarioView {

    private TablaResultados tabla;
    private JTextArea area;

    /**
     * Conecta la vista con los componentes de resultados.
     *
     * @param tabla tabla de listados
     * @param area área de detalle
     */
    public void establecerResultados(TablaResultados tabla, JTextArea area) {
        this.tabla = Objects.requireNonNull(tabla, "tabla");
        this.area = Objects.requireNonNull(area, "area");
    }

    @Override
    public void mostrarPaciente(PacienteDTO paciente) {
        escribir(paciente);
    }

    @Override
    public void mostrarPacientes(List<PacienteDTO> pacientes) {
        mostrarLista(pacientes);
    }

    @Override
    public void mostrarHistorial(List<EntradaHistorialPruebaDTO> historial) {
        mostrarLista(historial);
    }

    @Override
    public void mostrarDetalle(EntradaHistorialPruebaDTO entrada) {
        escribir(entrada);
    }

    @Override
    public void mostrarInforme(InformeOperativoDTO informe) {
        if (informe != null && informe.getColumnas() != null && !informe.getFilas().isEmpty()) {
            tabla.mostrar(informe.getColumnas().toArray(new String[0]),
                    informe.getFilas().stream().map(fila -> fila.toArray()).toList());
        }
        escribir(informe);
    }

    @Override
    public void mostrarCsv(String csv) {
        escribir(csv);
    }

    @Override
    public void mostrarEstadisticas(EstadisticasMedicoDTO estadisticas) {
        if (estadisticas != null && !estadisticas.getUsoRecursos().isEmpty()) {
            tabla.mostrar(columnas(estadisticas.getUsoRecursos().get(0)),
                    filas(estadisticas.getUsoRecursos()));
        }
        escribir(estadisticas);
    }

    @Override
    public void mostrarEstadisticas(EstadisticasGlobalesDTO estadisticas) {
        mostrarLista(estadisticas == null ? null : estadisticas.getFilas());
    }

    @Override
    public void mostrarSolicitudes(List<SolicitudEstadoDTO> solicitudes) {
        mostrarLista(solicitudes);
    }

    @Override
    public void mostrarDetalle(SolicitudEstadoDTO solicitud) {
        escribir(solicitud);
    }

    @Override
    public void mostrarDisponibilidad(List<HuecoAgendaDTO> disponibilidad) {
        mostrarLista(disponibilidad);
    }

    @Override
    public void mostrarCita(CitaDTO cita) {
        escribir(cita);
    }

    @Override
    public void mostrarCitas(List<CitaDTO> citas) {
        mostrarLista(citas);
    }

    @Override
    public void mostrarDoctor(DoctorDTO doctor) {
        escribir(doctor);
    }

    @Override
    public void mostrarDoctores(List<DoctorDTO> doctores) {
        mostrarLista(doctores);
    }

    @Override
    public void mostrarInformes(List<InformeClinicoDTO> informes) {
        mostrarLista(informes);
    }

    @Override
    public void mostrarInforme(InformeClinicoDTO informe) {
        escribir(informe);
    }

    @Override
    public void mostrarIncidencia(IncidenciaPacienteDTO incidencia) {
        escribir(incidencia);
    }

    @Override
    public void mostrarIncidenciasPaciente(List<IncidenciaPacienteDTO> incidencias) {
        mostrarLista(incidencias);
    }

    @Override
    public void mostrarEncuesta(EncuestaSatisfaccionDTO encuesta) {
        escribir(encuesta);
    }

    @Override
    public void mostrarImagenes(List<ImagenMedicaDTO> imagenes) {
        mostrarLista(imagenes);
    }

    @Override
    public void mostrarTiposPrueba(List<TipoPruebaDTO> tiposPrueba) {
        mostrarLista(tiposPrueba);
    }

    @Override
    public void mostrarSolicitudesPendientes(List<SolicitudPruebaDTO> solicitudes) {
        mostrarLista(solicitudes);
    }

    @Override
    public void mostrarListaEspera(List<ListaEsperaDTO> entradas) {
        mostrarLista(entradas);
    }

    @Override
    public void mostrarEntrada(ListaEsperaDTO entrada) {
        escribir(entrada);
    }

    @Override
    public void mostrarHueco(Optional<LocalTime> hueco) {
        escribir(hueco != null && hueco.isPresent()
                ? "Hueco disponible: " + hueco.orElseThrow()
                : "No hay hueco disponible.");
    }

    @Override
    public void mostrarProtocolos(List<ProtocoloDTO> protocolos) {
        mostrarLista(protocolos);
    }

    @Override
    public void mostrarHorarios(List<HorarioAtencionDTO> horarios) {
        mostrarLista(horarios);
    }

    @Override
    public void mostrarPoliticas(List<PoliticaCitacionDTO> politicas) {
        mostrarLista(politicas);
    }

    @Override
    public void mostrarParametrosPrioridad(List<ParametroPrioridadDTO> parametros) {
        mostrarLista(parametros);
    }

    @Override
    public void mostrarNivelesPrioridad(List<String> niveles) {
        mostrarLista(niveles);
    }

    @Override
    public void mostrarPistas(List<AuditoriaDTO> pistas) {
        mostrarLista(pistas);
    }

    @Override
    public void mostrarAgendas(List<AgendaMedicaDTO> agendas) {
        mostrarLista(agendas);
    }

    @Override
    public void mostrarExcepciones(List<ExcepcionAgendaDTO> excepciones) {
        mostrarLista(excepciones);
    }

    @Override
    public void mostrarAntecedentes(List<AntecedenteClinicoDTO> antecedentes) {
        mostrarLista(antecedentes);
    }

    @Override
    public void mostrarFallo(FalloIntegracionDTO fallo) {
        escribir(fallo);
    }

    @Override
    public void mostrarFallos(List<FalloIntegracionDTO> fallos) {
        mostrarLista(fallos);
    }

    @Override
    public void mostrarNotificaciones(List<NotificacionDTO> notificaciones) {
        mostrarLista(notificaciones);
    }

    @Override
    public void mostrarNotificacion(NotificacionDTO notificacion) {
        escribir(notificacion);
    }

    @Override
    public void mostrarRegla(ReglaSeguimientoDTO regla) {
        escribir(regla);
    }

    @Override
    public void mostrarReglas(List<ReglaSeguimientoDTO> reglas) {
        mostrarLista(reglas);
    }

    @Override
    public void mostrarSeguimiento(SeguimientoDTO seguimiento) {
        escribir(seguimiento);
    }

    @Override
    public void mostrarSeguimientos(List<SeguimientoDTO> seguimientos) {
        mostrarLista(seguimientos);
    }

    @Override
    public void mostrarInformacionSeguimientos(
            List<InformacionSeguimientoDTO> seguimientos) {
        mostrarLista(seguimientos);
    }

    @Override
    public void mostrarInformacionSeguimiento(InformacionSeguimientoDTO seguimiento) {
        escribir(seguimiento);
    }

    @Override
    public void mostrarRegistro(RegistroRealizacionDTO registro) {
        escribir(registro);
    }

    @Override
    public void mostrarIncidencias(List<IncidenciaDTO> incidencias) {
        mostrarLista(incidencias);
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        escribir(mensaje);
    }

    @Override
    public void mostrarConfirmacion(String mensaje) {
        escribir("OK: " + mensaje);
    }

    @Override
    public void mostrarError(String mensaje) {
        escribir("Error: " + mensaje);
    }

    @Override
    public void mostrarUsuarios(List<UsuarioDTO> usuarios) {
        mostrarLista(usuarios);
    }

    @Override
    public void mostrarUsuario(UsuarioDTO usuario) {
        escribir(usuario);
    }

    @Override
    public void mostrarPermisos(Set<String> permisos) {
        mostrarLista(new ArrayList<>(permisos));
    }

    private void mostrarLista(List<?> elementos) {
        if (elementos == null || elementos.isEmpty()) {
            tabla.limpiar();
            escribir("No hay resultados.");
            return;
        }
        tabla.mostrar(columnas(elementos.get(0)), filas(elementos));
        escribir("Resultados: " + elementos.size());
    }

    private List<Object[]> filas(List<?> elementos) {
        return elementos.stream().map(this::fila).toList();
    }

    private String[] columnas(Object muestra) {
        if (muestra instanceof PacienteDTO) {
            return new String[] {"ID", "Nombre", "Apellidos", "DNI", "Teléfono", "Email"};
        }
        if (muestra instanceof CitaDTO) {
            return new String[] {"ID", "Fecha", "Hora", "Estado", "Paciente", "Doctor"};
        }
        if (muestra instanceof DoctorDTO) {
            return new String[] {"ID", "Nombre", "Apellidos", "DNI", "Especialidad", "Colegiado"};
        }
        if (muestra instanceof TipoPruebaDTO) {
            return new String[] {"ID", "Nombre", "Modalidad", "Prioridad", "Duración"};
        }
        if (muestra instanceof AgendaMedicaDTO) {
            return new String[] {"ID", "Médico", "Fecha", "Inicio", "Fin", "Capacidad", "Activa"};
        }
        if (muestra instanceof ExcepcionAgendaDTO) {
            return new String[] {"ID", "Médico", "Desde", "Hasta", "Motivo"};
        }
        if (muestra instanceof HuecoAgendaDTO) {
            return new String[] {"Fecha", "Inicio", "Fin", "Libres", "Totales"};
        }
        if (muestra instanceof ProtocoloDTO) {
            return new String[] {"ID", "Tipo", "Nombre", "Activo"};
        }
        if (muestra instanceof HorarioAtencionDTO) {
            return new String[] {"ID", "Día", "Inicio", "Fin", "Slot", "Activo"};
        }
        if (muestra instanceof PoliticaCitacionDTO) {
            return new String[] {"ID", "Nombre", "Antelación mín.", "Antelación máx.", "Activa"};
        }
        if (muestra instanceof ParametroPrioridadDTO) {
            return new String[] {"ID", "Prioridad", "Días máximos", "Activo"};
        }
        if (muestra instanceof SolicitudPruebaDTO) {
            return new String[] {"ID", "Fecha", "Estado", "Prioridad", "Paciente", "Doctor", "Tipo"};
        }
        if (muestra instanceof InformeClinicoDTO) {
            return new String[] {"ID", "Fecha", "Estado", "Solicitud", "Paciente", "Conclusión"};
        }
        if (muestra instanceof ImagenMedicaDTO) {
            return new String[] {"ID", "Estudio", "Serie", "Formato"};
        }
        if (muestra instanceof EntradaHistorialPruebaDTO) {
            return new String[] {"Solicitud", "Tipo", "Modalidad", "Estado", "Realización", "Informe"};
        }
        if (muestra instanceof SolicitudEstadoDTO) {
            return new String[] {"Solicitud", "Tipo", "Estado", "Paciente", "Cita"};
        }
        if (muestra instanceof ListaEsperaDTO) {
            return new String[] {"ID", "Paciente", "Prueba", "Prioridad", "Estado", "Entrada"};
        }
        if (muestra instanceof NotificacionDTO) {
            return new String[] {"ID", "Tipo", "Estado", "Destinatario", "Intentos"};
        }
        if (muestra instanceof SeguimientoDTO) {
            return new String[] {"ID", "Regla", "Fecha", "Estado", "Orden"};
        }
        if (muestra instanceof ReglaSeguimientoDTO) {
            return new String[] {"ID", "Paciente", "Periodicidad", "Nº", "Inicio", "Estado"};
        }
        if (muestra instanceof InformacionSeguimientoDTO) {
            return new String[] {"Seguimiento", "Prueba", "Fecha", "Estado", "Recomendaciones"};
        }
        if (muestra instanceof IncidenciaPacienteDTO) {
            return new String[] {"ID", "Solicitud", "Categoría", "Estado", "Fecha"};
        }
        if (muestra instanceof EncuestaSatisfaccionDTO) {
            return new String[] {"ID", "Solicitud", "Puntuación", "Comentario"};
        }
        if (muestra instanceof RegistroRealizacionDTO) {
            return new String[] {"ID", "Cita", "Solicitud", "Estado", "Fecha", "Incidencias"};
        }
        if (muestra instanceof IncidenciaDTO) {
            return new String[] {"ID", "Cita", "Solicitud", "Paciente", "Descripción"};
        }
        if (muestra instanceof AuditoriaDTO) {
            return new String[] {"ID", "Tipo", "Usuario", "Fecha", "Recurso", "Acción"};
        }
        if (muestra instanceof FalloIntegracionDTO) {
            return new String[] {"ID", "Sistema", "Operación", "Tipo", "Estado", "Intentos"};
        }
        if (muestra instanceof AntecedenteClinicoDTO) {
            return new String[] {"ID", "Paciente", "Descripción", "Fecha"};
        }
        if (muestra instanceof FilaEstadisticaDTO) {
            return new String[] {"Módulo", "Rol", "Tipo", "Estado", "Cantidad"};
        }
        if (muestra instanceof UsoRecursoMedicoDTO) {
            return new String[] {"Tipo", "Recurso", "Solicitudes", "Minutos"};
        }
        if (muestra instanceof AdherenciaSeguimientoMedicoDTO) {
            return new String[] {"Estado", "Cantidad"};
        }
        if (muestra instanceof UsuarioDTO) {
            return new String[] {"ID", "Usuario", "Nombre", "DNI", "Roles", "Activo"};
        }
        return new String[] {"Resultado"};
    }

    private Object[] fila(Object elemento) {
        if (elemento instanceof PacienteDTO p) {
            return new Object[] {p.getId(), p.getNombre(), p.getApellidos(), p.getDni(),
                    p.getTelefono(), p.getEmail()};
        }
        if (elemento instanceof CitaDTO c) {
            return new Object[] {c.getId(), c.getFecha(), c.getHora(), c.getEstado(),
                    c.getPacienteId(), c.getDoctorId()};
        }
        if (elemento instanceof DoctorDTO d) {
            return new Object[] {d.getId(), d.getNombre(), d.getApellidos(), d.getDni(),
                    d.getEspecialidad(), d.getNumeroColegiado()};
        }
        if (elemento instanceof TipoPruebaDTO t) {
            return new Object[] {t.getId(), t.getNombre(), t.getModalidad(), t.getPrioridad(),
                    t.getDuracionEstimadaMinutos()};
        }
        if (elemento instanceof AgendaMedicaDTO a) {
            return new Object[] {a.getId(), a.getDoctorId(), a.getFecha(), a.getHoraInicio(),
                    a.getHoraFin(), a.getCapacidad(), a.getActiva()};
        }
        if (elemento instanceof ExcepcionAgendaDTO e) {
            return new Object[] {e.getId(), e.getDoctorId(), e.getFechaInicio(), e.getFechaFin(),
                    e.getMotivo()};
        }
        if (elemento instanceof HuecoAgendaDTO h) {
            return new Object[] {h.getFecha(), h.getHoraInicio(), h.getHoraFin(), h.getSlotsLibres(),
                    h.getSlotsTotales()};
        }
        if (elemento instanceof ProtocoloDTO p) {
            return new Object[] {p.getId(), p.getTipoPruebaId(), p.getNombre(), p.getActivo()};
        }
        if (elemento instanceof HorarioAtencionDTO h) {
            return new Object[] {h.getId(), h.getDiaSemana(), h.getHoraInicio(), h.getHoraFin(),
                    h.getDuracionSlotMinutos(), h.getActivo()};
        }
        if (elemento instanceof PoliticaCitacionDTO p) {
            return new Object[] {p.getId(), p.getNombre(), p.getDiasAntelacionMinima(),
                    p.getDiasAntelacionMaxima(), p.getActiva()};
        }
        if (elemento instanceof ParametroPrioridadDTO p) {
            return new Object[] {p.getId(), p.getPrioridad(), p.getDiasMaximosEspera(), p.getActivo()};
        }
        if (elemento instanceof SolicitudPruebaDTO s) {
            return new Object[] {s.getId(), s.getFechaSolicitud(), s.getEstado(), s.getPrioridad(),
                    s.getPacienteId(), s.getDoctorId(),
                    s.getTipoPrueba() == null ? null : s.getTipoPrueba().getNombre()};
        }
        if (elemento instanceof InformeClinicoDTO i) {
            return new Object[] {i.getId(), i.getFecha(), i.getEstado(), i.getSolicitudId(),
                    i.getPacienteId(), i.getConclusion()};
        }
        if (elemento instanceof ImagenMedicaDTO i) {
            return new Object[] {i.getId(), i.getEstudioId(), i.getSerie(), i.getFormato()};
        }
        if (elemento instanceof EntradaHistorialPruebaDTO e) {
            return new Object[] {e.getSolicitudId(), e.getTipoPruebaNombre(), e.getModalidad(),
                    e.getEstado(), e.getFechaRealizacion(), e.getInformeId()};
        }
        if (elemento instanceof SolicitudEstadoDTO s) {
            return new Object[] {s.getSolicitudId(), s.getTipoPruebaNombre(), s.getEstado(),
                    s.getPacienteNombre(), s.getCitaId()};
        }
        if (elemento instanceof ListaEsperaDTO l) {
            return new Object[] {l.getId(), l.getPacienteId(), l.getTipoPruebaNombre(),
                    l.getPrioridad(), l.getEstado(), l.getFechaEntrada()};
        }
        if (elemento instanceof NotificacionDTO n) {
            return new Object[] {n.getId(), n.getTipo(), n.getEstado(), n.getDestinatario(),
                    n.getIntentos()};
        }
        if (elemento instanceof SeguimientoDTO s) {
            return new Object[] {s.getId(), s.getReglaId(), s.getFechaPrevista(), s.getEstado(),
                    s.getNumeroOrden()};
        }
        if (elemento instanceof ReglaSeguimientoDTO r) {
            return new Object[] {r.getId(), r.getPacienteId(), r.getPeriodicidad(),
                    r.getNumeroSeguimientos(), r.getFechaInicio(), r.getEstado()};
        }
        if (elemento instanceof InformacionSeguimientoDTO i) {
            return new Object[] {i.getSeguimientoId(), i.getTipoPruebaNombre(), i.getFechaPrevista(),
                    i.getEstado(), i.getRecomendaciones()};
        }
        if (elemento instanceof IncidenciaPacienteDTO i) {
            return new Object[] {i.getId(), i.getSolicitudId(), i.getCategoria(), i.getEstado(),
                    i.getFechaRegistro()};
        }
        if (elemento instanceof EncuestaSatisfaccionDTO e) {
            return new Object[] {e.getId(), e.getSolicitudId(), e.getPuntuacion(), e.getComentario()};
        }
        if (elemento instanceof RegistroRealizacionDTO r) {
            return new Object[] {r.getId(), r.getCitaId(), r.getSolicitudId(), r.getEstadoCita(),
                    r.getFechaHoraRealizacion(), r.getIncidencias().size()};
        }
        if (elemento instanceof IncidenciaDTO i) {
            return new Object[] {i.getId(), i.getCitaId(), i.getSolicitudId(), i.getPacienteId(),
                    i.getDescripcion()};
        }
        if (elemento instanceof AuditoriaDTO a) {
            return new Object[] {a.getId(), a.getTipo(), a.getUsuarioId(), a.getFechaHora(),
                    a.getRecurso(), a.getAccion()};
        }
        if (elemento instanceof FalloIntegracionDTO f) {
            return new Object[] {f.getId(), f.getSistema(), f.getOperacion(), f.getTipoMensaje(),
                    f.getEstado(), f.getIntentos()};
        }
        if (elemento instanceof AntecedenteClinicoDTO a) {
            return new Object[] {a.getId(), a.getPacienteId(), a.getDescripcion(), a.getFecha()};
        }
        if (elemento instanceof FilaEstadisticaDTO f) {
            return new Object[] {f.getModulo(), f.getRol(), f.getTipoPrueba(), f.getEstado(),
                    f.getCantidad()};
        }
        if (elemento instanceof UsoRecursoMedicoDTO u) {
            return new Object[] {u.getTipoPrueba(), u.getRecurso(), u.getCantidadSolicitudes(),
                    u.getDuracionTotalMinutos()};
        }
        if (elemento instanceof AdherenciaSeguimientoMedicoDTO a) {
            return new Object[] {a.getEstadoSeguimiento(), a.getCantidad()};
        }
        if (elemento instanceof UsuarioDTO u) {
            return new Object[] {u.getId(), u.getNombreUsuario(), u.getNombreCompleto(),
                    u.getDni(), String.join(", ", u.getRoles()), u.isActivo()};
        }
        return new Object[] {formatear(elemento)};
    }

    private void escribir(Object valor) {
        String mensaje = valor == null ? "-" : formatear(valor);
        area.append(mensaje + "\n");
        area.setCaretPosition(area.getDocument().getLength());
    }

    private String formatear(Object valor) {
        if (valor instanceof EstadisticasMedicoDTO estadisticas) {
            return "Estadisticas medico " + estadisticas.getDoctorNombre()
                    + " [" + estadisticas.getDesde() + ".." + estadisticas.getHasta() + "]"
                    + " solicitudes=" + estadisticas.getTotalSolicitudes()
                    + ", conEspera=" + estadisticas.getSolicitudesConEspera()
                    + ", esperaMediaDias=" + estadisticas.getTiempoEsperaMedioDias()
                    + ", recursos=" + estadisticas.getUsoRecursos().size()
                    + ", adherencia=" + estadisticas.getPorcentajeAdherencia() + "% ("
                    + estadisticas.getSeguimientosAdheridos() + "/"
                    + estadisticas.getTotalSeguimientos() + ")";
        }
        if (valor instanceof FilaEstadisticaDTO fila) {
            return "Estadística " + fila.getModulo() + " / " + fila.getRol() + " / "
                    + fila.getTipoPrueba() + " / " + fila.getEstado() + ": "
                    + fila.getCantidad();
        }
        if (valor instanceof InformeOperativoDTO informe) {
            return "Informe " + informe.getTipo() + " (" + informe.getDesde() + " - "
                    + informe.getHasta() + "): " + informe.getFilas().size() + " filas";
        }
        if (valor instanceof SolicitudEstadoDTO solicitud) {
            return "Solicitud #" + solicitud.getSolicitudId() + ": "
                    + solicitud.getTipoPruebaNombre() + " [" + solicitud.getEstado()
                    + "] paciente=" + solicitud.getPacienteNombre()
                    + " cita=" + solicitud.getCitaId();
        }
        if (valor instanceof HuecoAgendaDTO hueco) {
            return "Agenda " + hueco.getFecha() + ": " + hueco.getSlotsLibres()
                    + " libres de " + hueco.getSlotsTotales()
                    + " (" + hueco.getHoraInicio() + "-" + hueco.getHoraFin() + ")";
        }
        if (valor instanceof EntradaHistorialPruebaDTO entrada) {
            return "Historial #" + entrada.getSolicitudId() + ": "
                    + entrada.getTipoPruebaNombre() + " (" + entrada.getModalidad() + ") ["
                    + entrada.getEstado() + "] fecha=" + entrada.getFechaRealizacion()
                    + " informe=" + (entrada.getInformeId() == null ? "No" : "Sí");
        }
        if (valor instanceof PacienteDTO paciente) {
            return "Paciente #" + paciente.getId() + ": " + paciente.getNombre() + " "
                    + paciente.getApellidos() + " (" + paciente.getDni() + ")";
        }
        if (valor instanceof CitaDTO cita) {
            String texto = "Cita #" + cita.getId() + ": " + cita.getFecha() + " " + cita.getHora()
                    + " [" + cita.getEstado() + "] paciente=" + cita.getPacienteId();
            if ("CAMBIO_SOLICITADO".equals(cita.getEstado())) {
                texto += " | cambio solicitado: " + cita.getFechaSolicitada() + " "
                        + cita.getHoraSolicitada() + " (" + cita.getMotivoCambio() + ")";
            }
            return texto;
        }
        if (valor instanceof DoctorDTO doctor) {
            return "Médico #" + doctor.getId() + ": " + doctor.getNombre() + " "
                    + doctor.getApellidos() + " (" + doctor.getEspecialidad() + ")";
        }
        if (valor instanceof InformeClinicoDTO informe) {
            return "Informe #" + informe.getId() + ": " + informe.getEstado()
                    + " solicitud=" + informe.getSolicitudId() + " - " + informe.getConclusion();
        }
        if (valor instanceof ImagenMedicaDTO imagen) {
            return "Imagen #" + imagen.getId() + ": estudio=" + imagen.getEstudioId()
                    + " serie=" + imagen.getSerie() + " (" + imagen.getFormato() + ")";
        }
        if (valor instanceof SolicitudPruebaDTO solicitud) {
            return "Solicitud #" + solicitud.getId() + ": " + solicitud.getEstado()
                    + " paciente=" + solicitud.getPacienteId()
                    + " prioridad=" + solicitud.getPrioridad();
        }
        if (valor instanceof ListaEsperaDTO entrada) {
            return "Lista de espera #" + entrada.getId() + ": paciente="
                    + entrada.getPacienteId() + " prueba=" + entrada.getTipoPruebaNombre()
                    + " prioridad=" + entrada.getPrioridad() + " estado=" + entrada.getEstado();
        }
        if (valor instanceof TipoPruebaDTO tipo) {
            return "Tipo de prueba #" + tipo.getId() + ": " + tipo.getNombre()
                    + " (" + tipo.getModalidad() + ")";
        }
        if (valor instanceof ProtocoloDTO protocolo) {
            return "Protocolo #" + protocolo.getId() + ": " + protocolo.getNombre();
        }
        if (valor instanceof HorarioAtencionDTO horario) {
            return "Horario #" + horario.getId() + ": " + horario.getDiaSemana()
                    + " " + horario.getHoraInicio() + "-" + horario.getHoraFin();
        }
        if (valor instanceof PoliticaCitacionDTO politica) {
            return "Política #" + politica.getId() + ": " + politica.getNombre();
        }
        if (valor instanceof ParametroPrioridadDTO parametro) {
            return "Prioridad #" + parametro.getId() + ": " + parametro.getPrioridad()
                    + " (" + parametro.getDiasMaximosEspera() + " días)";
        }
        if (valor instanceof AuditoriaDTO pista) {
            return "Pista #" + pista.getId() + ": " + pista.getTipo() + " usuario="
                    + pista.getUsuarioId() + " " + pista.getFechaHora() + " recurso="
                    + pista.getRecurso() + " acción=" + pista.getAccion();
        }
        if (valor instanceof AgendaMedicaDTO agenda) {
            return "Agenda #" + agenda.getId() + ": médico=" + agenda.getDoctorId()
                    + " " + agenda.getFecha() + " " + agenda.getHoraInicio() + "-"
                    + agenda.getHoraFin() + " capacidad=" + agenda.getCapacidad()
                    + " activa=" + agenda.getActiva();
        }
        if (valor instanceof ExcepcionAgendaDTO excepcion) {
            return "Excepción #" + excepcion.getId() + ": médico=" + excepcion.getDoctorId()
                    + " " + excepcion.getFechaInicio() + " a " + excepcion.getFechaFin()
                    + " motivo=" + excepcion.getMotivo();
        }
        if (valor instanceof NotificacionDTO notificacion) {
            return "Notificación #" + notificacion.getId() + ": " + notificacion.getTipo()
                    + " [" + notificacion.getEstado() + "] paciente="
                    + notificacion.getPacienteId() + " intentos=" + notificacion.getIntentos();
        }
        if (valor instanceof AntecedenteClinicoDTO antecedente) {
            return "Antecedente #" + antecedente.getId() + ": "
                    + antecedente.getDescripcion() + " (" + antecedente.getFecha() + ")";
        }
        if (valor instanceof FalloIntegracionDTO fallo) {
            return "Fallo #" + fallo.getId() + ": " + fallo.getSistema() + " / "
                    + fallo.getOperacion() + " [" + fallo.getEstado() + "] intentos="
                    + fallo.getIntentos() + " - " + fallo.getDetalle();
        }
        if (valor instanceof ReglaSeguimientoDTO regla) {
            return "Regla #" + regla.getId() + ": " + regla.getPeriodicidad()
                    + " x" + regla.getNumeroSeguimientos() + " desde " + regla.getFechaInicio()
                    + " [" + regla.getEstado() + "] paciente=" + regla.getPacienteId();
        }
        if (valor instanceof SeguimientoDTO seguimiento) {
            return "Seguimiento #" + seguimiento.getId() + ": " + seguimiento.getFechaPrevista()
                    + " [" + seguimiento.getEstado() + "] regla=" + seguimiento.getReglaId()
                    + " orden=" + seguimiento.getNumeroOrden();
        }
        if (valor instanceof InformacionSeguimientoDTO informacion) {
            return "Seguimiento #" + informacion.getSeguimientoId() + ": "
                    + informacion.getTipoPruebaNombre() + " ("
                    + informacion.getFechaPrevista() + ") [" + informacion.getEstado()
                    + "] - " + informacion.getRecomendaciones();
        }
        if (valor instanceof UsuarioDTO usuario) {
            return "Usuario " + usuario.getNombreUsuario() + " (" + usuario.getNombreCompleto()
                    + ") roles=" + String.join(", ", usuario.getRoles())
                    + " activo=" + usuario.isActivo();
        }

        if (valor instanceof RegistroRealizacionDTO registro) {
            return "Realización #" + registro.getId() + ": cita=" + registro.getCitaId()
                    + " solicitud=" + registro.getSolicitudId()
                    + " estado=" + registro.getEstadoCita()
                    + " fecha=" + registro.getFechaHoraRealizacion()
                    + " incidencias=" + registro.getIncidencias().size();
        }
        if (valor instanceof IncidenciaDTO incidencia) {
            return "Incidencia #" + incidencia.getId() + ": cita=" + incidencia.getCitaId()
                    + " prueba=" + incidencia.getSolicitudId()
                    + " paciente=" + incidencia.getPacienteId()
                    + " - " + incidencia.getDescripcion();
        }
        if (valor instanceof IncidenciaPacienteDTO incidencia) {
            return "Incidencia paciente #" + incidencia.getId() + " [" + incidencia.getEstado()
                    + "]: solicitud=" + incidencia.getSolicitudId()
                    + " categor?a=" + incidencia.getCategoria()
                    + " - " + incidencia.getDescripcion();
        }
        if (valor instanceof EncuestaSatisfaccionDTO encuesta) {
            return "Encuesta #" + encuesta.getId() + ": solicitud=" + encuesta.getSolicitudId()
                    + " puntuaci?n=" + encuesta.getPuntuacion()
                    + " comentario=" + encuesta.getComentario();
        }
        return String.valueOf(valor);
    }
}
