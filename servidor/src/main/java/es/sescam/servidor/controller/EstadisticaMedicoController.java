package es.sescam.servidor.controller;

import java.time.LocalDate;

import es.sescam.servidor.model.EstadisticasMedico;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de entrada de las estadísticas personales del médico (CU-11).
 */
public interface EstadisticaMedicoController {

    /**
     * Obtiene las estadísticas del médico autenticado.
     *
     * @param usuario médico autenticado
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return estadísticas del médico
     */
    EstadisticasMedico obtenerEstadisticas(Usuario usuario, LocalDate desde, LocalDate hasta);
}
