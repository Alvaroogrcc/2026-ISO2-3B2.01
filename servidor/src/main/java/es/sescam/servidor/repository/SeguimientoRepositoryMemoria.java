package es.sescam.servidor.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import es.sescam.servidor.model.Seguimiento;

/**
 * Implementación en memoria de {@link SeguimientoRepository}.
 */
public class SeguimientoRepositoryMemoria implements SeguimientoRepository {

    private final ConcurrentMap<Long, Seguimiento> seguimientos = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    @Override
    public List<Seguimiento> findAll() {
        return new ArrayList<>(seguimientos.values());
    }

    @Override
    public Optional<Seguimiento> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(seguimientos.get(id));
    }

    @Override
    public Seguimiento save(Seguimiento seguimiento) {
        if (seguimiento == null) {
            throw new IllegalArgumentException("El seguimiento no puede ser nulo");
        }
        if (seguimiento.getId() == null) {
            seguimiento.setId(secuencia.incrementAndGet());
        } else {
            secuencia.updateAndGet(actual -> Math.max(actual, seguimiento.getId()));
        }
        seguimientos.put(seguimiento.getId(), seguimiento);
        return seguimiento;
    }

    @Override
    public List<Seguimiento> findByPacienteId(Long pacienteId) {
        List<Seguimiento> resultado = new ArrayList<>();
        if (pacienteId == null) {
            return resultado;
        }
        for (Seguimiento seguimiento : seguimientos.values()) {
            if (pacienteId.equals(seguimiento.getPacienteId())) {
                resultado.add(seguimiento);
            }
        }
        return resultado;
    }

    @Override
    public List<Seguimiento> findByReglaId(Long reglaId) {
        List<Seguimiento> resultado = new ArrayList<>();
        if (reglaId == null) {
            return resultado;
        }
        for (Seguimiento seguimiento : seguimientos.values()) {
            if (reglaId.equals(seguimiento.getReglaId())) {
                resultado.add(seguimiento);
            }
        }
        return resultado;
    }

    @Override
    public Optional<Seguimiento> findByCitaId(Long citaId) {
        if (citaId == null) {
            return Optional.empty();
        }
        for (Seguimiento seguimiento : seguimientos.values()) {
            if (citaId.equals(seguimiento.getCitaId())) {
                return Optional.of(seguimiento);
            }
        }
        return Optional.empty();
    }
}
