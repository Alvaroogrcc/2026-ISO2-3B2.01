package es.sescam.servidor.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import es.sescam.servidor.model.Incidencia;

/**
 * Implementación en memoria del repositorio de incidencias del CU-10.
 */
public class IncidenciaRepositoryMemoria implements IncidenciaRepository {

    private final ConcurrentMap<Long, Incidencia> incidencias = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    @Override
    public List<Incidencia> findAll() {
        return new ArrayList<>(incidencias.values());
    }

    @Override
    public List<Incidencia> findBySolicitudId(Long solicitudId) {
        List<Incidencia> resultado = new ArrayList<>();
        if (solicitudId == null) {
            return resultado;
        }
        for (Incidencia incidencia : incidencias.values()) {
            if (solicitudId.equals(incidencia.getSolicitudId())) {
                resultado.add(incidencia);
            }
        }
        return resultado;
    }

    @Override
    public List<Incidencia> findByPacienteId(Long pacienteId) {
        List<Incidencia> resultado = new ArrayList<>();
        if (pacienteId == null) {
            return resultado;
        }
        for (Incidencia incidencia : incidencias.values()) {
            if (pacienteId.equals(incidencia.getPacienteId())) {
                resultado.add(incidencia);
            }
        }
        return resultado;
    }

    @Override
    public Incidencia save(Incidencia incidencia) {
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
