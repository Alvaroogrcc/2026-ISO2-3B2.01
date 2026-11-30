package es.sescam.servidor.service;

import java.util.List;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.RegistroAuditoria;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Consulta de las pistas de auditoría de actividades y accesos (CU-19).
 * <p>
 * Solo puede consultarlas un usuario activo con rol
 * {@code ADMINISTRADOR_SISTEMA} (RNF-SEG-01). La propia consulta queda registrada
 * como un acceso más, con usuario, fecha y acción (RNF-SEG-02). Los registros son
 * inmutables y se conservan solo durante la política de retención configurada.
 * La búsqueda se resuelve en memoria para no superar 2 s en p95 (RNF-EF-01).
 * </p>
 */
public interface AuditoriaService {

    /**
     * Devuelve las pistas que cumplen los filtros indicados.
     *
     * @param administrador usuario que realiza la consulta
     * @param filtro criterios de búsqueda, o {@code null} para obtener todas las pistas
     * @return lista inmutable de pistas, ordenadas por fecha de registro
     * @throws AccesoDenegado si el usuario es nulo, está inactivo o no tiene rol
     *         {@code ADMINISTRADOR_SISTEMA}
     * @throws ValidacionIncorrecta si {@code desde} es posterior a {@code hasta}
     */
    List<RegistroAuditoria> consultarPistas(Usuario administrador, FiltroAuditoria filtro);
}
