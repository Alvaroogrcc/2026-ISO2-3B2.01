package es.sescam.servidor.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import es.sescam.servidor.model.EncuestaSatisfaccion;

/**
 * Implementación en memoria del repositorio de encuestas de satisfacción (CU-04).
 */
public class EncuestaSatisfaccionRepositoryMemoria implements EncuestaSatisfaccionRepository {

    private final ConcurrentMap<Long, EncuestaSatisfaccion> encuestas = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    @Override
    public Optional<EncuestaSatisfaccion> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(encuestas.get(id));
    }

    @Override
    public Optional<EncuestaSatisfaccion> findBySolicitudId(Long solicitudId) {
        if (solicitudId == null) {
            return Optional.empty();
        }
        for (EncuestaSatisfaccion encuesta : encuestas.values()) {
            if (solicitudId.equals(encuesta.getSolicitudId())) {
                return Optional.of(encuesta);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<EncuestaSatisfaccion> findAll() {
        return new ArrayList<>(encuestas.values());
    }

    @Override
    public List<EncuestaSatisfaccion> findByPacienteId(Long pacienteId) {
        List<EncuestaSatisfaccion> resultado = new ArrayList<>();
        if (pacienteId == null) {
            return resultado;
        }
        for (EncuestaSatisfaccion encuesta : encuestas.values()) {
            if (pacienteId.equals(encuesta.getPacienteId())) {
                resultado.add(encuesta);
            }
        }
        return resultado;
    }

    @Override
    public EncuestaSatisfaccion save(EncuestaSatisfaccion encuesta) {
        Objects.requireNonNull(encuesta, "encuesta");
        if (encuesta.getId() == null) {
            encuesta.setId(secuencia.incrementAndGet());
        } else {
            secuencia.updateAndGet(actual -> Math.max(actual, encuesta.getId()));
        }
        encuestas.put(encuesta.getId(), encuesta);
        return encuesta;
    }
}
