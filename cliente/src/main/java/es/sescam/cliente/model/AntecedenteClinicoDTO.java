package es.sescam.cliente.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Copia de un antecedente clínico recibido de la HCE (CU-20).
 * <p>
 * Es inmutable: la vista solo puede mostrarlo, nunca modificarlo.
 * </p>
 */
public class AntecedenteClinicoDTO {

    private final Long id;
    private final Long pacienteId;
    private final String descripcion;
    private final Instant fecha;

    /**
     * Crea un antecedente clínico con todos sus datos.
     *
     * @param id identificador del antecedente en la HCE
     * @param pacienteId identificador del paciente
     * @param descripcion descripción del antecedente
     * @param fecha fecha del antecedente
     */
    public AntecedenteClinicoDTO(Long id, Long pacienteId, String descripcion, Instant fecha) {
        this.id = Objects.requireNonNull(id, "id");
        this.pacienteId = Objects.requireNonNull(pacienteId, "pacienteId");
        this.descripcion = Objects.requireNonNull(descripcion, "descripcion");
        this.fecha = Objects.requireNonNull(fecha, "fecha");
    }

    /**
     * Devuelve el identificador del antecedente.
     *
     * @return identificador
     */
    public Long getId() {
        return id;
    }

    /**
     * Devuelve el identificador del paciente.
     *
     * @return identificador del paciente
     */
    public Long getPacienteId() {
        return pacienteId;
    }

    /**
     * Devuelve la descripción del antecedente.
     *
     * @return descripción
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Devuelve la fecha del antecedente.
     *
     * @return fecha del antecedente
     */
    public Instant getFecha() {
        return fecha;
    }
}
