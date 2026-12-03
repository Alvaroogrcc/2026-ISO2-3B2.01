package es.sescam.servidor.repository;

import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.RegistroRealizacion;

/**
 * Repositorio de registros de realización de pruebas (CU-10).
 * <p>
 * Solo almacena y recupera registros; el control de acceso, las validaciones y
 * la auditoría se aplican en el servicio.
 * </p>
 */
public interface RegistroRealizacionRepository {

    /**
     * Recupera todos los registros de realización.
     *
     * @return lista de registros
     */
    List<RegistroRealizacion> findAll();

    /**
     * Busca el registro asociado a una cita.
     *
     * @param citaId identificador de la cita
     * @return registro encontrado o {@link Optional#empty()} si no existe
     */
    Optional<RegistroRealizacion> findByCitaId(Long citaId);

    /**
     * Busca el registro asociado a una solicitud de prueba.
     *
     * @param solicitudId identificador de la solicitud
     * @return registro encontrado o {@link Optional#empty()} si no existe
     */
    Optional<RegistroRealizacion> findBySolicitudId(Long solicitudId);

    /**
     * Guarda un registro. Si no tiene identificador, se le asigna uno nuevo.
     *
     * @param registro registro a guardar
     * @return registro guardado
     */
    RegistroRealizacion save(RegistroRealizacion registro);
}
