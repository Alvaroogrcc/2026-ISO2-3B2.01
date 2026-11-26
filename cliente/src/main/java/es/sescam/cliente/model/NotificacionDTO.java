package es.sescam.cliente.model;

import java.time.Instant;

/**
 * Copia de una notificación para viajar por la API del cliente (CU-02).
 * <p>
 * Incluye el paciente mediante su identificador, el motivo, el canal, el estado
 * de entrega, el número de intentos y la referencia a la cita, solicitud o
 * informe de origen, de modo que el cliente no necesita acceder al modelo del
 * servidor.
 * </p>
 */
public class NotificacionDTO {

    private Long id;
    private Long pacienteId;
    private TipoNotificacion tipo;
    private CanalNotificacion canal;
    private String destinatario;
    private String asunto;
    private String mensaje;
    private Instant fechaCreacion;
    private Instant fechaEnvio;
    private EstadoNotificacion estado;
    private int intentos;
    private Long referenciaId;
    private String error;

    /**
     * Crea una notificación vacía.
     */
    public NotificacionDTO() {
    }

    /**
     * Crea una notificación con todos sus datos.
     *
     * @param id identificador de la notificación
     * @param pacienteId identificador del paciente destinatario
     * @param tipo motivo de la notificación
     * @param canal canal de entrega
     * @param destinatario dirección o número de destino
     * @param asunto asunto de la notificación
     * @param mensaje cuerpo de la notificación
     * @param fechaCreacion fecha y hora de creación
     * @param fechaEnvio fecha y hora del último envío correcto
     * @param estado estado de entrega
     * @param intentos número de intentos realizados
     * @param referenciaId identificador de la cita, solicitud o informe de origen
     * @param error descripción del último error de entrega, o {@code null}
     */
    public NotificacionDTO(Long id, Long pacienteId, TipoNotificacion tipo,
                           CanalNotificacion canal, String destinatario, String asunto,
                           String mensaje, Instant fechaCreacion, Instant fechaEnvio,
                           EstadoNotificacion estado, int intentos, Long referenciaId,
                           String error) {
        this.id = id;
        this.pacienteId = pacienteId;
        this.tipo = tipo;
        this.canal = canal;
        this.destinatario = destinatario;
        this.asunto = asunto;
        this.mensaje = mensaje;
        this.fechaCreacion = fechaCreacion;
        this.fechaEnvio = fechaEnvio;
        this.estado = estado;
        this.intentos = intentos;
        this.referenciaId = referenciaId;
        this.error = error;
    }

    /**
     * Devuelve el identificador de la notificación.
     *
     * @return identificador
     */
    public Long getId() {
        return id;
    }

    /**
     * Establece el identificador de la notificación.
     *
     * @param id identificador
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Devuelve el identificador del paciente destinatario.
     *
     * @return identificador del paciente
     */
    public Long getPacienteId() {
        return pacienteId;
    }

    /**
     * Establece el identificador del paciente destinatario.
     *
     * @param pacienteId identificador del paciente
     */
    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }

    /**
     * Devuelve el motivo de la notificación.
     *
     * @return tipo de notificación
     */
    public TipoNotificacion getTipo() {
        return tipo;
    }

    /**
     * Establece el motivo de la notificación.
     *
     * @param tipo tipo de notificación
     */
    public void setTipo(TipoNotificacion tipo) {
        this.tipo = tipo;
    }

    /**
     * Devuelve el canal de entrega.
     *
     * @return canal de entrega
     */
    public CanalNotificacion getCanal() {
        return canal;
    }

    /**
     * Establece el canal de entrega.
     *
     * @param canal canal de entrega
     */
    public void setCanal(CanalNotificacion canal) {
        this.canal = canal;
    }

    /**
     * Devuelve la dirección o número de destino.
     *
     * @return destinatario
     */
    public String getDestinatario() {
        return destinatario;
    }

    /**
     * Establece la dirección o número de destino.
     *
     * @param destinatario destinatario
     */
    public void setDestinatario(String destinatario) {
        this.destinatario = destinatario;
    }

    /**
     * Devuelve el asunto de la notificación.
     *
     * @return asunto
     */
    public String getAsunto() {
        return asunto;
    }

    /**
     * Establece el asunto de la notificación.
     *
     * @param asunto asunto
     */
    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    /**
     * Devuelve el cuerpo de la notificación.
     *
     * @return mensaje
     */
    public String getMensaje() {
        return mensaje;
    }

    /**
     * Establece el cuerpo de la notificación.
     *
     * @param mensaje mensaje
     */
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    /**
     * Devuelve la fecha y hora de creación.
     *
     * @return fecha de creación
     */
    public Instant getFechaCreacion() {
        return fechaCreacion;
    }

    /**
     * Establece la fecha y hora de creación.
     *
     * @param fechaCreacion fecha de creación
     */
    public void setFechaCreacion(Instant fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    /**
     * Devuelve la fecha y hora del último envío correcto.
     *
     * @return fecha de envío, o {@code null} si no se ha enviado
     */
    public Instant getFechaEnvio() {
        return fechaEnvio;
    }

    /**
     * Establece la fecha y hora del último envío correcto.
     *
     * @param fechaEnvio fecha de envío
     */
    public void setFechaEnvio(Instant fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    /**
     * Devuelve el estado de entrega.
     *
     * @return estado de entrega
     */
    public EstadoNotificacion getEstado() {
        return estado;
    }

    /**
     * Establece el estado de entrega.
     *
     * @param estado estado de entrega
     */
    public void setEstado(EstadoNotificacion estado) {
        this.estado = estado;
    }

    /**
     * Devuelve el número de intentos realizados.
     *
     * @return número de intentos
     */
    public int getIntentos() {
        return intentos;
    }

    /**
     * Establece el número de intentos realizados.
     *
     * @param intentos número de intentos
     */
    public void setIntentos(int intentos) {
        this.intentos = intentos;
    }

    /**
     * Devuelve el identificador de la cita, solicitud o informe de origen.
     *
     * @return identificador de referencia
     */
    public Long getReferenciaId() {
        return referenciaId;
    }

    /**
     * Establece el identificador de la cita, solicitud o informe de origen.
     *
     * @param referenciaId identificador de referencia
     */
    public void setReferenciaId(Long referenciaId) {
        this.referenciaId = referenciaId;
    }

    /**
     * Devuelve la descripción del último error de entrega.
     *
     * @return error de entrega, o {@code null} si no se ha producido
     */
    public String getError() {
        return error;
    }

    /**
     * Establece la descripción del último error de entrega.
     *
     * @param error error de entrega
     */
    public void setError(String error) {
        this.error = error;
    }
}
