package es.sescam.servidor.seguridad;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Modelo de usuario y roles (RNF-SEG-01).
 * <p>
 * Para los usuarios con rol {@code PACIENTE}, el DNI identifica al
 * {@code Paciente} asociado y permite resolver su histórico sin confiar en
 * identificadores enviados por el cliente. Para el resto de usuarios el DNI
 * puede ser {@code null}.
 * </p>
 */
public class Usuario {

    private final String id;
    private final String nombreUsuario;
    private final String nombreCompleto;
    private final String dni;
    private final Set<Rol> roles;
    private final boolean activo;

    /**
     * Crea un usuario activo sin DNI asociado.
     *
     * @param id identificador interno del usuario
     * @param nombreUsuario nombre de usuario
     * @param nombreCompleto nombre completo
     * @param roles roles del usuario
     */
    public Usuario(String id, String nombreUsuario, String nombreCompleto, Set<Rol> roles) {
        this(id, nombreUsuario, nombreCompleto, null, roles, true);
    }

    /**
     * Crea un usuario sin DNI asociado.
     *
     * @param id identificador interno del usuario
     * @param nombreUsuario nombre de usuario
     * @param nombreCompleto nombre completo
     * @param roles roles del usuario
     * @param activo indica si el usuario está activo
     */
    public Usuario(String id, String nombreUsuario, String nombreCompleto, Set<Rol> roles,
                   boolean activo) {
        this(id, nombreUsuario, nombreCompleto, null, roles, activo);
    }

    /**
     * Crea un usuario activo con DNI asociado.
     *
     * @param id identificador interno del usuario
     * @param nombreUsuario nombre de usuario
     * @param nombreCompleto nombre completo
     * @param dni DNI del paciente asociado; puede ser {@code null} para otros roles
     * @param roles roles del usuario
     */
    public Usuario(String id, String nombreUsuario, String nombreCompleto, String dni,
                   Set<Rol> roles) {
        this(id, nombreUsuario, nombreCompleto, dni, roles, true);
    }

    /**
     * Crea un usuario con DNI asociado.
     *
     * @param id identificador interno del usuario
     * @param nombreUsuario nombre de usuario
     * @param nombreCompleto nombre completo
     * @param dni DNI del paciente asociado; puede ser {@code null} para otros roles
     * @param roles roles del usuario
     * @param activo indica si el usuario está activo
     */
    public Usuario(String id, String nombreUsuario, String nombreCompleto, String dni,
                   Set<Rol> roles, boolean activo) {
        this.id = Objects.requireNonNull(id, "id");
        this.nombreUsuario = Objects.requireNonNull(nombreUsuario, "nombreUsuario");
        this.nombreCompleto = nombreCompleto;
        this.dni = dni;
        this.roles = roles == null || roles.isEmpty()
                ? Collections.emptySet()
                : Collections.unmodifiableSet(EnumSet.copyOf(roles));
        this.activo = activo;
    }

    /**
     * Devuelve el identificador interno del usuario.
     *
     * @return identificador interno
     */
    public String getId() {
        return id;
    }

    /**
     * Devuelve el nombre de usuario.
     *
     * @return nombre de usuario
     */
    public String getNombreUsuario() {
        return nombreUsuario;
    }

    /**
     * Devuelve el nombre completo del usuario.
     *
     * @return nombre completo
     */
    public String getNombreCompleto() {
        return nombreCompleto;
    }

    /**
     * Devuelve el DNI asociado al paciente.
     *
     * @return DNI del paciente, o {@code null} si el usuario no representa a un paciente
     */
    public String getDni() {
        return dni;
    }

    /**
     * Devuelve los roles del usuario.
     *
     * @return roles del usuario
     */
    public Set<Rol> getRoles() {
        return roles;
    }

    /**
     * Indica si el usuario está activo.
     *
     * @return {@code true} si está activo; {@code false} en caso contrario
     */
    public boolean isActivo() {
        return activo;
    }

    /**
     * Indica si el usuario tiene un rol concreto.
     *
     * @param rol rol consultado
     * @return {@code true} si posee el rol; {@code false} en caso contrario
     */
    public boolean tieneRol(Rol rol) {
        return roles.contains(rol);
    }
}
