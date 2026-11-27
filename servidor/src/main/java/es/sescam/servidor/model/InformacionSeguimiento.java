package es.sescam.servidor.model;

import java.time.LocalDate;

/**
 * Información de lectura de una prueba de seguimiento y sus revisiones (CU-05).
 * <p>
 * Es un modelo de solo lectura sin lógica de negocio: agrupa los datos del
 * seguimiento con el nombre de la prueba y las recomendaciones asociadas. Se
 * construye en el servicio a partir de los repositorios, por lo que refleja
 * siempre el estado actual del seguimiento y de su regla.
 * </p>
 */
public class InformacionSeguimiento {

    private final Long seguimientoId;
    private final Long reglaId;
    private final Long citaId;
    private final Long pacienteId;
    private final Long tipoPruebaId;
    private final String tipoPruebaNombre;
    private final int numeroOrden;
    private final LocalDate fechaPrevista;
    private final EstadoSeguimiento estado;
    private final String recomendaciones;
    private final String preparacionPrevia;
    private final String requisitosSeguridad;

    /**
     * Crea la información de seguimiento de una prueba.
     *
     * @param seguimientoId identificador del seguimiento
     * @param reglaId identificador de la regla que generó el seguimiento
     * @param citaId identificador de la cita asociada
     * @param pacienteId identificador del paciente
     * @param tipoPruebaId identificador del tipo de prueba
     * @param tipoPruebaNombre nombre del tipo de prueba
     * @param numeroOrden número de orden dentro de la regla
     * @param fechaPrevista fecha prevista del seguimiento
     * @param estado estado actual del seguimiento
     * @param recomendaciones recomendaciones para el paciente
     * @param preparacionPrevia preparación previa indicada por el catálogo
     * @param requisitosSeguridad requisitos de seguridad indicados por el catálogo
     */
    public InformacionSeguimiento(Long seguimientoId, Long reglaId, Long citaId,
            Long pacienteId, Long tipoPruebaId, String tipoPruebaNombre, int numeroOrden,
            LocalDate fechaPrevista, EstadoSeguimiento estado, String recomendaciones,
            String preparacionPrevia, String requisitosSeguridad) {
        this.seguimientoId = seguimientoId;
        this.reglaId = reglaId;
        this.citaId = citaId;
        this.pacienteId = pacienteId;
        this.tipoPruebaId = tipoPruebaId;
        this.tipoPruebaNombre = tipoPruebaNombre;
        this.numeroOrden = numeroOrden;
        this.fechaPrevista = fechaPrevista;
        this.estado = estado;
        this.recomendaciones = recomendaciones;
        this.preparacionPrevia = preparacionPrevia;
        this.requisitosSeguridad = requisitosSeguridad;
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
     * Devuelve el identificador de la regla de seguimiento.
     *
     * @return identificador de la regla
     */
    public Long getReglaId() {
        return reglaId;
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
     * Devuelve el identificador del paciente.
     *
     * @return identificador del paciente
     */
    public Long getPacienteId() {
        return pacienteId;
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
     * Devuelve el nombre del tipo de prueba.
     *
     * @return nombre del tipo de prueba
     */
    public String getTipoPruebaNombre() {
        return tipoPruebaNombre;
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
     * Devuelve la fecha prevista del seguimiento.
     *
     * @return fecha prevista
     */
    public LocalDate getFechaPrevista() {
        return fechaPrevista;
    }

    /**
     * Devuelve el estado actual del seguimiento.
     *
     * @return estado del seguimiento
     */
    public EstadoSeguimiento getEstado() {
        return estado;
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
     * Devuelve la preparación previa indicada por el catálogo.
     *
     * @return preparación previa, o {@code null} si el catálogo no la define
     */
    public String getPreparacionPrevia() {
        return preparacionPrevia;
    }

    /**
     * Devuelve los requisitos de seguridad indicados por el catálogo.
     *
     * @return requisitos de seguridad, o {@code null} si el catálogo no los define
     */
    public String getRequisitosSeguridad() {
        return requisitosSeguridad;
    }
}
