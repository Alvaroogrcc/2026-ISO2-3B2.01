package es.sescam.servidor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.repository.ListaEsperaRepository;

/**
 * Doble del repositorio de lista de espera que devuelve exactamente las candidatas indicadas.
 */
class ListaEsperaRepositoryFalso implements ListaEsperaRepository {

    private final List<ListaEspera> candidatas;

    ListaEsperaRepositoryFalso(List<ListaEspera> candidatas) {
        this.candidatas = new ArrayList<>(candidatas);
    }

    @Override
    public List<ListaEspera> findAll() {
        return new ArrayList<>(candidatas);
    }

    @Override
    public Optional<ListaEspera> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public ListaEspera save(ListaEspera entrada) {
        return entrada;
    }

    @Override
    public List<ListaEspera> findByEstado(EstadoListaEspera estado) {
        return new ArrayList<>(candidatas);
    }

    @Override
    public List<ListaEspera> findByTipoPruebaId(Long tipoPruebaId) {
        return new ArrayList<>(candidatas);
    }

    @Override
    public List<ListaEspera> findByPacienteId(Long pacienteId) {
        return new ArrayList<>(candidatas);
    }
}
