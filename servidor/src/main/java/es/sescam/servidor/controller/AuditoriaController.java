package es.sescam.servidor.controller;

import java.util.List;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.RegistroAuditoria;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.FiltroAuditoria;

/**
 * Puerta de entrada de la consulta de auditoría (CU-19).
 * <p>
 * No contiene lógica: delega en el servicio, que aplica el control de acceso, la
 * validación y el registro de la consulta.
 * </p>
 */
public interface AuditoriaController {

    /**
     * Consulta las pistas visibles para un administrador.
     *
     * @param administrador usuario que realiza la consulta
     * @param filtro criterios de búsqueda, o {@code null} para todas las pistas
     * @return lista inmutable de pistas
     * @throws AccesoDenegado si el usuario no es administrador del sistema
     * @throws ValidacionIncorrecta si el rango de fechas no es válido
     */
    List<RegistroAuditoria> consultarPistas(Usuario administrador, FiltroAuditoria filtro);
}
