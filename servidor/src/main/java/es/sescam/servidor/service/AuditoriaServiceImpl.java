package es.sescam.servidor.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import es.sescam.servidor.auditoria.Auditoria;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.RegistroAuditoria;
import es.sescam.servidor.repository.AuditoriaRepository;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación del registro centralizado de auditoría (CU-19).
 * <p>
 * Sustituye al stub de la Iteración 0 sin cambiar el contrato {@link Auditoria}:
 * todos los servicios existentes siguen invocando este mismo objeto. Además
 * ofrece la consulta restringida a administradores definida en
 * {@link AuditoriaService}. No hay operaciones de modificación ni de borrado.
 * </p>
 */
public class AuditoriaServiceImpl implements Auditoria, AuditoriaService {

    private static final String TIPO_ACCESO = "ACCESO";
    private static final String TIPO_EVENTO = "EVENTO";
    private static final String USUARIO_ANONIMO = "anonimo";
    private static final String RECURSO_DESCONOCIDO = "desconocido";
    private static final String ACCION_DESCONOCIDA = "DESCONOCIDA";
    private static final String EVENTO_DESCONOCIDO = "DESCONOCIDO";

    private final AuditoriaRepository auditoriaRepository;
    private final Clock clock;

    /**
     * Crea el servicio con el repositorio de pistas y el reloj del sistema.
     *
     * @param auditoriaRepository repositorio de auditoría
     */
    public AuditoriaServiceImpl(AuditoriaRepository auditoriaRepository) {
        this(auditoriaRepository, Clock.systemUTC());
    }

    /**
     * Crea el servicio con el repositorio de pistas y un reloj inyectado.
     *
     * @param auditoriaRepository repositorio de auditoría
     * @param clock reloj usado cuando la operación no recibe fecha explícita
     */
    public AuditoriaServiceImpl(AuditoriaRepository auditoriaRepository, Clock clock) {
        this.auditoriaRepository = Objects.requireNonNull(auditoriaRepository,
                "auditoriaRepository");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public void registrarAcceso(String usuarioId, String recurso, String accion, Instant fechaHora) {
        auditoriaRepository.guardar(new RegistroAuditoria(null, TIPO_ACCESO,
                textoObligatorio(usuarioId, USUARIO_ANONIMO),
                fechaHora == null ? clock.instant() : fechaHora,
                textoObligatorio(recurso, RECURSO_DESCONOCIDO),
                textoObligatorio(accion, ACCION_DESCONOCIDA), null));
    }

    @Override
    public void registrarEvento(String tipoEvento, String descripcion, Instant fechaHora) {
        String tipo = textoObligatorio(tipoEvento, EVENTO_DESCONOCIDO);
        auditoriaRepository.guardar(new RegistroAuditoria(null, TIPO_EVENTO, USUARIO_ANONIMO,
                fechaHora == null ? clock.instant() : fechaHora, tipo, tipo,
                descripcion == null ? "" : descripcion));
    }

    @Override
    public List<RegistroAuditoria> consultarPistas(Usuario administrador, FiltroAuditoria filtro) {
        exigirAdministrador(administrador);
        FiltroAuditoria filtroEfectivo = filtro == null ? FiltroAuditoria.todo() : filtro;
        validarRango(filtroEfectivo);
        List<RegistroAuditoria> pistas = auditoriaRepository.consultar(
                filtroEfectivo.usuarioId(), filtroEfectivo.recurso(), filtroEfectivo.accion(),
                filtroEfectivo.desde(), filtroEfectivo.hasta());
        registrarAcceso(administrador.getId(), "auditoria", "CONSULTAR", clock.instant());
        return pistas;
    }

    private void exigirAdministrador(Usuario usuario) {
        if (usuario == null || !usuario.isActivo()
                || !usuario.tieneRol(Rol.ADMINISTRADOR_SISTEMA)) {
            throw new AccesoDenegado(
                    "Solo el administrador del sistema puede consultar la auditoría");
        }
    }

    private void validarRango(FiltroAuditoria filtro) {
        if (filtro.desde() != null && filtro.hasta() != null
                && filtro.desde().isAfter(filtro.hasta())) {
            throw new ValidacionIncorrecta("La fecha desde no puede ser posterior a la fecha hasta");
        }
    }

    private String textoObligatorio(String valor, String porDefecto) {
        return valor == null || valor.isBlank() ? porDefecto : valor;
    }
}
