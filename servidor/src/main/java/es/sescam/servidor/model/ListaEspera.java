package es.sescam.servidor.model;

import java.time.Instant;

/**
 * Entrada de la lista de espera de una prueba diagnóstica (CU-15).
 * <p>
 * Relaciona una solicitud de prueba con el paciente que espera su citación y
 * conserva la prioridad clínica, el momento de entrada, el estado y, cuando se
 * produce la asignación, la fecha y la cita resultante. Es una clase de datos sin
 * lógica de negocio: las transiciones de estado se validan en el servicio.
 * </p>
 */
public class ListaEspera {

    private Long id;
    private Paciente paciente;
    private SolicitudPrueba solicitud;
    private TipoPrueba tipoPrueba;
    private Prioridad prioridad;
    private Instant fechaEntrada;
    private EstadoListaEspera estado;
    private Instant fechaAsignacion;
    private Long citaId;

    /**
     * Crea una entrada de lista de espera vacía.
     */
    public ListaEspera() {
    }

    /**
     * Crea una entrada de lista de espera con todos sus datos.
     *
     * @param id identificador interno de la entrada
     * @param paciente paciente que espera la prueba
     * @param solicitud solicitud de prueba asociada
     * @param tipoPrueba tipo de prueba que se espera
     * @param prioridad prioridad clínica de la espera
     * @param fechaEntrada fecha y hora de entrada en la lista
     * @param estado estado de la entrada
     * @param fechaAsignacion fecha y hora de la asignación, o {@code null} si no se ha asignado
     * @param citaId identificador de la cita asociada, o {@code null} si no existe
     */
    public ListaEspera(Long id, Paciente paciente, SolicitudPrueba solicitud, TipoPrueba tipoPrueba,
                       Prioridad prioridad, Instant fechaEntrada, EstadoListaEspera estado,
                       Instant fechaAsignacion, Long citaId) {
        this.id = id;
        this.paciente = paciente;
        this.solicitud = solicitud;
        this.tipoPrueba = tipoPrueba;
        this.prioridad = prioridad;
        this.fechaEntrada = fechaEntrada;
        this.estado = estado;
        this.fechaAsignacion = fechaAsignacion;
        this.citaId = citaId;
    }

    /**
     * Devuelve el identificador interno de la entrada.
     *
     * @return identificador interno
     */
    public Long getId() {
        return id;
    }

    /**
     * Establece el identificador interno de la entrada.
     *
     * @param id identificador interno
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Devuelve el paciente que espera la prueba.
     *
     * @return paciente de la entrada
     */
    public Paciente getPaciente() {
        return paciente;
    }

    /**
     * Establece el paciente que espera la prueba.
     *
     * @param paciente paciente de la entrada
     */
    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    /**
     * Devuelve la solicitud de prueba asociada.
     *
     * @return solicitud de prueba
     */
    public SolicitudPrueba getSolicitud() {
        return solicitud;
    }

    /**
     * Establece la solicitud de prueba asociada.
     *
     * @param solicitud solicitud de prueba
     */
    public void setSolicitud(SolicitudPrueba solicitud) {
        this.solicitud = solicitud;
    }

    /**
     * Devuelve el tipo de prueba que se espera.
     *
     * @return tipo de prueba
     */
    public TipoPrueba getTipoPrueba() {
        return tipoPrueba;
    }

    /**
     * Establece el tipo de prueba que se espera.
     *
     * @param tipoPrueba tipo de prueba
     */
    public void setTipoPrueba(TipoPrueba tipoPrueba) {
        this.tipoPrueba = tipoPrueba;
    }

    /**
     * Devuelve la prioridad clínica de la espera.
     *
     * @return prioridad clínica
     */
    public Prioridad getPrioridad() {
        return prioridad;
    }

    /**
     * Establece la prioridad clínica de la espera.
     *
     * @param prioridad prioridad clínica
     */
    public void setPrioridad(Prioridad prioridad) {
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
     * @return estado de la entrada
     */
    public EstadoListaEspera getEstado() {
        return estado;
    }

    /**
     * Establece el estado de la entrada.
     *
     * @param estado estado de la entrada
     */
    public void setEstado(EstadoListaEspera estado) {
        this.estado = estado;
    }

    /**
     * Devuelve la fecha y hora en que se asignó la cita.
     *
     * @return fecha de asignación, o {@code null} si todavía no se ha asignado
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

    /**
     * Devuelve el identificador de la cita asociada.
     *
     * @return identificador de la cita, o {@code null} si no existe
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
}
