package es.sescam.cliente.controller;

import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.UsuarioDTO;
import es.sescam.cliente.service.api.UsuarioApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.UsuarioView;

/**
 * Implementación del controlador de usuarios, roles y permisos (CU-18).
 */
public class UsuarioControllerImpl implements UsuarioController {

    private final UsuarioApiClient apiClient;
    private final UsuarioView view;

    public UsuarioControllerImpl(UsuarioApiClient apiClient, UsuarioView view) {
        this.apiClient = Objects.requireNonNull(apiClient, "apiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void listar(Solicitante solicitante) {
        try {
            view.mostrarUsuarios(apiClient.listarUsuarios(solicitante));
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getMessage());
        }
    }

    @Override
    public void consultar(Solicitante solicitante, String id) {
        try {
            view.mostrarUsuario(apiClient.obtenerUsuario(solicitante, id));
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getMessage());
        }
    }

    @Override
    public void crear(Solicitante solicitante, String id, String nombreUsuario,
                      String nombreCompleto, List<String> roles) {
        try {
            UsuarioDTO usuario = apiClient.crearUsuario(solicitante, id, nombreUsuario,
                    nombreCompleto, roles);
            view.mostrarUsuario(usuario);
            view.mostrarMensaje("Usuario creado");
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getMessage());
        }
    }

    @Override
    public void asignarRoles(Solicitante solicitante, String id, List<String> roles) {
        try {
            view.mostrarUsuario(apiClient.asignarRoles(solicitante, id, roles));
            view.mostrarMensaje("Roles actualizados");
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getMessage());
        }
    }

    @Override
    public void desactivar(Solicitante solicitante, String id) {
        try {
            apiClient.desactivarUsuario(solicitante, id);
            view.mostrarMensaje("Usuario desactivado");
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getMessage());
        }
    }

    @Override
    public void consultarPermisos(Solicitante solicitante, String rol) {
        try {
            view.mostrarPermisos(apiClient.consultarPermisosRol(solicitante, rol));
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getMessage());
        }
    }

    @Override
    public void definirPermisos(Solicitante solicitante, String rol, List<String> permisos) {
        try {
            apiClient.definirPermisosRol(solicitante, rol, permisos);
            view.mostrarMensaje("Permisos actualizados");
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getMessage());
        }
    }
}
