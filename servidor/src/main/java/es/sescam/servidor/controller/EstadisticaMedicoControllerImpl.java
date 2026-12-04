package es.sescam.servidor.controller;

import java.time.LocalDate;
import java.util.Objects;

import es.sescam.servidor.model.EstadisticasMedico;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.EstadisticaMedicoService;

/**
 * Implementación del controlador de estadísticas del médico (CU-11).
 */
public class EstadisticaMedicoControllerImpl implements EstadisticaMedicoController {

    private final EstadisticaMedicoService estadisticaMedicoService;

    public EstadisticaMedicoControllerImpl(EstadisticaMedicoService estadisticaMedicoService) {
        this.estadisticaMedicoService = Objects.requireNonNull(estadisticaMedicoService,
                "estadisticaMedicoService");
    }

    @Override
    public EstadisticasMedico obtenerEstadisticas(Usuario usuario, LocalDate desde, LocalDate hasta) {
        return estadisticaMedicoService.obtenerEstadisticas(usuario, desde, hasta);
    }
}
