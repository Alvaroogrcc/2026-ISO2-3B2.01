package es.sescam.cliente.view.contratos;

import java.util.List;
import java.util.Set;

import es.sescam.cliente.model.UsuarioDTO;

/**
 * Vista de la gestión de usuarios, roles y permisos (CU-18).
 */
public interface UsuarioView {

    void mostrarUsuarios(List<UsuarioDTO> usuarios);

    void mostrarUsuario(UsuarioDTO usuario);

    void mostrarPermisos(Set<String> permisos);

    void mostrarMensaje(String mensaje);

    void mostrarError(String mensaje);
}
