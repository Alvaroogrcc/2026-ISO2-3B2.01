package es.sescam.servidor.model;

import java.time.LocalDate;

/**
 * Necesidad de cita futura generada automáticamente por una regla de seguimiento
 * (CU-07). Es una clase de datos sin lógica de negocio.
 */
public class Seguimiento {

    private Long id;
    private Long reglaId;
    private Long citaId;
    private Long pacienteId;
    private int numeroOrden;
    private LocalDate fechaPrevista;
    private EstadoSeguimiento estado;

    public Seguimiento() {
    }

    public Seguimiento(Long id, Long reglaId, Long citaId, Long pacienteId, int numeroOrden,
            LocalDate fechaPrevista, EstadoSeguimiento estado) {
        this.id = id;
        this.reglaId = reglaId;
        this.citaId = citaId;
        this.pacienteId = pacienteId;
        this.numeroOrden = numeroOrden;
        this.fechaPrevista = fechaPrevista;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getReglaId() { return reglaId; }
    public void setReglaId(Long reglaId) { this.reglaId = reglaId; }
    public Long getCitaId() { return citaId; }
    public void setCitaId(Long citaId) { this.citaId = citaId; }
    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }
    public int getNumeroOrden() { return numeroOrden; }
    public void setNumeroOrden(int numeroOrden) { this.numeroOrden = numeroOrden; }
    public LocalDate getFechaPrevista() { return fechaPrevista; }
    public void setFechaPrevista(LocalDate fechaPrevista) { this.fechaPrevista = fechaPrevista; }
    public EstadoSeguimiento getEstado() { return estado; }
    public void setEstado(EstadoSeguimiento estado) { this.estado = estado; }
}
