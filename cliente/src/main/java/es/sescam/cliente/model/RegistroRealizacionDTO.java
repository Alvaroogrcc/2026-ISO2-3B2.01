package es.sescam.cliente.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Copia del registro de la realización efectiva de una prueba (CU-10) para
 * viajar por la API del cliente.
 * <p>
 * Incluye la fecha y hora de realización asignadas por el servidor, el estado de
 * la cita tras el registro y las incidencias documentadas, que no son nulas.
 * </p>
 */
public class RegistroRealizacionDTO {

    private Long id;
    private Long citaId;
    private Long solicitudId;
    private Long pacienteId;
    private String estadoCita;
    private Instant fechaHoraRealizacion;
    private List<IncidenciaDTO> incidencias = new ArrayList<>();

    /**
     * Crea un registro de realización vacío.
     */
    public RegistroRealizacionDTO() {
    }

    /**
     * Crea un registro de realización con todos sus datos.
     *
     * @param id identificador del registro
     * @param citaId identificador de la cita realizada
     * @param solicitudId identificador de la solicitud de prueba
     * @param pacienteId identificador del paciente
     * @param estadoCita estado de la cita tras la realización
     * @param fechaHoraRealizacion fecha y hora de la realización
     * @param incidencias incidencias documentadas
     */
    public RegistroRealizacionDTO(Long id, Long citaId, Long solicitudId, Long pacienteId,
                                  String estadoCita, Instant fechaHoraRealizacion,
                                  List<IncidenciaDTO> incidencias) {
        this.id = id;
        this.citaId = citaId;
        this.solicitudId = solicitudId;
        this.pacienteId = pacienteId;
        this.estadoCita = estadoCita;
        this.fechaHoraRealizacion = fechaHoraRealizacion;
        setIncidencias(incidencias);
    }

    /** @return identificador del registro */
    public Long getId() {
        return id;
    }

    /** @param id identificador del registro */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return identificador de la cita realizada */
    public Long getCitaId() {
        return citaId;
    }

    /** @param citaId identificador de la cita realizada */
    public void setCitaId(Long citaId) {
        this.citaId = citaId;
    }

    /** @return identificador de la solicitud de prueba */
    public Long getSolicitudId() {
        return solicitudId;
    }

    /** @param solicitudId identificador de la solicitud de prueba */
    public void setSolicitudId(Long solicitudId) {
        this.solicitudId = solicitudId;
    }

    /** @return identificador del paciente */
    public Long getPacienteId() {
        return pacienteId;
    }

    /** @param pacienteId identificador del paciente */
    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }

    /** @return estado de la cita tras la realización */
    public String getEstadoCita() {
        return estadoCita;
    }

    /** @param estadoCita estado de la cita tras la realización */
    public void setEstadoCita(String estadoCita) {
        this.estadoCita = estadoCita;
    }

    /** @return fecha y hora de la realización */
    public Instant getFechaHoraRealizacion() {
        return fechaHoraRealizacion;
    }

    /** @param fechaHoraRealizacion fecha y hora de la realización */
    public void setFechaHoraRealizacion(Instant fechaHoraRealizacion) {
        this.fechaHoraRealizacion = fechaHoraRealizacion;
    }

    /** @return incidencias documentadas; nunca nulo */
    public List<IncidenciaDTO> getIncidencias() {
        return incidencias;
    }

    /**
     * Establece las incidencias documentadas.
     *
     * @param incidencias incidencias, o {@code null} para dejar la lista vacía
     */
    public void setIncidencias(List<IncidenciaDTO> incidencias) {
        this.incidencias = incidencias == null ? new ArrayList<>() : new ArrayList<>(incidencias);
    }
}
