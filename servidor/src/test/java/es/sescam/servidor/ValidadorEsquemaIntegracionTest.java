package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.integracion.MensajeIntegracion;
import es.sescam.servidor.integracion.ResultadoValidacion;
import es.sescam.servidor.integracion.TipoMensajeIntegracion;
import es.sescam.servidor.integracion.ValidadorEsquemaDICOM;
import es.sescam.servidor.integracion.ValidadorEsquemaFHIR;
import es.sescam.servidor.integracion.ValidadorEsquemaHL7;
import es.sescam.servidor.integracion.ValidadorEsquemaIntegracionCompuesto;

/**
 * Pruebas de contrato de los validadores de esquema HL7, FHIR y DICOM (CU-20,
 * RNF-FUN-02).
 */
class ValidadorEsquemaIntegracionTest {

    private static final String HL7_VALIDO = "MSH|^~\\&|RADIO|SESCAM|HCE|SESCAM|20261201111200"
            + "||ORM^O01|MSG-1|P|2.5.1\r\n"
            + "PID|1||00000001A||Lopez^Ana\r\n"
            + "ORC|NW|1\r\n"
            + "OBR|1|1|1|Radiografia|||||||||||||||1\r\n";

    private static final String FHIR_PACIENTE_VALIDO = "{\"resourceType\":\"Patient\",\"id\":\"1\","
            + "\"identifier\":[{\"system\":\"urn:sescam:dni\",\"value\":\"00000001A\"}],"
            + "\"name\":[{\"family\":\"Lopez\",\"given\":[\"Ana\"]}],"
            + "\"birthDate\":\"1990-01-01\"}";

    private static final String DICOM_VALIDO = "StudyInstanceUID=1.2.3;SeriesInstanceUID=1.2.3.4;"
            + "SOPInstanceUID=1.2.3.4.5;Modality=RX";

    @Test
    void aceptaMensajesConformesConCadaEsquema() {
        ValidadorEsquemaIntegracionCompuesto compuesto = new ValidadorEsquemaIntegracionCompuesto();

        assertTrue(compuesto.validar(new MensajeIntegracion(TipoMensajeIntegracion.HL7, "2.5.1",
                HL7_VALIDO)).valido());
        assertTrue(compuesto.validar(new MensajeIntegracion(TipoMensajeIntegracion.FHIR, "R4",
                FHIR_PACIENTE_VALIDO)).valido());
        assertTrue(compuesto.validar(new MensajeIntegracion(TipoMensajeIntegracion.DICOM, "2024e",
                DICOM_VALIDO)).valido());
    }

    @Test
    void rechazaHl7SinCabeceraPacienteUOrden() {
        ValidadorEsquemaHL7 validador = new ValidadorEsquemaHL7();

        ResultadoValidacion sinMsh = validador.validar(new MensajeIntegracion(
                TipoMensajeIntegracion.HL7, "2.5.1", "PID|1||00000001A||Lopez^Ana\r\n"));
        ResultadoValidacion sinPid = validador.validar(new MensajeIntegracion(
                TipoMensajeIntegracion.HL7, "2.5.1",
                "MSH|^~\\&|RADIO|SESCAM|HCE|SESCAM|20261201111200||ORM^O01|MSG-1|P|2.5.1\r\n"
                        + "ORC|NW|1\r\n"));
        ResultadoValidacion sinOrden = validador.validar(new MensajeIntegracion(
                TipoMensajeIntegracion.HL7, "2.5.1",
                "MSH|^~\\&|RADIO|SESCAM|HCE|SESCAM|20261201111200||ORM^O01|MSG-1|P|2.5.1\r\n"
                        + "PID|1||00000001A||Lopez^Ana\r\n"));

        assertFalse(sinMsh.valido());
        assertFalse(sinPid.valido());
        assertFalse(sinOrden.valido());
    }

    @Test
    void rechazaVersionesNoAdmitidas() {
        ValidadorEsquemaHL7 hl7 = new ValidadorEsquemaHL7();
        ValidadorEsquemaFHIR fhir = new ValidadorEsquemaFHIR();
        ValidadorEsquemaDICOM dicom = new ValidadorEsquemaDICOM();

        assertFalse(hl7.validar(new MensajeIntegracion(TipoMensajeIntegracion.HL7, "2.3",
                HL7_VALIDO)).valido());
        assertFalse(fhir.validar(new MensajeIntegracion(TipoMensajeIntegracion.FHIR, "STU3",
                FHIR_PACIENTE_VALIDO)).valido());
        assertFalse(dicom.validar(new MensajeIntegracion(TipoMensajeIntegracion.DICOM, "1993",
                DICOM_VALIDO)).valido());
    }

    @Test
    void rechazaFhirQueNoEsObjetoOSinRecursoObligatorio() {
        ValidadorEsquemaFHIR validador = new ValidadorEsquemaFHIR();

        assertFalse(validador.validar(new MensajeIntegracion(TipoMensajeIntegracion.FHIR, "R4",
                "[1,2,3]")).valido());
        assertFalse(validador.validar(new MensajeIntegracion(TipoMensajeIntegracion.FHIR, "R4",
                "{\"id\":\"1\"}")).valido());
        assertFalse(validador.validar(new MensajeIntegracion(TipoMensajeIntegracion.FHIR, "R4",
                "{\"resourceType\":\"DiagnosticReport\",\"id\":\"1\"}")).valido());
    }

    @Test
    void rechazaDicomSinAtributosObligatorios() {
        ValidadorEsquemaDICOM validador = new ValidadorEsquemaDICOM();

        ResultadoValidacion incompleto = validador.validar(new MensajeIntegracion(
                TipoMensajeIntegracion.DICOM, "2024e", "StudyInstanceUID=1.2.3;Modality=RX"));

        assertFalse(incompleto.valido());
        assertTrue(incompleto.errores().stream().anyMatch(error -> error.contains("SeriesInstanceUID")));
    }

    @Test
    void rechazaMensajeDeTipoDistintoAlValidador() {
        assertFalse(new ValidadorEsquemaHL7().validar(new MensajeIntegracion(
                TipoMensajeIntegracion.DICOM, "2024e", DICOM_VALIDO)).valido());
        assertFalse(new ValidadorEsquemaFHIR().validar(new MensajeIntegracion(
                TipoMensajeIntegracion.HL7, "2.5.1", HL7_VALIDO)).valido());
        assertFalse(new ValidadorEsquemaDICOM().validar(new MensajeIntegracion(
                TipoMensajeIntegracion.FHIR, "R4", FHIR_PACIENTE_VALIDO)).valido());
    }
}
