package es.sescam.servidor.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import es.sescam.servidor.model.RegistroRealizacion;

/**
 * Implementación en memoria del repositorio de registros de realización (CU-10).
 */
public class RegistroRealizacionRepositoryMemoria implements RegistroRealizacionRepository {

    private final ConcurrentMap<Long, RegistroRealizacion> registros = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    @Override
    public List<RegistroRealizacion> findAll() {
        return new ArrayList<>(registros.values());
    }

    @Override
    public Optional<RegistroRealizacion> findByCitaId(Long citaId) {
        if (citaId == null) {
            return Optional.empty();
        }
        for (RegistroRealizacion registro : registros.values()) {
            if (citaId.equals(registro.getCitaId())) {
                return Optional.of(registro);
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<RegistroRealizacion> findBySolicitudId(Long solicitudId) {
        if (solicitudId == null) {
            return Optional.empty();
        }
        for (RegistroRealizacion registro : registros.values()) {
            if (solicitudId.equals(registro.getSolicitudId())) {
                return Optional.of(registro);
            }
        }
        return Optional.empty();
    }

    @Override
    public RegistroRealizacion save(RegistroRealizacion registro) {
        Objects.requireNonNull(registro, "registro");
        if (registro.getId() == null) {
            registro.setId(secuencia.incrementAndGet());
        } else {
            secuencia.updateAndGet(actual -> Math.max(actual, registro.getId()));
        }
        registros.put(registro.getId(), registro);
        return registro;
    }
}
