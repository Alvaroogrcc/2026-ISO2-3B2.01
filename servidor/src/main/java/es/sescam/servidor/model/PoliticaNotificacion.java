package es.sescam.servidor.model;

/**
 * Política que gobierna el envío automático de notificaciones (CU-02).
 * <p>
 * Define con cuánta antelación se envía el recordatorio de una cita, el canal
 * utilizado y cuántos intentos de entrega se permiten. Es una clase de datos sin
 * lógica de negocio.
 * </p>
 */
public class PoliticaNotificacion {

    private Long id;
    private String nombre;
    private Integer diasAntelacion;
    private CanalNotificacion canal;
    private Integer maxIntentos;
    private Boolean activa;

    /**
     * Crea una política de notificación vacía.
     */
    public PoliticaNotificacion() {
    }

    /**
     * Crea una política de notificación con todos sus datos.
     *
     * @param id identificador de la política
     * @param nombre nombre descriptivo
     * @param diasAntelacion días de antelación con los que se avisa
     * @param canal canal de entrega
     * @param maxIntentos número máximo de intentos de entrega
     * @param activa indica si la política está vigente
     */
    public PoliticaNotificacion(Long id, String nombre, Integer diasAntelacion,
                                CanalNotificacion canal, Integer maxIntentos, Boolean activa) {
        this.id = id;
        this.nombre = nombre;
        this.diasAntelacion = diasAntelacion;
        this.canal = canal;
        this.maxIntentos = maxIntentos;
        this.activa = activa;
    }

    /**
     * Devuelve el identificador de la política.
     *
     * @return identificador
     */
    public Long getId() {
        return id;
    }

    /**
     * Establece el identificador de la política.
     *
     * @param id identificador
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Devuelve el nombre descriptivo de la política.
     *
     * @return nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre descriptivo de la política.
     *
     * @param nombre nombre
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Devuelve los días de antelación con los que se envía el recordatorio.
     *
     * @return días de antelación
     */
    public Integer getDiasAntelacion() {
        return diasAntelacion;
    }

    /**
     * Establece los días de antelación del recordatorio.
     *
     * @param diasAntelacion días de antelación
     */
    public void setDiasAntelacion(Integer diasAntelacion) {
        this.diasAntelacion = diasAntelacion;
    }

    /**
     * Devuelve el canal de entrega configurado.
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
     * Devuelve el número máximo de intentos de entrega.
     *
     * @return máximo de intentos
     */
    public Integer getMaxIntentos() {
        return maxIntentos;
    }

    /**
     * Establece el número máximo de intentos de entrega.
     *
     * @param maxIntentos máximo de intentos
     */
    public void setMaxIntentos(Integer maxIntentos) {
        this.maxIntentos = maxIntentos;
    }

    /**
     * Indica si la política está vigente.
     *
     * @return {@code true} si está activa; {@code false} en caso contrario
     */
    public Boolean getActiva() {
        return activa;
    }

    /**
     * Establece si la política está vigente.
     *
     * @param activa vigencia de la política
     */
    public void setActiva(Boolean activa) {
        this.activa = activa;
    }
}
