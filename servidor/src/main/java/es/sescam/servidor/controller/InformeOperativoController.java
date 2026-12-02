package es.sescam.servidor.controller;

import java.time.LocalDate;

import es.sescam.servidor.model.InformeOperativo;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de entrada de los informes operativos (CU-16).
 * <p>
 * La puerta de entrada delega en el servicio; las reglas de negocio y la
 * auditoría viven en la capa de servicio.
 * </p>
 */
public interface InformeOperativoController {

    /**
     * Genera el informe de ocupación.
     *
     * @param usuario usuario administrativo
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return informe de ocupación
     */
    InformeOperativo generarOcupacion(Usuario usuario, LocalDate desde, LocalDate hasta);

    /**
     * Genera el informe de tiempos de espera.
     *
     * @param usuario usuario administrativo
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return informe de tiempos de espera
     */
    InformeOperativo generarTiemposEspera(Usuario usuario, LocalDate desde, LocalDate hasta);

    /**
     * Genera el informe de cancelaciones.
     *
     * @param usuario usuario administrativo
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return informe de cancelaciones
     */
    InformeOperativo generarCancelaciones(Usuario usuario, LocalDate desde, LocalDate hasta);

    /**
     * Exporta un informe a CSV.
     *
     * @param usuario usuario administrativo
     * @param informe informe a exportar
     * @return contenido CSV
     */
    String exportar(Usuario usuario, InformeOperativo informe);
}
