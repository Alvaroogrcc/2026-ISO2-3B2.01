package es.sescam.servidor.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.ListaEspera;

/**
 * Implementación en memoria del repositorio de listas de espera (CU-15).
 * <p>
 * No aplica reglas de negocio: solo almacena y recupera entradas. Es apta para
 * ejecuciones concurrentes gracias al uso de estructuras concurrentes.
 * </p>
 */
public class ListaEsperaRepositoryMemoria implements ListaEsperaRepository {

    private final ConcurrentMap<Long, ListaEspera> entradas = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0);

    /**
     * Crea un repositorio de listas de espera vacío.
     */
    public ListaEsperaRepositoryMemoria() {
    }

    @Override
    public List<ListaEspera> findAll() {
        return new ArrayList<>(entradas.values());
    }

    @Override
    public Optional<ListaEspera> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(entradas.get(id));
    }

    @Override
    public ListaEspera save(ListaEspera entrada) {
        if (entrada == null) {
            throw new IllegalArgumentException("La entrada de lista de espera no puede ser nula");
        }
        if (entrada.getId() == null) {
            entrada.setId(secuencia.incrementAndGet());
        } else {
            secuencia.updateAndGet(actual -> Math.max(actual, entrada.getId()));
        }
        entradas.put(entrada.getId(), entrada);
        return entrada;
    }

    @Override
    public List<ListaEspera> findByEstado(EstadoListaEspera estado) {
        List<ListaEspera> encontradas = new ArrayList<>();
        if (estado == null) {
            return encontradas;
        }
        for (ListaEspera entrada : entradas.values()) {
            if (estado == entrada.getEstado()) {
                encontradas.add(entrada);
            }
        }
        return encontradas;
    }

    @Override
    public List<ListaEspera> findByTipoPruebaId(Long tipoPruebaId) {
        List<ListaEspera> encontradas = new ArrayList<>();
        if (tipoPruebaId == null) {
            return encontradas;
        }
        for (ListaEspera entrada : entradas.values()) {
            if (entrada.getTipoPrueba() != null
                    && tipoPruebaId.equals(entrada.getTipoPrueba().getId())) {
                encontradas.add(entrada);
            }
        }
        return encontradas;
    }

    @Override
    public List<ListaEspera> findByPacienteId(Long pacienteId) {
        List<ListaEspera> encontradas = new ArrayList<>();
        if (pacienteId == null) {
            return encontradas;
        }
        for (ListaEspera entrada : entradas.values()) {
            if (entrada.getPaciente() != null && pacienteId.equals(entrada.getPaciente().getId())) {
                encontradas.add(entrada);
            }
        }
        return encontradas;
    }
}
