package es.sescam.servidor.integracion;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Implementación stub del proveedor de antecedentes de la HCE (CU-20).
 * <p>
 * Devuelve antecedentes ficticios y permite programar fallos para probar la
 * política de reintentos. No realiza llamadas de red: la integración real con
 * HL7/FHIR sustituirá este stub.
 * </p>
 */
public class ProveedorAntecedentesHCEStub implements ProveedorAntecedentesHCE {

    private final List<AntecedenteClinico> antecedentes;
    private int fallosRestantes;

    /**
     * Crea el stub con antecedentes de demostración.
     */
    public ProveedorAntecedentesHCEStub() {
        this(List.of(
                new AntecedenteClinico(1L, 1L, "Alergia ficticia a contraste yodado",
                        Instant.parse("2024-01-10T09:00:00Z")),
                new AntecedenteClinico(2L, 1L, "Intervención ficticia de rodilla",
                        Instant.parse("2023-06-18T12:30:00Z"))));
    }

    /**
     * Crea el stub con una lista de antecedentes.
     *
     * @param antecedentes antecedentes que devolverá el stub
     */
    public ProveedorAntecedentesHCEStub(List<AntecedenteClinico> antecedentes) {
        this.antecedentes = List.copyOf(Objects.requireNonNull(antecedentes, "antecedentes"));
    }

    /**
     * Programa los próximos fallos simulados.
     *
     * @param fallos número de llamadas que fallarán antes de responder
     */
    public synchronized void programarFallos(int fallos) {
        this.fallosRestantes = Math.max(0, fallos);
    }

    @Override
    public synchronized List<AntecedenteClinico> obtenerAntecedentes(Long pacienteId) {
        if (pacienteId == null) {
            return List.of();
        }
        if (fallosRestantes > 0) {
            fallosRestantes--;
            throw new IllegalStateException("Fallo simulado de comunicación con la HCE");
        }
        return antecedentes.stream()
                .filter(antecedente -> antecedente.pacienteId().equals(pacienteId))
                .toList();
    }
}
