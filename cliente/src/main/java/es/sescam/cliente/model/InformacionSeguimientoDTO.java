package es.sescam.cliente.model;

import java.time.LocalDate;

/**
 * Copia simplificada de la información de seguimiento y revisiones (CU-05).
 * <p>
 * Es un DTO sin lógica que viaja entre el cliente y la API. Incluye los datos del
 * seguimiento, el nombre de la prueba y las recomendaciones, preparación y
 * requisitos de seguridad.
 * </p>
 */
public class InformacionSeguimientoDTO {

    private Long seguimientoId;
    private Long reglaId;
    private Long citaId;
    private Long pacienteId;
    private Long tipoPruebaId;
    private String tipoPruebaNombre;
    private int numeroOrden;
    private LocalDate fechaPrevista;
    private EstadoSeguimiento estado;
    private String recomendaciones;
    private String preparacionPrevia;
    private String requisitosSeguridad;

    /**
     * Crea un DTO vacío.
     */
    public InformacionSeguimientoDTO() {
    }

    /**
     * Devuelve el identificador del seguimiento.
     *
     * @return identificador del seguimiento
     */
    public Long getSeguimientoId() {
        return seguimientoId;
    }

    /**
     * Establece el identificador del seguimiento.
     *
     * @param seguimientoId identificador del seguimiento
     */
    public void setSeguimientoId(Long seguimientoId) {
        this.seguimientoId = seguimientoId;
    }

    /**
     * Devuelve el identificador de la regla de seguimiento.
     *
     * @return identificador de la regla
     */
    public Long getReglaId() {
        return reglaId;
    }

    /**
     * Establece el identificador de la regla de seguimiento.
     *
     * @param reglaId identificador de la regla
     */
    public void setReglaId(Long reglaId) {
        this.reglaId = reglaId;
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
     * Devuelve el número de orden dentro de la regla.
     *
     * @return número de orden
     */
    public int getNumeroOrden() {
        return numeroOrden;
    }

    /**
     * Establece el número de orden dentro de la regla.
     *
     * @param numeroOrden número de orden
     */
    public void setNumeroOrden(int numeroOrden) {
        this.numeroOrden = numeroOrden;
    }

    /**
     * Devuelve la fecha prevista del seguimiento.
     *
     * @return fecha prevista
     */
    public LocalDate getFechaPrevista() {
        return fechaPrevista;
    }

    /**
     * Establece la fecha prevista del seguimiento.
     *
     * @param fechaPrevista fecha prevista
     */
    public void setFechaPrevista(LocalDate fechaPrevista) {
        this.fechaPrevista = fechaPrevista;
    }

    /**
     * Devuelve el estado del seguimiento.
     *
     * @return estado del seguimiento
     */
    public EstadoSeguimiento getEstado() {
        return estado;
    }

    /**
     * Establece el estado del seguimiento.
     *
     * @param estado estado del seguimiento
     */
    public void setEstado(EstadoSeguimiento estado) {
        this.estado = estado;
    }

    /**
     * Devuelve las recomendaciones asociadas a la prueba.
     *
     * @return recomendaciones para el paciente
     */
    public String getRecomendaciones() {
        return recomendaciones;
    }

    /**
     * Establece las recomendaciones asociadas a la prueba.
     *
     * @param recomendaciones recomendaciones para el paciente
     */
    public void setRecomendaciones(String recomendaciones) {
        this.recomendaciones = recomendaciones;
    }

    /**
     * Devuelve la preparación previa de la prueba.
     *
     * @return preparación previa
     */
    public String getPreparacionPrevia() {
        return preparacionPrevia;
    }

    /**
     * Establece la preparación previa de la prueba.
     *
     * @param preparacionPrevia preparación previa
     */
    public void setPreparacionPrevia(String preparacionPrevia) {
        this.preparacionPrevia = preparacionPrevia;
    }

    /**
     * Devuelve los requisitos de seguridad de la prueba.
     *
     * @return requisitos de seguridad
     */
    public String getRequisitosSeguridad() {
        return requisitosSeguridad;
    }

    /**
     * Establece los requisitos de seguridad de la prueba.
     *
     * @param requisitosSeguridad requisitos de seguridad
     */
    public void setRequisitosSeguridad(String requisitosSeguridad) {
        this.requisitosSeguridad = requisitosSeguridad;
    }
}
