package es.sescam.cliente.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Copia de una agenda médica que viaja por la API (CU-14).
 */
public class AgendaMedicaDTO {

    private Long id;
    private Long doctorId;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Integer capacidad;
    private Boolean activa;

    /**
     * Crea una agenda vacía.
     */
    public AgendaMedicaDTO() {
    }

    /**
     * Crea una agenda con todos sus datos.
     *
     * @param id identificador de la agenda
     * @param doctorId identificador del médico titular
     * @param fecha día de la agenda
     * @param horaInicio inicio de la franja
     * @param horaFin fin de la franja
     * @param capacidad número máximo de citas de la franja
     * @param activa indica si la agenda está disponible para citación
     */
    public AgendaMedicaDTO(Long id, Long doctorId, LocalDate fecha, LocalTime horaInicio,
                           LocalTime horaFin, Integer capacidad, Boolean activa) {
        this.id = id;
        this.doctorId = doctorId;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.capacidad = capacidad;
        this.activa = activa;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Long getDoctorId() { return doctorId; }

    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public LocalDate getFecha() { return fecha; }

    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public LocalTime getHoraInicio() { return horaInicio; }

    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalTime getHoraFin() { return horaFin; }

    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }

    public Integer getCapacidad() { return capacidad; }

    public void setCapacidad(Integer capacidad) { this.capacidad = capacidad; }

    public Boolean getActiva() { return activa; }

    public void setActiva(Boolean activa) { this.activa = activa; }
}
