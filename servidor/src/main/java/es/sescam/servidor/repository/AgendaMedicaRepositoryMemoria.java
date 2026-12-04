package es.sescam.servidor.repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import java.util.function.Function;

import es.sescam.servidor.model.AgendaMedica;
import es.sescam.servidor.model.ExcepcionAgenda;

/**
 * Implementación en memoria del repositorio de agendas médicas (CU-14).
 */
public class AgendaMedicaRepositoryMemoria implements AgendaMedicaRepository {

    private final ConcurrentMap<Long, AgendaMedica> agendas = new ConcurrentHashMap<>();
    private final ConcurrentMap<Long, ExcepcionAgenda> excepciones = new ConcurrentHashMap<>();

    private final AtomicLong secuenciaAgendas = new AtomicLong(0);
    private final AtomicLong secuenciaExcepciones = new AtomicLong(0);

    @Override
    public List<AgendaMedica> findAllAgendas() {
        return new ArrayList<>(agendas.values());
    }

    @Override
    public Optional<AgendaMedica> findAgendaById(Long id) {
        return buscar(agendas, id);
    }

    @Override
    public AgendaMedica saveAgenda(AgendaMedica agenda) {
        return guardar(agendas, secuenciaAgendas, agenda, AgendaMedica::getId,
                AgendaMedica::setId);
    }

    @Override
    public List<AgendaMedica> findAgendasByDoctorId(Long doctorId) {
        List<AgendaMedica> resultado = new ArrayList<>();
        if (doctorId == null) {
            return resultado;
        }
        for (AgendaMedica agenda : agendas.values()) {
            if (doctorId.equals(agenda.getDoctorId())) {
                resultado.add(agenda);
            }
        }
        return resultado;
    }

    @Override
    public List<AgendaMedica> findAgendasByDoctorIdAndFecha(Long doctorId, LocalDate fecha) {
        List<AgendaMedica> resultado = new ArrayList<>();
        if (doctorId == null || fecha == null) {
            return resultado;
        }
        for (AgendaMedica agenda : agendas.values()) {
            if (doctorId.equals(agenda.getDoctorId()) && fecha.equals(agenda.getFecha())) {
                resultado.add(agenda);
            }
        }
        return resultado;
    }

    @Override
    public void deleteAgenda(Long id) {
        if (id != null) {
            agendas.remove(id);
        }
    }

    @Override
    public List<ExcepcionAgenda> findAllExcepciones() {
        return new ArrayList<>(excepciones.values());
    }

    @Override
    public Optional<ExcepcionAgenda> findExcepcionById(Long id) {
        return buscar(excepciones, id);
    }

    @Override
    public ExcepcionAgenda saveExcepcion(ExcepcionAgenda excepcion) {
        return guardar(excepciones, secuenciaExcepciones, excepcion, ExcepcionAgenda::getId,
                ExcepcionAgenda::setId);
    }

    @Override
    public List<ExcepcionAgenda> findExcepcionesByDoctorId(Long doctorId) {
        List<ExcepcionAgenda> resultado = new ArrayList<>();
        if (doctorId == null) {
            return resultado;
        }
        for (ExcepcionAgenda excepcion : excepciones.values()) {
            if (doctorId.equals(excepcion.getDoctorId())) {
                resultado.add(excepcion);
            }
        }
        return resultado;
    }

    @Override
    public void deleteExcepcion(Long id) {
        if (id != null) {
            excepciones.remove(id);
        }
    }

    private <T> Optional<T> buscar(ConcurrentMap<Long, T> mapa, Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(mapa.get(id));
    }

    private <T> T guardar(ConcurrentMap<Long, T> mapa, AtomicLong secuencia, T entidad,
                          Function<T, Long> getId, BiConsumer<T, Long> setId) {
        if (entidad == null) {
            throw new IllegalArgumentException("La entidad no puede ser nula");
        }
        Long id = getId.apply(entidad);
        if (id == null) {
            id = secuencia.incrementAndGet();
            setId.accept(entidad, id);
        }
        final Long idFinal = id;
        secuencia.updateAndGet(actual -> Math.max(actual, idFinal));
        mapa.put(idFinal, entidad);
        return entidad;
    }
}
