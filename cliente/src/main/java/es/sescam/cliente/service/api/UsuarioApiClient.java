package es.sescam.cliente.service.api;

import java.util.List;
import java.util.Set;

import es.sescam.cliente.model.UsuarioDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato API de la gestión de usuarios, roles y permisos (CU-18).
 */
public interface UsuarioApiClient {

    String getBaseUrl();

    List<UsuarioDTO> listarUsuarios(Solicitante solicitante);

    UsuarioDTO obtenerUsuario(Solicitante solicitante, String id);

    UsuarioDTO crearUsuario(Solicitante solicitante, String id, String nombreUsuario,
                            String nombreCompleto, List<String> roles);

    UsuarioDTO asignarRoles(Solicitante solicitante, String id, List<String> roles);

    void desactivarUsuario(Solicitante solicitante, String id);

    Set<String> consultarPermisosRol(Solicitante solicitante, String rol);

    void definirPermisosRol(Solicitante solicitante, String rol, List<String> permisos);
}
