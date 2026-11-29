package es.sescam.cliente.model;

import java.time.LocalDate;

/**
 * Copia simplificada de una cita de seguimiento generada (CU-07).
 */
public class SeguimientoDTO {

    private Long id;
    private Long reglaId;
    private Long citaId;
    private Long pacienteId;
    private int numeroOrden;
    private LocalDate fechaPrevista;
    private String estado;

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
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
