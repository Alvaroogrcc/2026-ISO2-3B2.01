package es.sescam.servidor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.Cita;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.CitaService;

/**
 * Doble de {@link CitaService} que registra la confirmación de la cita.
 */
class CitaServiceEspia implements CitaService {

    int llamadas;
    Long ultimoCitaId;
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
    public Cita asignarCita(Long citaId, LocalDate fecha, LocalTime hora, Usuario usuario) {
        llamadas++;
        ultimoCitaId = citaId;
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
