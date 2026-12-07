package es.sescam.servidor.integracion;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementación en memoria del repositorio de fallos de integración (CU-20).
 */
public class FalloIntegracionRepositoryMemoria implements FalloIntegracionRepository {

    private final Map<Long, FalloIntegracion> fallos = new LinkedHashMap<>();
    private long siguienteId = 1;

    @Override
    public synchronized FalloIntegracion save(FalloIntegracion fallo) {
        Objects.requireNonNull(fallo, "fallo");
        if (fallo.getId() == null) {
            fallo.setId(siguienteId++);
        }
        fallos.put(fallo.getId(), fallo);
        return fallo;
    }

    @Override
    public synchronized Optional<FalloIntegracion> findById(Long id) {
        return Optional.ofNullable(fallos.get(id));
    }

    @Override
    public synchronized List<FalloIntegracion> findPendientes() {
        List<FalloIntegracion> pendientes = new ArrayList<>();
        for (FalloIntegracion fallo : fallos.values()) {
            if (fallo.getEstado() == EstadoIntegracion.PENDIENTE
                    || fallo.getEstado() == EstadoIntegracion.EN_REINTENTO) {
                pendientes.add(fallo);
            }
        }
        return pendientes;
    }

    @Override
    public synchronized List<FalloIntegracion> findAll() {
        return new ArrayList<>(fallos.values());
    }
}
