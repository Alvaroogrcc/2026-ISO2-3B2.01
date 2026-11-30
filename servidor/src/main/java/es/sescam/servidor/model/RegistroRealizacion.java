package es.sescam.servidor.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Registro de la realización efectiva de una prueba (CU-10).
 * <p>
 * Conserva la fecha y hora de realización, la cita y la solicitud de prueba a
 * las que pertenece y las incidencias documentadas durante el procedimiento.
 * El estado de la cita se actualiza por separado en el servicio, sin alterar
 * el modelo {@link Cita} existente (D-003).
 * </p>
 */
public class RegistroRealizacion {

    private Long id;
    private Long citaId;
    private Long solicitudId;
    private Long pacienteId;
    private String estadoCita;
    private Instant fechaHoraRealizacion;
    private List<Incidencia> incidencias = new ArrayList<>();

    /**
     * Crea un registro de realización vacío.
     */
    public RegistroRealizacion() {
    }

    /**
     * Crea un registro de realización con sus datos.
     *
     * @param id identificador interno del registro
     * @param citaId identificador de la cita realizada
     * @param solicitudId identificador de la solicitud de prueba realizada
     * @param pacienteId identificador del paciente
     * @param estadoCita estado de la cita tras la realización
     * @param fechaHoraRealizacion fecha y hora de la realización
     * @param incidencias incidencias documentadas durante el procedimiento
     */
    public RegistroRealizacion(Long id, Long citaId, Long solicitudId, Long pacienteId,
                               String estadoCita, Instant fechaHoraRealizacion,
                               List<Incidencia> incidencias) {
        this.id = id;
        this.citaId = citaId;
        this.solicitudId = solicitudId;
        this.pacienteId = pacienteId;
        this.estadoCita = estadoCita;
        this.fechaHoraRealizacion = fechaHoraRealizacion;
        this.incidencias = incidencias == null ? new ArrayList<>() : new ArrayList<>(incidencias);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCitaId() {
        return citaId;
    }

    public void setCitaId(Long citaId) {
        this.citaId = citaId;
    }

    public Long getSolicitudId() {
        return solicitudId;
    }

    public void setSolicitudId(Long solicitudId) {
        this.solicitudId = solicitudId;
    }

    public Long getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }

    public String getEstadoCita() {
        return estadoCita;
    }

    public void setEstadoCita(String estadoCita) {
        this.estadoCita = estadoCita;
    }

    public Instant getFechaHoraRealizacion() {
        return fechaHoraRealizacion;
    }

    public void setFechaHoraRealizacion(Instant fechaHoraRealizacion) {
        this.fechaHoraRealizacion = fechaHoraRealizacion;
    }

    public List<Incidencia> getIncidencias() {
        return incidencias;
    }

    public void setIncidencias(List<Incidencia> incidencias) {
        this.incidencias = incidencias == null ? new ArrayList<>() : new ArrayList<>(incidencias);
    }
}
