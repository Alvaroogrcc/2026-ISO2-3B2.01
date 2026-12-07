package es.sescam.servidor.integracion;

import java.time.Instant;
import java.util.Objects;

/**
 * Fallo registrado durante una integración hospitalaria (CU-20).
 * <p>
 * Conserva el sistema y la operación afectados, el detalle técnico sin datos
 * clínicos, el usuario que la solicitó, la fecha y el número de intentos. El
 * estado permite saber si el fallo está pendiente de reintento, si se ha
 * resuelto o si ha agotado la política de reintentos.
 * </p>
 */
public class FalloIntegracion {

    private Long id;
    private final SistemaHospitalario sistema;
    private final String operacion;
    private final TipoMensajeIntegracion tipoMensaje;
    private final String detalle;
    private final Instant fechaHora;
    private final String usuarioId;
    private int intentos;
    private EstadoIntegracion estado;

    /**
     * Crea un fallo de integración.
     *
     * @param id identificador asignado por el repositorio; {@code null} antes de guardarlo
     * @param sistema sistema hospitalario afectado
     * @param operacion operación que falló
     * @param tipoMensaje formato del mensaje; puede ser {@code null} si no aplica
     * @param detalle descripción técnica sin datos clínicos
     * @param fechaHora fecha y hora del fallo
     * @param usuarioId usuario que solicitó la operación
     * @param intentos número de intentos realizados
     * @param estado estado del fallo
     */
    public FalloIntegracion(Long id, SistemaHospitalario sistema, String operacion,
                            TipoMensajeIntegracion tipoMensaje, String detalle, Instant fechaHora,
                            String usuarioId, int intentos, EstadoIntegracion estado) {
        this.id = id;
        this.sistema = Objects.requireNonNull(sistema, "sistema");
        this.operacion = Objects.requireNonNull(operacion, "operacion");
        this.tipoMensaje = tipoMensaje;
        this.detalle = detalle == null ? "" : detalle;
        this.fechaHora = Objects.requireNonNull(fechaHora, "fechaHora");
        this.usuarioId = usuarioId == null ? "anonimo" : usuarioId;
        this.intentos = intentos;
        this.estado = Objects.requireNonNull(estado, "estado");
    }

    /**
     * Devuelve el identificador del fallo.
     *
     * @return identificador o {@code null} si aún no se ha guardado
     */
    public Long getId() {
        return id;
    }

    /**
     * Establece el identificador del fallo.
     *
     * @param id identificador asignado por el repositorio
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Devuelve el sistema afectado.
     *
     * @return sistema hospitalario
     */
    public SistemaHospitalario getSistema() {
        return sistema;
    }

    /**
     * Devuelve la operación que falló.
     *
     * @return nombre de la operación
     */
    public String getOperacion() {
        return operacion;
    }

    /**
     * Devuelve el formato del mensaje implicado.
     *
     * @return tipo de mensaje, o {@code null} si no aplica
     */
    public TipoMensajeIntegracion getTipoMensaje() {
        return tipoMensaje;
    }

    /**
     * Devuelve el detalle técnico del fallo.
     *
     * @return detalle sin datos clínicos
     */
    public String getDetalle() {
        return detalle;
    }

    /**
     * Devuelve la fecha y hora del fallo.
     *
     * @return fecha del fallo
     */
    public Instant getFechaHora() {
        return fechaHora;
    }

    /**
     * Devuelve el usuario que solicitó la operación.
     *
     * @return identificador del usuario
     */
    public String getUsuarioId() {
        return usuarioId;
    }

    /**
     * Devuelve el número de intentos realizados.
     *
     * @return intentos realizados
     */
    public int getIntentos() {
        return intentos;
    }

    /**
     * Incrementa el número de intentos realizados.
     */
    public void incrementarIntento() {
        intentos++;
    }

    /**
     * Devuelve el estado del fallo.
     *
     * @return estado actual
     */
    public EstadoIntegracion getEstado() {
        return estado;
    }

    /**
     * Actualiza el estado del fallo.
     *
     * @param estado nuevo estado
     */
    public void setEstado(EstadoIntegracion estado) {
        this.estado = Objects.requireNonNull(estado, "estado");
    }
}
