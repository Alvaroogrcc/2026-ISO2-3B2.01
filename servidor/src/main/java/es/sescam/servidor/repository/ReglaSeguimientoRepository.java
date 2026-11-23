package es.sescam.servidor.repository;

import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.ReglaSeguimiento;

/**
 * Repositorio en memoria de reglas de seguimiento (CU-07).
 * <p>
 * Solo almacena y recupera reglas; las reglas de negocio, el control de acceso y
 * la auditoría se aplican en {@code SeguimientoService}.
 * </p>
 */
public interface ReglaSeguimientoRepository {

    /**
     * Recupera todas las reglas registradas.
     *
     * @return lista de reglas; nunca nulo
     */
    List<ReglaSeguimiento> findAll();

    /**
     * Busca una regla por su identificador.
     *
     * @param id identificador de la regla; si es nulo devuelve {@link Optional#empty()}
     * @return regla encontrada o {@link Optional#empty()}
     */
    Optional<ReglaSeguimiento> findById(Long id);

    /**
     * Guarda una regla y le asigna un identificador si no tiene.
     *
     * @param regla regla a guardar
     * @return regla guardada
     */
    ReglaSeguimiento save(ReglaSeguimiento regla);

    /**
     * Recupera las reglas de un paciente.
     *
     * @param pacienteId identificador del paciente; si es nulo devuelve lista vacía
     * @return reglas del paciente; nunca nulo
     */
    List<ReglaSeguimiento> findByPacienteId(Long pacienteId);
}
