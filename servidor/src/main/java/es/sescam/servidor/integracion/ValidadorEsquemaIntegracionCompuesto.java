package es.sescam.servidor.integracion;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Validador que delega en el validador del tipo de mensaje (RNF-FUN-02, CU-20).
 */
public class ValidadorEsquemaIntegracionCompuesto implements ValidadorEsquemaIntegracion {

    private final Map<TipoMensajeIntegracion, ValidadorEsquemaIntegracion> validadores;

    /**
     * Crea el validador con los validadores de HL7, FHIR y DICOM.
     */
    public ValidadorEsquemaIntegracionCompuesto() {
        this(validadoresPorDefecto());
    }

    /**
     * Crea el validador con un mapa de validadores explícito.
     *
     * @param validadores validador para cada tipo de mensaje
     */
    public ValidadorEsquemaIntegracionCompuesto(
            Map<TipoMensajeIntegracion, ValidadorEsquemaIntegracion> validadores) {
        this.validadores = new EnumMap<>(TipoMensajeIntegracion.class);
        this.validadores.putAll(Objects.requireNonNull(validadores, "validadores"));
    }

    @Override
    public ResultadoValidacion validar(MensajeIntegracion mensaje) {
        Objects.requireNonNull(mensaje, "mensaje");
        ValidadorEsquemaIntegracion validador = validadores.get(mensaje.tipo());
        if (validador == null) {
            return ResultadoValidacion.incorrecto(
                    "No hay validador disponible para el tipo " + mensaje.tipo());
        }
        return validador.validar(mensaje);
    }

    private static Map<TipoMensajeIntegracion, ValidadorEsquemaIntegracion> validadoresPorDefecto() {
        Map<TipoMensajeIntegracion, ValidadorEsquemaIntegracion> validadores =
                new EnumMap<>(TipoMensajeIntegracion.class);
        validadores.put(TipoMensajeIntegracion.HL7, new ValidadorEsquemaHL7());
        validadores.put(TipoMensajeIntegracion.FHIR, new ValidadorEsquemaFHIR());
        validadores.put(TipoMensajeIntegracion.DICOM, new ValidadorEsquemaDICOM());
        return validadores;
    }
}
