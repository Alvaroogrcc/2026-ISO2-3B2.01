package es.sescam.cliente.controller;

import java.util.List;

import es.sescam.cliente.model.UsuarioDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Controlador de presentación de usuarios, roles y permisos (CU-18).
 */
public interface UsuarioController {

    void listar(Solicitante solicitante);

    void consultar(Solicitante solicitante, String id);

    void crear(Solicitante solicitante, String id, String nombreUsuario, String nombreCompleto,
               List<String> roles);

    void asignarRoles(Solicitante solicitante, String id, List<String> roles);

    void desactivar(Solicitante solicitante, String id);

    void consultarPermisos(Solicitante solicitante, String rol);

    void definirPermisos(Solicitante solicitante, String rol, List<String> permisos);
}
