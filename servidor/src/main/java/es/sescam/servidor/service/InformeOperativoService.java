package es.sescam.servidor.service;

import java.time.LocalDate;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.InformeOperativo;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de negocio de los informes operativos de admisión (CU-16).
 * <p>
 * Genera informes de ocupación de agendas, tiempos de espera y cancelaciones
 * para un periodo, y permite exportarlos a CSV. Solo el personal administrativo
 * o el administrador del sistema pueden generarlos y exportarlos.
 * </p>
 * <p>
 * Todas las operaciones comprueban el rol (RNF-SEG-01) y registran el acceso en
 * la auditoría (RNF-SEG-02). Los datos se calculan en memoria a partir de las
 * citas, los horarios y las listas de espera registradas.
 * </p>
 */
public interface InformeOperativoService {

    /**
     * Genera el informe de ocupación de agendas por doctor y día.
     *
     * @param usuario usuario administrativo o administrador
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return informe de ocupación
     * @throws AccesoDenegado si el usuario no tiene un rol autorizado
     * @throws ValidacionIncorrecta si el periodo no es válido
     */
    InformeOperativo generarOcupacion(Usuario usuario, LocalDate desde, LocalDate hasta);

    /**
     * Genera el informe de tiempos de espera agrupado por prueba y prioridad.
     *
     * @param usuario usuario administrativo o administrador
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return informe de tiempos de espera
     * @throws AccesoDenegado si el usuario no tiene un rol autorizado
     * @throws ValidacionIncorrecta si el periodo no es válido
     */
    InformeOperativo generarTiemposEspera(Usuario usuario, LocalDate desde, LocalDate hasta);

    /**
     * Genera el informe de citas canceladas en el periodo.
     *
     * @param usuario usuario administrativo o administrador
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return informe de cancelaciones
     * @throws AccesoDenegado si el usuario no tiene un rol autorizado
     * @throws ValidacionIncorrecta si el periodo no es válido
     */
    InformeOperativo generarCancelaciones(Usuario usuario, LocalDate desde, LocalDate hasta);

    /**
     * Exporta un informe operativo a texto CSV.
     *
     * @param usuario usuario administrativo o administrador
     * @param informe informe a exportar
     * @return contenido CSV del informe
     * @throws AccesoDenegado si el usuario no tiene un rol autorizado
     * @throws ValidacionIncorrecta si el informe es nulo
     */
    String exportar(Usuario usuario, InformeOperativo informe);
}
