package es.sescam.servidor.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import es.sescam.servidor.model.IncidenciaPaciente;

/**
 * Implementación en memoria del repositorio de incidencias de pacientes (CU-04).
 */
public class IncidenciaPacienteRepositoryMemoria implements IncidenciaPacienteRepository {

    private final ConcurrentMap<Long, IncidenciaPaciente> incidencias = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    @Override
    public Optional<IncidenciaPaciente> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(incidencias.get(id));
    }

    @Override
    public List<IncidenciaPaciente> findAll() {
        return new ArrayList<>(incidencias.values());
    }

    @Override
    public List<IncidenciaPaciente> findByPacienteId(Long pacienteId) {
        List<IncidenciaPaciente> resultado = new ArrayList<>();
        if (pacienteId == null) {
            return resultado;
        }
        for (IncidenciaPaciente incidencia : incidencias.values()) {
            if (pacienteId.equals(incidencia.getPacienteId())) {
                resultado.add(incidencia);
            }
        }
        return resultado;
    }

    @Override
    public IncidenciaPaciente save(IncidenciaPaciente incidencia) {
        Objects.requireNonNull(incidencia, "incidencia");
        if (incidencia.getId() == null) {
            incidencia.setId(secuencia.incrementAndGet());
        } else {
            secuencia.updateAndGet(actual -> Math.max(actual, incidencia.getId()));
        }
        incidencias.put(incidencia.getId(), incidencia);
        return incidencia;
    }
}
