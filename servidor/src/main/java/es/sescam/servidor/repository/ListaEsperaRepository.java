package es.sescam.servidor.repository;

import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.ListaEspera;

/**
 * Contrato de persistencia en memoria de las listas de espera (CU-15).
 * <p>
 * Solo almacena y recupera entradas; las reglas de negocio, el control de acceso
 * y la auditoría se aplican en el servicio. Las búsquedas por identificador
 * devuelven {@link Optional#empty()} cuando el id es nulo o no existe. Tiempo
 * máximo esperado: inmediato, sin acceso a red (RNF-EF-01).
 * </p>
 */
public interface ListaEsperaRepository {

    /**
     * Recupera todas las entradas de la lista de espera.
     *
     * @return entradas registradas; nunca nulo
     */
    List<ListaEspera> findAll();

    /**
     * Busca una entrada por su identificador interno.
     *
     * @param id identificador de la entrada
     * @return entrada encontrada o {@link Optional#empty()} si no existe
     */
    Optional<ListaEspera> findById(Long id);

    /**
     * Guarda una entrada. Si no tiene identificador, se le asigna uno nuevo.
     *
     * @param entrada entrada a guardar
     * @return entrada guardada
     * @throws IllegalArgumentException si la entrada es nula
     */
    ListaEspera save(ListaEspera entrada);

    /**
     * Recupera las entradas que se encuentran en un estado concreto.
     *
     * @param estado estado por el que filtrar
     * @return entradas en el estado indicado; nunca nulo
     */
    List<ListaEspera> findByEstado(EstadoListaEspera estado);

    /**
     * Recupera las entradas asociadas a un tipo de prueba.
     *
     * @param tipoPruebaId identificador del tipo de prueba
     * @return entradas del tipo indicado; nunca nulo
     */
    List<ListaEspera> findByTipoPruebaId(Long tipoPruebaId);

    /**
     * Recupera las entradas asociadas a un paciente.
     *
     * @param pacienteId identificador del paciente
     * @return entradas del paciente; nunca nulo
     */
    List<ListaEspera> findByPacienteId(Long pacienteId);
}
