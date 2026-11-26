package es.sescam.servidor.controller;

import java.util.List;
import java.util.Objects;

import es.sescam.servidor.model.RegistroAuditoria;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.AuditoriaService;
import es.sescam.servidor.service.FiltroAuditoria;

/**
 * Implementación de la puerta de entrada de la auditoría (CU-19).
 */
public class AuditoriaControllerImpl implements AuditoriaController {

    private final AuditoriaService auditoriaService;

    /**
     * Crea el controlador con el servicio de auditoría.
     *
     * @param auditoriaService servicio de auditoría
     */
    public AuditoriaControllerImpl(AuditoriaService auditoriaService) {
        this.auditoriaService = Objects.requireNonNull(auditoriaService, "auditoriaService");
    }

    @Override
    public List<RegistroAuditoria> consultarPistas(Usuario administrador, FiltroAuditoria filtro) {
        return auditoriaService.consultarPistas(administrador, filtro);
    }
}
