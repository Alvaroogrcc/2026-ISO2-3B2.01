package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.HuecoAgenda;

/**
 * Pruebas de disponibilidad de agenda y validación de horarios (CU-08).
 */
class EstadoSolicitudesAgendaTest extends EstadoSolicitudesServiceTestBase {

    @Test
    void calculaLaDisponibilidadDeLaAgenda() {
        List<HuecoAgenda> disponibilidad =
                servicio.listarDisponibilidadAgenda(medico, lunes, lunes.plusDays(2));

        assertEquals(2, disponibilidad.size());
        HuecoAgenda lunesAgenda = disponibilidad.get(0);
        assertEquals(lunes, lunesAgenda.getFecha());
        assertEquals(4, lunesAgenda.getSlotsTotales());
        assertEquals(2, lunesAgenda.getSlotsOcupados());
        assertEquals(2, lunesAgenda.getSlotsLibres());
        assertEquals(List.of(LocalTime.of(9, 0), LocalTime.of(9, 30)),
                lunesAgenda.getHorasLibres());
        HuecoAgenda miercolesAgenda = disponibilidad.get(1);
        assertEquals(LocalTime.of(9, 0), miercolesAgenda.getHoraInicio());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|LECTURA_AGENDA")));
    }

    @Test
    void agendaSinHorarioDevuelveVacio() {
        assertTrue(servicio.listarDisponibilidadAgenda(medico,
                LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 3)).isEmpty());
    }

    @Test
    void agendaRechazaPeriodoInvalido() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico, null, lunes));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico, lunes, null));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico, lunes.plusDays(1), lunes));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -5})
    void horarioConDuracionInvalidaLanzaValidacion(int duracion) {
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.TUESDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), duracion, true));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico,
                        LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1)));
    }

    @Test
    void horarioSinHoraInicioLanzaValidacion() {
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.THURSDAY,
                null, LocalTime.of(10, 0), 30, true));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico,
                        LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 3)));
    }

    @Test
    void horarioSinHoraFinLanzaValidacion() {
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.FRIDAY,
                LocalTime.of(9, 0), null, 30, true));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico,
                        LocalDate.of(2026, 12, 4), LocalDate.of(2026, 12, 4)));
    }

    @Test
    void horarioSinDuracionLanzaValidacion() {
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.SATURDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), null, true));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico,
                        LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 5)));
    }

    @Test
    void horarioConInicioPosteriorLanzaValidacion() {
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.SUNDAY,
                LocalTime.of(10, 0), LocalTime.of(9, 0), 30, true));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico,
                        LocalDate.of(2026, 12, 6), LocalDate.of(2026, 12, 6)));
    }
}
