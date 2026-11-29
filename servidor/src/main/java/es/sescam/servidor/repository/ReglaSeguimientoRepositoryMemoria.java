package es.sescam.servidor.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import es.sescam.servidor.model.ReglaSeguimiento;

/**
 * Implementación en memoria de {@link ReglaSeguimientoRepository}.
 */
public class ReglaSeguimientoRepositoryMemoria implements ReglaSeguimientoRepository {

    private final ConcurrentMap<Long, ReglaSeguimiento> reglas = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    @Override
    public List<ReglaSeguimiento> findAll() {
        return new ArrayList<>(reglas.values());
    }

    @Override
    public Optional<ReglaSeguimiento> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(reglas.get(id));
    }

    @Override
    public ReglaSeguimiento save(ReglaSeguimiento regla) {
        if (regla == null) {
            throw new IllegalArgumentException("La regla de seguimiento no puede ser nula");
        }
        if (regla.getId() == null) {
            regla.setId(secuencia.incrementAndGet());
        } else {
            secuencia.updateAndGet(actual -> Math.max(actual, regla.getId()));
        }
        reglas.put(regla.getId(), regla);
        return regla;
    }

    @Override
    public List<ReglaSeguimiento> findByPacienteId(Long pacienteId) {
        List<ReglaSeguimiento> resultado = new ArrayList<>();
        if (pacienteId == null) {
            return resultado;
        }
        for (ReglaSeguimiento regla : reglas.values()) {
            if (pacienteId.equals(regla.getPacienteId())) {
                resultado.add(regla);
            }
        }
        return resultado;
    }
}
