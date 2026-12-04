package es.sescam.cliente.model;

import java.time.LocalDate;

/**
 * Copia de un bloqueo excepcional de agenda que viaja por la API (CU-14).
 */
public class ExcepcionAgendaDTO {

    private Long id;
    private Long doctorId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String motivo;

    /**
     * Crea una excepción vacía.
     */
    public ExcepcionAgendaDTO() {
    }

    /**
     * Crea una excepción con todos sus datos.
     *
     * @param id identificador de la excepción
     * @param doctorId identificador del médico afectado
     * @param fechaInicio primer día bloqueado
     * @param fechaFin último día bloqueado
     * @param motivo causa del bloqueo
     */
    public ExcepcionAgendaDTO(Long id, Long doctorId, LocalDate fechaInicio, LocalDate fechaFin,
                              String motivo) {
        this.id = id;
        this.doctorId = doctorId;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.motivo = motivo;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Long getDoctorId() { return doctorId; }

    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public LocalDate getFechaInicio() { return fechaInicio; }

    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }

    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public String getMotivo() { return motivo; }

    public void setMotivo(String motivo) { this.motivo = motivo; }
}
