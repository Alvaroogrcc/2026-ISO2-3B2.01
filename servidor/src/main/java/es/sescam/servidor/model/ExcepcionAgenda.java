package es.sescam.servidor.model;

import java.time.LocalDate;

/**
 * Bloqueo excepcional de la agenda de un médico (CU-14).
 * <p>
 * Representa vacaciones, ausencias u otras indisponibilidades que anulan la
 * disponibilidad para citación durante un rango de fechas. Es un modelo de
 * datos sin lógica de negocio.
 * </p>
 */
public class ExcepcionAgenda {

    private Long id;
    private Long doctorId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String motivo;

    /**
     * Crea una excepción vacía.
     */
    public ExcepcionAgenda() {
    }

    /**
     * Crea una excepción de agenda con todos sus datos.
     *
     * @param id identificador de la excepción
     * @param doctorId identificador del médico afectado
     * @param fechaInicio primer día bloqueado
     * @param fechaFin último día bloqueado
     * @param motivo causa del bloqueo (vacaciones, ausencia, etc.)
     */
    public ExcepcionAgenda(Long id, Long doctorId, LocalDate fechaInicio, LocalDate fechaFin,
                           String motivo) {
        this.id = id;
        this.doctorId = doctorId;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.motivo = motivo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
