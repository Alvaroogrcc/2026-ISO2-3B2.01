package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;

/**
 * Pruebas del modelo de entradas de la lista de espera (CU-15).
 */
class ListaEsperaTest {

    private static final Instant ENTRADA = Instant.parse("2026-11-20T08:00:00Z");
    private static final Instant ASIGNACION = Instant.parse("2026-11-21T09:30:00Z");

    @Test
    void elConstructorVacioCreaUnaEntradaSinDatos() {
        ListaEspera entrada = new ListaEspera();

        assertNull(entrada.getId());
        assertNull(entrada.getPaciente());
        assertNull(entrada.getSolicitud());
        assertNull(entrada.getTipoPrueba());
        assertNull(entrada.getPrioridad());
        assertNull(entrada.getFechaEntrada());
        assertNull(entrada.getEstado());
        assertNull(entrada.getFechaAsignacion());
        assertNull(entrada.getCitaId());
    }

    @Test
    void losAccesoresGuardanYDevuelvenTodosLosDatos() {
        Paciente paciente = new Paciente(1L, "Ana", "Lopez", "123", LocalDate.of(1980, 1, 1),
                "600", "a@b", "dir", "HC1");
        Doctor doctor = new Doctor(2L, "Marta", "Ruiz", "789", "C1", "Radio", "700", "m@b");
        TipoPrueba tipoPrueba = new TipoPrueba(10L, "Radiografía", null, "Sala", 15, null,
                false, false, null, Prioridad.ORDINARIA, false);
        SolicitudPrueba solicitud = new SolicitudPrueba(100L, ENTRADA, Prioridad.ORDINARIA,
                "Indicación", "Justificación", null, paciente, doctor, tipoPrueba, false, null,
                false, false, "v1", "medico");

        ListaEspera entrada = new ListaEspera();
        entrada.setId(5L);
        entrada.setPaciente(paciente);
        entrada.setSolicitud(solicitud);
        entrada.setTipoPrueba(tipoPrueba);
        entrada.setPrioridad(Prioridad.URGENTE);
        entrada.setFechaEntrada(ENTRADA);
        entrada.setEstado(EstadoListaEspera.EN_ESPERA);
        entrada.setFechaAsignacion(ASIGNACION);
        entrada.setCitaId(30L);

        assertEquals(5L, entrada.getId());
        assertSame(paciente, entrada.getPaciente());
        assertSame(solicitud, entrada.getSolicitud());
        assertSame(tipoPrueba, entrada.getTipoPrueba());
        assertEquals(Prioridad.URGENTE, entrada.getPrioridad());
        assertEquals(ENTRADA, entrada.getFechaEntrada());
        assertEquals(EstadoListaEspera.EN_ESPERA, entrada.getEstado());
        assertEquals(ASIGNACION, entrada.getFechaAsignacion());
        assertEquals(30L, entrada.getCitaId());
    }

    @Test
    void elConstructorConDatosAsignaTodosLosCampos() {
        Paciente paciente = new Paciente(1L, "Ana", "Lopez", "123", null, "600", "a@b", "dir",
                "HC1");
        TipoPrueba tipoPrueba = new TipoPrueba(10L, "Radiografía", null, "Sala", 15, null,
                false, false, null, Prioridad.PREFERENTE, false);

        ListaEspera entrada = new ListaEspera(7L, paciente, null, tipoPrueba,
                Prioridad.PREFERENTE, ENTRADA, EstadoListaEspera.ASIGNADA, ASIGNACION, 30L);

        assertEquals(7L, entrada.getId());
        assertSame(paciente, entrada.getPaciente());
        assertNull(entrada.getSolicitud());
        assertSame(tipoPrueba, entrada.getTipoPrueba());
        assertEquals(Prioridad.PREFERENTE, entrada.getPrioridad());
        assertEquals(ENTRADA, entrada.getFechaEntrada());
        assertEquals(EstadoListaEspera.ASIGNADA, entrada.getEstado());
        assertEquals(ASIGNACION, entrada.getFechaAsignacion());
        assertEquals(30L, entrada.getCitaId());
    }
}
