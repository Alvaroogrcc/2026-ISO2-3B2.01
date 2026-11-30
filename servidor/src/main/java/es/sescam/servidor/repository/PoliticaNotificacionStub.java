package es.sescam.servidor.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import es.sescam.servidor.model.CanalNotificacion;
import es.sescam.servidor.model.PoliticaNotificacion;

/**
 * Implementación en memoria del repositorio de políticas de notificación
 * (CU-02).
 * <p>
 * Se inicializa con una política activa de demostración: recordatorio con un día
 * de antelación, canal {@code EMAIL} y tres intentos de entrega.
 * </p>
 */
public class PoliticaNotificacionStub implements PoliticaNotificacionRepository {

    private final ConcurrentMap<Long, PoliticaNotificacion> politicas = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    /**
     * Crea el repositorio con la política activa de demostración.
     */
    public PoliticaNotificacionStub() {
        save(new PoliticaNotificacion(null, "Recordatorio de cita por correo", 1,
                CanalNotificacion.EMAIL, 3, true));
    }

    @Override
    public List<PoliticaNotificacion> findAll() {
        List<PoliticaNotificacion> resultado = new ArrayList<>(politicas.values());
        resultado.sort(Comparator.comparing(PoliticaNotificacion::getId));
        return resultado;
    }

    @Override
    public Optional<PoliticaNotificacion> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(politicas.get(id));
    }

    @Override
    public PoliticaNotificacion save(PoliticaNotificacion politica) {
        if (politica == null) {
            throw new IllegalArgumentException("La política de notificación no puede ser nula");
        }
        if (politica.getId() == null) {
            politica.setId(secuencia.incrementAndGet());
        } else {
            secuencia.updateAndGet(actual -> Math.max(actual, politica.getId()));
        }
        politicas.put(politica.getId(), politica);
        return politica;
    }

    @Override
    public Optional<PoliticaNotificacion> findActiva() {
        return findAll().stream()
                .filter(politica -> Boolean.TRUE.equals(politica.getActiva()))
                .findFirst();
    }
}
