package es.sescam.servidor.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.AgendaMedica;
import es.sescam.servidor.model.ExcepcionAgenda;

/**
 * Contrato de persistencia en memoria de las agendas médicas del CU-14.
 *
 * <p>Precondiciones: las entidades pasadas a los métodos {@code save} no pueden
 * ser nulas. Las búsquedas por identificador devuelven {@link Optional#empty()}
 * cuando el id es nulo o no existe. No aplica reglas de negocio ni control de
 * acceso: es responsabilidad del servicio. Tiempo máximo esperado: inmediato
 * (sin acceso a red).</p>
 */
public interface AgendaMedicaRepository {

    List<AgendaMedica> findAllAgendas();

    Optional<AgendaMedica> findAgendaById(Long id);

    AgendaMedica saveAgenda(AgendaMedica agenda);

    List<AgendaMedica> findAgendasByDoctorId(Long doctorId);

    List<AgendaMedica> findAgendasByDoctorIdAndFecha(Long doctorId, LocalDate fecha);

    void deleteAgenda(Long id);

    List<ExcepcionAgenda> findAllExcepciones();

    Optional<ExcepcionAgenda> findExcepcionById(Long id);

    ExcepcionAgenda saveExcepcion(ExcepcionAgenda excepcion);

    List<ExcepcionAgenda> findExcepcionesByDoctorId(Long doctorId);

    void deleteExcepcion(Long id);
}
