package es.sescam.servidor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.Cita;
import es.sescam.servidor.repository.CitaRepository;

/**
 * Repositorio de citas falso que devuelve un elemento nulo para cubrir la defensa del
 * servicio frente a datos incompletos.
 */
class CitaRepositoryConNulo implements CitaRepository {

    private final CitaRepository delegado;
    private final Cita valida;

    CitaRepositoryConNulo(CitaRepository delegado, Cita valida) {
        this.delegado = delegado;
        this.valida = valida;
    }

    @Override
    public List<Cita> findAll() {
        List<Cita> citas = new ArrayList<>();
        citas.add(null);
        citas.add(valida);
        return citas;
    }

    @Override
    public Optional<Cita> findById(Long id) {
        return delegado.findById(id);
    }

    @Override
    public Cita save(Cita cita) {
        return delegado.save(cita);
    }

    @Override
    public List<Cita> findByPacienteId(Long pacienteId) {
        return delegado.findByPacienteId(pacienteId);
    }

    @Override
    public List<Cita> findByDoctorIdAndFecha(Long doctorId, LocalDate fecha) {
        return delegado.findByDoctorIdAndFecha(doctorId, fecha);
    }
}
