package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Prioridad;

/**
 * Pruebas de los métodos de búsqueda de huecos y asignación de la lista de espera (CU-15).
 */
class ListaEsperaHuecosYAsignacionTest extends ListaEsperaServiceTestBase {

    @Test
    void buscarHuecoSinHorarioActivoLanzaEntidadNoEncontrada() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.buscarHueco(administrativo, doctor.getId(), LUNES));
    }

    @Test
    void buscarHuecoDevuelveElPrimerSlotLibreYAudita() {
        guardarHorario();

        Optional<LocalTime> hueco = servicio.buscarHueco(administrativo, doctor.getId(), LUNES);

        assertEquals(Optional.of(LocalTime.of(9, 0)), hueco);
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("CONSULTA_HUECO")));
    }

    @Test
    void buscarHuecoIgnoraLasCitasCanceladas() {
        guardarHorario();
        citaRepository.save(new Cita(null, LUNES, LocalTime.of(9, 0), "CANCELADA", paciente,
                doctor));

        assertEquals(Optional.of(LocalTime.of(9, 0)),
                servicio.buscarHueco(administrativo, doctor.getId(), LUNES));
    }

    @Test
    void buscarHuecoSaltaLosSlotsOcupados() {
        guardarHorario();
        citaRepository.save(new Cita(null, LUNES, LocalTime.of(9, 0), "CONFIRMADA", paciente,
                doctor));

        assertEquals(Optional.of(LocalTime.of(9, 30)),
                servicio.buscarHueco(administrativo, doctor.getId(), LUNES));
    }

    @Test
    void buscarHuecoDevuelveVacioCuandoNoQuedanSlots() {
        guardarHorario();
        for (LocalTime hora : List.of(LocalTime.of(9, 0), LocalTime.of(9, 30),
                LocalTime.of(10, 0), LocalTime.of(10, 30))) {
            citaRepository.save(new Cita(null, LUNES, hora, "PENDIENTE", paciente, doctor));
        }

        assertTrue(servicio.buscarHueco(administrativo, doctor.getId(), LUNES).isEmpty());
    }

    @Test
    void buscarHuecoRechazaHorariosMalConfigurados() {
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY, null,
                LocalTime.of(11, 0), 30, true));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.TUESDAY,
                LocalTime.of(9, 0), null, 30, true));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.WEDNESDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), null, true));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.THURSDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), 0, true));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.FRIDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), -5, true));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.SATURDAY,
                LocalTime.of(11, 0), LocalTime.of(9, 0), 30, true));

        for (int dia = 0; dia < 6; dia++) {
            var fecha = LUNES.plusDays(dia);
            assertThrows(ValidacionIncorrecta.class,
                    () -> servicio.buscarHueco(administrativo, doctor.getId(), fecha),
                    "El horario del día " + fecha + " debería rechazarse");
        }
    }

    @Test
    void buscarHuecoEligeElHorarioQueEmpiezaAntes() {
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(10, 0), LocalTime.of(12, 0), 30, true));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), 30, true));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.TUESDAY,
                LocalTime.of(8, 0), LocalTime.of(10, 0), 30, true));

        assertEquals(Optional.of(LocalTime.of(9, 0)),
                servicio.buscarHueco(administrativo, doctor.getId(), LUNES));
    }

    @Test
    void buscarHuecoIgnoraLasCitasSinHora() {
        guardarHorario();
        citaRepository.save(new Cita(null, LUNES, null, "PENDIENTE", paciente, doctor));

        assertEquals(Optional.of(LocalTime.of(9, 0)),
                servicio.buscarHueco(administrativo, doctor.getId(), LUNES));
    }

    @Test
    void asignarSiguienteSinEntradasLanzaEntidadNoEncontrada() {
        guardarHorario();

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.asignarSiguiente(administrativo, tipoPrueba.getId(), doctor.getId(),
                        LUNES));
    }

    @Test
    void asignarSiguienteSinHuecoLanzaValidacionYNoConfirmaLaCita() {
        guardarHorario();
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), Prioridad.URGENTE);
        for (LocalTime hora : List.of(LocalTime.of(9, 0), LocalTime.of(9, 30),
                LocalTime.of(10, 0), LocalTime.of(10, 30))) {
            citaRepository.save(new Cita(null, LUNES, hora, "PENDIENTE", paciente, doctor));
        }

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.asignarSiguiente(administrativo, tipoPrueba.getId(), doctor.getId(),
                        LUNES));
        assertEquals(0, citaService.llamadas);
        assertEquals(EstadoListaEspera.EN_ESPERA,
                listaEsperaRepository.findById(entrada.getId()).orElseThrow().getEstado());
    }

    @Test
    void asignarSiguienteMarcaAsignadaConfirmaLaCitaYAudita() {
        guardarHorario();
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), Prioridad.URGENTE);

        ListaEspera asignada = servicio.asignarSiguiente(administrativo, tipoPrueba.getId(),
                doctor.getId(), LUNES);

        assertEquals(EstadoListaEspera.ASIGNADA, asignada.getEstado());
        assertNotNull(asignada.getFechaAsignacion());
        assertEquals(1, citaService.llamadas);
        assertEquals(citaPendiente.getId(), citaService.ultimoCitaId);
        assertEquals(LUNES, citaService.ultimaFecha);
        assertEquals(LocalTime.of(9, 0), citaService.ultimaHora);
        assertEquals(administrativo, citaService.ultimoUsuario);
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("ASIGNACION")));
        assertTrue(servicio.listarPendientes(administrativo, null).stream()
                .noneMatch(pendiente -> pendiente.getId().equals(entrada.getId())));
    }

    @Test
    void asignarSiguienteRechazaTipoDePruebaAgendaYEntradaSinCita() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.asignarSiguiente(administrativo,
                null, doctor.getId(), LUNES));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.asignarSiguiente(administrativo,
                tipoPrueba.getId(), null, LUNES));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.asignarSiguiente(administrativo,
                tipoPrueba.getId(), doctor.getId(), null));

        guardarHorario();
        listaEsperaRepository.save(new ListaEspera(null, paciente, solicitud, tipoPrueba,
                Prioridad.URGENTE, BASE, EstadoListaEspera.EN_ESPERA, null, null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.asignarSiguiente(administrativo,
                tipoPrueba.getId(), doctor.getId(), LUNES));
        assertEquals(0, citaService.llamadas);
    }

    @Test
    void asignarSiguienteOrdenaAlFinalLasPrioridadesDesconocidas() {
        guardarHorario();
        listaEsperaRepository.save(new ListaEspera(null, paciente, solicitud, tipoPrueba,
                Prioridad.BAJA, BASE, EstadoListaEspera.EN_ESPERA, null, 50L));
        listaEsperaRepository.save(new ListaEspera(null, paciente, solicitud, tipoPrueba,
                Prioridad.ORDINARIA, BASE.plusSeconds(5), EstadoListaEspera.EN_ESPERA, null, 60L));

        ListaEspera asignada = servicio.asignarSiguiente(administrativo, tipoPrueba.getId(),
                doctor.getId(), LUNES);

        assertEquals(EstadoListaEspera.ASIGNADA, asignada.getEstado());
        assertEquals(60L, asignada.getCitaId());
        assertEquals(60L, citaService.ultimoCitaId);
    }
}
