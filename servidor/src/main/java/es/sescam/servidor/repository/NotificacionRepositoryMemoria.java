package es.sescam.servidor.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import es.sescam.servidor.model.EstadoNotificacion;
import es.sescam.servidor.model.Notificacion;

/**
 * Implementación en memoria del repositorio de notificaciones (CU-02).
 * <p>
 * No aplica reglas de negocio: solo almacena y recupera notificaciones. Es apta
 * para ejecuciones concurrentes gracias al uso de estructuras concurrentes.
 * </p>
 */
public class NotificacionRepositoryMemoria implements NotificacionRepository {

    private final ConcurrentMap<Long, Notificacion> notificaciones = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    /**
     * Crea un repositorio de notificaciones vacío.
     */
    public NotificacionRepositoryMemoria() {
    }

    @Override
    public List<Notificacion> findAll() {
        List<Notificacion> resultado = new ArrayList<>(notificaciones.values());
        resultado.sort(Comparator.comparing(Notificacion::getId));
        return resultado;
    }

    @Override
    public Optional<Notificacion> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(notificaciones.get(id));
    }

    @Override
    public Notificacion save(Notificacion notificacion) {
        if (notificacion == null) {
            throw new IllegalArgumentException("La notificación no puede ser nula");
        }
        if (notificacion.getId() == null) {
            notificacion.setId(secuencia.incrementAndGet());
        } else {
            secuencia.updateAndGet(actual -> Math.max(actual, notificacion.getId()));
        }
        notificaciones.put(notificacion.getId(), notificacion);
        return notificacion;
    }

    @Override
    public List<Notificacion> findByPacienteId(Long pacienteId) {
        List<Notificacion> resultado = new ArrayList<>();
        if (pacienteId == null) {
            return resultado;
        }
        for (Notificacion notificacion : findAll()) {
            if (notificacion.getPaciente() != null
                    && pacienteId.equals(notificacion.getPaciente().getId())) {
                resultado.add(notificacion);
            }
        }
        return resultado;
    }

    @Override
    public List<Notificacion> findByEstado(EstadoNotificacion estado) {
        List<Notificacion> resultado = new ArrayList<>();
        if (estado == null) {
            return resultado;
        }
        for (Notificacion notificacion : findAll()) {
            if (estado == notificacion.getEstado()) {
                resultado.add(notificacion);
            }
        }
        return resultado;
    }
}
