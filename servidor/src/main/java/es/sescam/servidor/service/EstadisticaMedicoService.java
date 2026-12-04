package es.sescam.servidor.service;

import java.time.LocalDate;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EstadisticasMedico;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de negocio de las estadísticas personales del médico (CU-11).
 * <p>
 * Solo el médico autenticado puede consultar sus estadísticas. Los datos
 * incluyen tiempos de espera de sus solicitudes, uso de recursos asociado a sus
 * pruebas y adherencia de pacientes al seguimiento, filtrables por periodo.
 * </p>
 * <p>
 * Todas las operaciones comprueban el rol (RNF-SEG-01) y registran el acceso en
 * la auditoría (RNF-SEG-02). Los cálculos se realizan en memoria.
 * </p>
 */
public interface EstadisticaMedicoService {

    /**
     * Obtiene las estadísticas del médico autenticado para el periodo indicado.
     *
     * @param usuario médico autenticado
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return estadísticas del médico
     * @throws AccesoDenegado si el usuario no es un médico identificable
     * @throws ValidacionIncorrecta si el periodo no es válido
     */
    EstadisticasMedico obtenerEstadisticas(Usuario usuario, LocalDate desde, LocalDate hasta);
}
