package es.sescam.cliente.model;

import java.time.Instant;

/**
 * Entrada del historial de pruebas diagnósticas para viajar por la API del
 * cliente (CU-03).
 */
public class EntradaHistorialPruebaDTO {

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
    public EntradaHistorialPruebaDTO() {
    }

    /**
     * Crea una entrada de historial con todos sus datos.
     *
     * @param solicitudId identificador de la solicitud
     * @param citaId identificador de la cita
     * @param tipoPruebaId identificador del tipo de prueba
     * @param tipoPruebaNombre nombre del tipo de prueba
     * @param modalidad modalidad de la prueba
     * @param fechaSolicitud fecha de la solicitud
     * @param fechaRealizacion fecha de realización
     * @param estado estado de la solicitud
     * @param informeId identificador del informe
     * @param informeResumen resumen del informe
     * @param informeContenido contenido completo del informe
     */
    public EntradaHistorialPruebaDTO(Long solicitudId, Long citaId, Long tipoPruebaId,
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
     * Devuelve el identificador de la solicitud.
     *
     * @return identificador de la solicitud
     */
    public Long getSolicitudId() {
        return solicitudId;
    }

    /**
     * Establece el identificador de la solicitud.
     *
     * @param solicitudId identificador de la solicitud
     */
    public void setSolicitudId(Long solicitudId) {
        this.solicitudId = solicitudId;
    }

    /**
     * Devuelve el identificador de la cita.
     *
     * @return identificador de la cita
     */
    public Long getCitaId() {
        return citaId;
    }

    /**
     * Establece el identificador de la cita.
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
     * Devuelve la fecha de la solicitud.
     *
     * @return fecha de la solicitud
     */
    public Instant getFechaSolicitud() {
        return fechaSolicitud;
    }

    /**
     * Establece la fecha de la solicitud.
     *
     * @param fechaSolicitud fecha de la solicitud
     */
    public void setFechaSolicitud(Instant fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    /**
     * Devuelve la fecha de realización.
     *
     * @return fecha de realización
     */
    public Instant getFechaRealizacion() {
        return fechaRealizacion;
    }

    /**
     * Establece la fecha de realización.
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
     * Devuelve el identificador del informe.
     *
     * @return identificador del informe
     */
    public Long getInformeId() {
        return informeId;
    }

    /**
     * Establece el identificador del informe.
     *
     * @param informeId identificador del informe
     */
    public void setInformeId(Long informeId) {
        this.informeId = informeId;
    }

    /**
     * Devuelve el resumen del informe.
     *
     * @return resumen del informe
     */
    public String getInformeResumen() {
        return informeResumen;
    }

    /**
     * Establece el resumen del informe.
     *
     * @param informeResumen resumen del informe
     */
    public void setInformeResumen(String informeResumen) {
        this.informeResumen = informeResumen;
    }

    /**
     * Devuelve el contenido completo del informe.
     *
     * @return contenido del informe
     */
    public String getInformeContenido() {
        return informeContenido;
    }

    /**
     * Establece el contenido completo del informe.
     *
     * @param informeContenido contenido del informe
     */
    public void setInformeContenido(String informeContenido) {
        this.informeContenido = informeContenido;
    }
}
