package es.sescam.servidor.controller;

import java.time.LocalDate;
import java.util.Objects;

import es.sescam.servidor.model.InformeOperativo;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.InformeOperativoService;

/**
 * Implementación del controlador de informes operativos (CU-16). Solo delega en
 * el servicio.
 */
public class InformeOperativoControllerImpl implements InformeOperativoController {

    private final InformeOperativoService informeOperativoService;

    /**
     * Crea el controlador con el servicio de informes.
     *
     * @param informeOperativoService servicio de informes operativos
     */
    public InformeOperativoControllerImpl(InformeOperativoService informeOperativoService) {
        this.informeOperativoService = Objects.requireNonNull(informeOperativoService,
                "informeOperativoService");
    }

    @Override
    public InformeOperativo generarOcupacion(Usuario usuario, LocalDate desde, LocalDate hasta) {
        return informeOperativoService.generarOcupacion(usuario, desde, hasta);
    }

    @Override
    public InformeOperativo generarTiemposEspera(Usuario usuario, LocalDate desde,
                                                 LocalDate hasta) {
        return informeOperativoService.generarTiemposEspera(usuario, desde, hasta);
    }

    @Override
    public InformeOperativo generarCancelaciones(Usuario usuario, LocalDate desde,
                                                 LocalDate hasta) {
        return informeOperativoService.generarCancelaciones(usuario, desde, hasta);
    }

    @Override
    public String exportar(Usuario usuario, InformeOperativo informe) {
        return informeOperativoService.exportar(usuario, informe);
    }
}
