package es.sescam.servidor.model;

import java.time.Instant;

/**
 * Entrada del historial de pruebas diagnósticas de un paciente (CU-03).
 * <p>
 * Resume una solicitud ya realizada o informada, su fecha de realización, la
 * cita asociada y el informe clínico cuando está disponible. Es un modelo de
 * lectura sin lógica de negocio: se construye en el servicio a partir de los
 * repositorios.
 * </p>
 */
public class EntradaHistorialPrueba {

    private Long solicitudId;
    private Long citaId;
    private Long tipoPruebaId;
    private String tipoPruebaNombre;
    private String modalidad;
    private Instant fechaSolicitud;
    private Instant fechaRealizacion;
    private EstadoSolicitud estado;
    private Long informeId;
    private String informeResumen;
    private String informeContenido;

    /**
     * Crea una entrada de historial vacía.
     */
    public EntradaHistorialPrueba() {
    }

    /**
     * Crea una entrada de historial con todos sus datos.
     *
     * @param solicitudId identificador de la solicitud de prueba
     * @param citaId identificador de la cita de realización, o {@code null}
     * @param tipoPruebaId identificador del tipo de prueba
     * @param tipoPruebaNombre nombre del tipo de prueba
     * @param modalidad modalidad de la prueba
     * @param fechaSolicitud fecha en la que se prescribió la prueba
     * @param fechaRealizacion fecha y hora de realización, o {@code null}
     * @param estado estado de la solicitud
     * @param informeId identificador del informe, o {@code null}
     * @param informeResumen resumen del informe, o {@code null}
     * @param informeContenido contenido completo del informe, o {@code null}
     */
    public EntradaHistorialPrueba(Long solicitudId, Long citaId, Long tipoPruebaId,
                                  String tipoPruebaNombre, String modalidad,
                                  Instant fechaSolicitud, Instant fechaRealizacion,
                                  EstadoSolicitud estado, Long informeId,
                                  String informeResumen, String informeContenido) {
        this.solicitudId = solicitudId;
        this.citaId = citaId;
        this.tipoPruebaId = tipoPruebaId;
        this.tipoPruebaNombre = tipoPruebaNombre;
        this.modalidad = modalidad;
        this.fechaSolicitud = fechaSolicitud;
        this.fechaRealizacion = fechaRealizacion;
        this.estado = estado;
        this.informeId = informeId;
        this.informeResumen = informeResumen;
        this.informeContenido = informeContenido;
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
     * Devuelve el identificador de la cita de realización.
     *
     * @return identificador de la cita, o {@code null}
     */
    public Long getCitaId() {
        return citaId;
    }

    /**
     * Establece el identificador de la cita de realización.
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
     * Devuelve la modalidad de la prueba.
     *
     * @return modalidad de la prueba
     */
    public String getModalidad() {
        return modalidad;
    }

    /**
     * Establece la modalidad de la prueba.
     *
     * @param modalidad modalidad de la prueba
     */
    public void setModalidad(String modalidad) {
        this.modalidad = modalidad;
    }

    /**
     * Devuelve la fecha de prescripción de la prueba.
     *
     * @return fecha de la solicitud
     */
    public Instant getFechaSolicitud() {
        return fechaSolicitud;
    }

    /**
     * Establece la fecha de prescripción de la prueba.
     *
     * @param fechaSolicitud fecha de la solicitud
     */
    public void setFechaSolicitud(Instant fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    /**
     * Devuelve la fecha y hora de realización de la prueba.
     *
     * @return fecha de realización, o {@code null} si no consta
     */
    public Instant getFechaRealizacion() {
        return fechaRealizacion;
    }

    /**
     * Establece la fecha y hora de realización de la prueba.
     *
     * @param fechaRealizacion fecha de realización
     */
    public void setFechaRealizacion(Instant fechaRealizacion) {
        this.fechaRealizacion = fechaRealizacion;
    }

    /**
     * Devuelve el estado de la solicitud.
     *
     * @return estado de la solicitud
     */
    public EstadoSolicitud getEstado() {
        return estado;
    }

    /**
     * Establece el estado de la solicitud.
     *
     * @param estado estado de la solicitud
     */
    public void setEstado(EstadoSolicitud estado) {
        this.estado = estado;
    }

    /**
     * Devuelve el identificador del informe clínico.
     *
     * @return identificador del informe, o {@code null}
     */
    public Long getInformeId() {
        return informeId;
    }

    /**
     * Establece el identificador del informe clínico.
     *
     * @param informeId identificador del informe
     */
    public void setInformeId(Long informeId) {
        this.informeId = informeId;
    }

    /**
     * Devuelve el resumen del informe clínico.
     *
     * @return resumen del informe, o {@code null}
     */
    public String getInformeResumen() {
        return informeResumen;
    }

    /**
     * Establece el resumen del informe clínico.
     *
     * @param informeResumen resumen del informe
     */
    public void setInformeResumen(String informeResumen) {
        this.informeResumen = informeResumen;
    }

    /**
     * Devuelve el contenido completo del informe clínico.
     *
     * @return contenido del informe, o {@code null}
     */
    public String getInformeContenido() {
        return informeContenido;
    }

    /**
     * Establece el contenido completo del informe clínico.
     *
     * @param informeContenido contenido del informe
     */
    public void setInformeContenido(String informeContenido) {
        this.informeContenido = informeContenido;
    }
}
