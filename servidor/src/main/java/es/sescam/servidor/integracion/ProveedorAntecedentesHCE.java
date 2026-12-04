package es.sescam.servidor.integracion;

import java.util.List;

/**
 * Contrato de consulta de antecedentes clínicos a la HCE (CU-20).
 * <p>
 * En esta iteración la implementación es un stub local. La integración real
 * sustituirá el stub por un cliente HL7/FHIR que respete el mismo contrato y
 * valide la respuesta antes de devolverla.
 * </p>
 */
public interface ProveedorAntecedentesHCE {

    /**
     * Devuelve los antecedentes clínicos de un paciente.
     *
     * @param pacienteId identificador del paciente; no puede ser {@code null}
     * @return lista de antecedentes, vacía si el paciente no tiene ninguno
     */
    List<AntecedenteClinico> obtenerAntecedentes(Long pacienteId);
}
