package es.sescam.servidor.aceptacion;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.Cita;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.CitaService;

/**
 * Doble de {@link CitaService} que registra la confirmación de la cita para las
 * pruebas de aceptación de la lista de espera (CU-15).
 */
class CitaServiceFalso implements CitaService {

    int llamadas;
    Long ultimaCitaId;
    LocalDate ultimaFecha;
    LocalTime ultimaHora;
    Usuario ultimoUsuario;

    @Override
    public Cita crear(Cita cita) {
        return cita;
    }

    @Override
    public Optional<Cita> obtenerPorId(Long id) {
        return Optional.empty();
    }

    @Override
    public List<Cita> listar() {
        return List.of();
    }

    @Override
    public List<Cita> listarPorPaciente(Long pacienteId) {
        return List.of();
    }

    @Override
    public Cita confirmarCita(Long citaId, Usuario usuario) {
        return null;
    }

    @Override
    public Cita solicitarCambioCita(Long citaId, LocalDate fecha, LocalTime hora, String motivo,
                                    Usuario usuario) {
        return null;
    }

    @Override
    public Cita aceptarCambioCita(Long citaId, Usuario usuario) {
        return null;
    }

    @Override
    public Cita rechazarCambioCita(Long citaId, Usuario usuario) {
        return null;
    }

    @Override
    public Cita asignarCita(Long citaId, LocalDate fecha, LocalTime hora, Usuario usuario) {
        llamadas++;
        ultimaCitaId = citaId;
        ultimaFecha = fecha;
        ultimaHora = hora;
        ultimoUsuario = usuario;
        return new Cita(citaId, fecha, hora, "CONFIRMADA", null, null);
    }

    @Override
    public Cita reprogramarCita(Long citaId, LocalDate fecha, LocalTime hora, Usuario usuario) {
        return null;
    }

    @Override
    public Cita cancelarCita(Long citaId, Usuario usuario) {
        return null;
    }
}
