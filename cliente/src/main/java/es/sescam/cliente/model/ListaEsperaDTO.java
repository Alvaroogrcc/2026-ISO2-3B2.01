package es.sescam.cliente.model;

import java.time.Instant;

/**
 * Copia de una entrada de la lista de espera para viajar por la API del cliente
 * (CU-15).
 * <p>
 * Identifica al paciente, la solicitud y la cita implicadas, el tipo de prueba,
 * la prioridad clínica, el momento de entrada, el estado y, cuando se produce la
 * asignación, la fecha en que se asignó la cita.
 * </p>
 */
public class ListaEsperaDTO {

    private Long id;
    private Long pacienteId;
    private Long solicitudId;
    private Long citaId;
    private Long tipoPruebaId;
    private String tipoPruebaNombre;
    private PrioridadSolicitud prioridad;
    private Instant fechaEntrada;
    private String estado;
    private Instant fechaAsignacion;

    /**
     * Crea una entrada de lista de espera vacía.
     */
    public ListaEsperaDTO() {
    }

    /**
     * Crea una entrada de lista de espera con todos sus datos.
     *
     * @param id identificador de la entrada
     * @param pacienteId identificador del paciente
     * @param solicitudId identificador de la solicitud de prueba
     * @param citaId identificador de la cita asociada
     * @param tipoPruebaId identificador del tipo de prueba
     * @param tipoPruebaNombre nombre del tipo de prueba
     * @param prioridad prioridad clínica de la espera
     * @param fechaEntrada fecha y hora de entrada en la lista
     * @param estado estado de la entrada
     * @param fechaAsignacion fecha y hora de asignación, o {@code null} si no se ha asignado
     */
    public ListaEsperaDTO(Long id, Long pacienteId, Long solicitudId, Long citaId,
                          Long tipoPruebaId, String tipoPruebaNombre, PrioridadSolicitud prioridad,
                          Instant fechaEntrada, String estado, Instant fechaAsignacion) {
        this.id = id;
        this.pacienteId = pacienteId;
        this.solicitudId = solicitudId;
        this.citaId = citaId;
        this.tipoPruebaId = tipoPruebaId;
        this.tipoPruebaNombre = tipoPruebaNombre;
        this.prioridad = prioridad;
        this.fechaEntrada = fechaEntrada;
        this.estado = estado;
        this.fechaAsignacion = fechaAsignacion;
    }

    /**
     * Devuelve el identificador de la entrada.
     *
     * @return identificador
     */
    public Long getId() {
        return id;
    }

    /**
     * Establece el identificador de la entrada.
     *
     * @param id identificador
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Devuelve el identificador del paciente.
     *
     * @return identificador del paciente
     */
    public Long getPacienteId() {
        return pacienteId;
    }

    /**
     * Establece el identificador del paciente.
     *
     * @param pacienteId identificador del paciente
     */
    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }

    /**
     * Devuelve el identificador de la solicitud de prueba.
     *
     * @return identificador de la solicitud
     */
    public Long getSolicitudId() {
        return solicitudId;
    }

    /**
     * Establece el identificador de la solicitud de prueba.
     *
     * @param solicitudId identificador de la solicitud
     */
    public void setSolicitudId(Long solicitudId) {
        this.solicitudId = solicitudId;
    }

    /**
     * Devuelve el identificador de la cita asociada.
     *
     * @return identificador de la cita
     */
    public Long getCitaId() {
        return citaId;
    }

    /**
     * Establece el identificador de la cita asociada.
     *
     * @param citaId identificador de la cita
     */
    public void setCitaId(Long citaId) {
        this.citaId = citaId;
    }

    /**
     * Devuelve el identificador del tipo de prueba.
     *
     * @return identificador del tipo de prueba
     */
    public Long getTipoPruebaId() {
        return tipoPruebaId;
    }

    /**
     * Establece el identificador del tipo de prueba.
     *
     * @param tipoPruebaId identificador del tipo de prueba
     */
    public void setTipoPruebaId(Long tipoPruebaId) {
        this.tipoPruebaId = tipoPruebaId;
    }

    /**
     * Devuelve el nombre del tipo de prueba.
     *
     * @return nombre del tipo de prueba
     */
    public String getTipoPruebaNombre() {
        return tipoPruebaNombre;
    }

    /**
     * Establece el nombre del tipo de prueba.
     *
     * @param tipoPruebaNombre nombre del tipo de prueba
     */
    public void setTipoPruebaNombre(String tipoPruebaNombre) {
        this.tipoPruebaNombre = tipoPruebaNombre;
    }

    /**
     * Devuelve la prioridad clínica de la espera.
     *
     * @return prioridad clínica
     */
    public PrioridadSolicitud getPrioridad() {
        return prioridad;
    }

    /**
     * Establece la prioridad clínica de la espera.
     *
     * @param prioridad prioridad clínica
     */
    public void setPrioridad(PrioridadSolicitud prioridad) {
        this.prioridad = prioridad;
    }

    /**
     * Devuelve la fecha y hora de entrada en la lista.
     *
     * @return fecha de entrada
     */
    public Instant getFechaEntrada() {
        return fechaEntrada;
    }

    /**
     * Establece la fecha y hora de entrada en la lista.
     *
     * @param fechaEntrada fecha de entrada
     */
    public void setFechaEntrada(Instant fechaEntrada) {
        this.fechaEntrada = fechaEntrada;
    }

    /**
     * Devuelve el estado de la entrada.
     *
     * @return estado
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Establece el estado de la entrada.
     *
     * @param estado estado
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Devuelve la fecha y hora en que se asignó la cita.
     *
     * @return fecha de asignación, o {@code null} si no se ha asignado
     */
    public Instant getFechaAsignacion() {
        return fechaAsignacion;
    }

    /**
     * Establece la fecha y hora en que se asignó la cita.
     *
     * @param fechaAsignacion fecha de asignación
     */
    public void setFechaAsignacion(Instant fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }
}
