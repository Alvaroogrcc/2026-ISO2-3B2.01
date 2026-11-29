package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.CanalNotificacion;
import es.sescam.servidor.model.EstadoNotificacion;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.TipoNotificacion;
import es.sescam.servidor.repository.NotificacionRepositoryMemoria;

/**
 * Pruebas del repositorio en memoria de notificaciones (CU-02).
 */
class NotificacionRepositoryMemoriaTest {

    private NotificacionRepositoryMemoria repositorio;
    private Paciente paciente;
    private Paciente otroPaciente;

    @BeforeEach
    void setUp() {
        repositorio = new NotificacionRepositoryMemoria();
        paciente = new Paciente(1L, "Ana", "Lopez", "123", null, "600", "a@b", "dir", "HC1");
        otroPaciente = new Paciente(2L, "Luis", "Gomez", "456", null, "601", "l@b", "dir", "HC2");
    }

    @Test
    void asignaIdentificadoresYSustituyeNotificacionesExistentes() {
        Notificacion primera = repositorio.save(notificacion(paciente, EstadoNotificacion.ENVIADA));
        Notificacion segunda = repositorio.save(notificacion(paciente, EstadoNotificacion.FALLIDA));

        assertEquals(1L, primera.getId());
        assertEquals(2L, segunda.getId());

        primera.setError("actualizado");
        assertSame(primera, repositorio.save(primera));
        assertEquals("actualizado", repositorio.findById(primera.getId()).orElseThrow().getError());

        Notificacion conId = new Notificacion();
        conId.setId(10L);
        repositorio.save(conId);
        assertEquals(11L, repositorio.save(notificacion(paciente, EstadoNotificacion.PENDIENTE))
                .getId());
    }

    @Test
    void findAllOrdenaPorIdentificador() {
        Notificacion segunda = new Notificacion();
        segunda.setId(2L);
        Notificacion primera = new Notificacion();
        primera.setId(1L);
        repositorio.save(segunda);
        repositorio.save(primera);

        assertEquals(List.of(1L, 2L),
                repositorio.findAll().stream().map(Notificacion::getId).toList());
    }

    @Test
    void buscaPorIdentificadorYDevuelveVacioParaValoresNoValidos() {
        Notificacion guardada = repositorio.save(notificacion(paciente,
                EstadoNotificacion.ENVIADA));

        assertEquals(guardada, repositorio.findById(guardada.getId()).orElseThrow());
        assertEquals("Asunto", guardada.getAsunto());
        assertTrue(repositorio.findById(null).isEmpty());
        assertTrue(repositorio.findById(999L).isEmpty());
    }

    @Test
    void buscaPorPacienteYEstadoFiltrandoCorrectamente() {
        Notificacion enviada = repositorio.save(notificacion(paciente, EstadoNotificacion.ENVIADA));
        Notificacion fallida = repositorio.save(notificacion(paciente, EstadoNotificacion.FALLIDA));
        repositorio.save(notificacion(otroPaciente, EstadoNotificacion.FALLIDA));

        assertEquals(List.of(enviada.getId(), fallida.getId()),
                repositorio.findByPacienteId(paciente.getId()).stream()
                        .map(Notificacion::getId).toList());
        assertEquals(2, repositorio.findByEstado(EstadoNotificacion.FALLIDA).size());
        assertEquals(List.of(fallida.getId()),
                repositorio.findByEstado(EstadoNotificacion.FALLIDA).stream()
                        .filter(notificacion -> notificacion.getPaciente() == paciente)
                        .map(Notificacion::getId).toList());
        assertTrue(repositorio.findByPacienteId(null).isEmpty());
        assertTrue(repositorio.findByEstado(null).isEmpty());
        assertTrue(repositorio.findByPacienteId(999L).isEmpty());
    }

    @Test
    void ignoraNotificacionesSinPacienteEnLaBusquedaPorPaciente() {
        Notificacion sinPaciente = new Notificacion();
        sinPaciente.setEstado(EstadoNotificacion.ENVIADA);
        repositorio.save(sinPaciente);

        assertTrue(repositorio.findByPacienteId(paciente.getId()).isEmpty());
        assertEquals(1, repositorio.findByEstado(EstadoNotificacion.ENVIADA).size());
    }

    @Test
    void rechazaNotificacionesNulas() {
        assertThrows(IllegalArgumentException.class, () -> repositorio.save(null));
    }

    private Notificacion notificacion(Paciente destinatario, EstadoNotificacion estado) {
        return new Notificacion(null, destinatario, TipoNotificacion.RECORDATORIO_CITA,
                CanalNotificacion.EMAIL, destinatario.getEmail(), "Asunto", "Mensaje",
                Instant.now(), null, estado, 0, 1L, null);
    }
}
