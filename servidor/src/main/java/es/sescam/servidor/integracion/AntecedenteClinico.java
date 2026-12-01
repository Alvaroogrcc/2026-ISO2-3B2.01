package es.sescam.servidor.integracion;

import java.time.Instant;
import java.util.Objects;

/**
 * Antecedente clínico recibido de la historia clínica electrónica (CU-20).
 *
 * @param id identificador del antecedente en la HCE
 * @param pacienteId identificador del paciente
 * @param descripcion descripción del antecedente
 * @param fecha fecha del antecedente
 */
public record AntecedenteClinico(Long id, Long pacienteId, String descripcion, Instant fecha) {

    /**
     * Crea el antecedente validando los campos obligatorios.
     *
     * @param id identificador del antecedente
     * @param pacienteId identificador del paciente
     * @param descripcion descripción del antecedente
     * @param fecha fecha del antecedente
     */
    public AntecedenteClinico {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(pacienteId, "pacienteId");
        Objects.requireNonNull(descripcion, "descripcion");
        Objects.requireNonNull(fecha, "fecha");
    }
}
