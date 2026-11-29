package es.sescam.servidor.repository;

import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.Seguimiento;

/**
 * Repositorio en memoria de seguimientos generados (CU-07).
 * <p>
 * Solo almacena y recupera seguimientos; las transiciones de estado y la auditoría
 * se aplican en {@code SeguimientoService}.
 * </p>
 */
public interface SeguimientoRepository {

    /**
     * Recupera todos los seguimientos registrados.
     *
     * @return lista de seguimientos; nunca nulo
     */
    List<Seguimiento> findAll();

    /**
     * Busca un seguimiento por su identificador.
     *
     * @param id identificador del seguimiento; si es nulo devuelve {@link Optional#empty()}
     * @return seguimiento encontrado o {@link Optional#empty()}
     */
    Optional<Seguimiento> findById(Long id);

    /**
     * Guarda un seguimiento y le asigna un identificador si no tiene.
     *
     * @param seguimiento seguimiento a guardar
     * @return seguimiento guardado
     */
    Seguimiento save(Seguimiento seguimiento);

    /**
     * Recupera los seguimientos de un paciente.
     *
     * @param pacienteId identificador del paciente; si es nulo devuelve lista vacía
     * @return seguimientos del paciente; nunca nulo
     */
    List<Seguimiento> findByPacienteId(Long pacienteId);

    /**
     * Recupera los seguimientos generados por una regla.
     *
     * @param reglaId identificador de la regla; si es nulo devuelve lista vacía
     * @return seguimientos de la regla; nunca nulo
     */
    List<Seguimiento> findByReglaId(Long reglaId);

    /**
     * Busca el seguimiento asociado a una cita.
     *
     * @param citaId identificador de la cita; si es nulo devuelve {@link Optional#empty()}
     * @return seguimiento encontrado o {@link Optional#empty()}
     */
    Optional<Seguimiento> findByCitaId(Long citaId);
}
