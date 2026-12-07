package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.CanalNotificacion;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoInforme;
import es.sescam.servidor.model.EstadoNotificacion;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoNotificacion;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepository;

/**
 * Pruebas de {@link es.sescam.servidor.service.NotificacionServiceImpl#enviarPreparacion}
 * (CU-02).
 */
class NotificacionPreparacionTest extends NotificacionServiceTestBase {

    @Test
    void notificaAlPacienteYAudita() {
        Notificacion notificacion = servicio.enviarPreparacion(medico,
                solicitudConPreparacion.getId());

        assertEquals(TipoNotificacion.PREPARACION_PRUEBA, notificacion.getTipo());
        assertEquals(CanalNotificacion.EMAIL, notificacion.getCanal());
        assertEquals(paciente.getEmail(), notificacion.getDestinatario());
        assertEquals(solicitudConPreparacion.getId(), notificacion.getReferenciaId());
        assertEquals(EstadoNotificacion.ENVIADA, notificacion.getEstado());
        assertTrue(notificacion.getMensaje().contains("Ayuno de 6 horas"));
        assertEquals(1, notificacionRepository.findAll().size());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("PREPARACION")));
    }

    @Test
    void permiteAlPersonalAdministrativo() {
        assertEquals(EstadoNotificacion.ENVIADA,
                servicio.enviarPreparacion(administrativo, solicitudConPreparacion.getId())
                        .getEstado());
    }

    @Test
    void rechazaSolicitudSinPreparacionInexistenteONula() {
        SolicitudPrueba conPreparacionEnBlanco = solicitudRepository.save(solicitud(paciente,
                new TipoPrueba(13L, "TAC", null, "Sala", 30, "   ", false, false, null,
                        Prioridad.ORDINARIA, false), "   "));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarPreparacion(medico, solicitudSinPreparacion.getId()));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarPreparacion(medico, conPreparacionEnBlanco.getId()));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarPreparacion(medico, null));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.enviarPreparacion(medico, 999L));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void rechazaSolicitudSinPaciente() {
        SolicitudPrueba sinPaciente = solicitud(null, new TipoPrueba(12L, "TAC", null, "Sala",
                30, "Ayuno", false, false, null, Prioridad.ORDINARIA, false), "Ayuno");
        SolicitudPrueba guardada = solicitudRepository.save(sinPaciente);

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.enviarPreparacion(medico, guardada.getId()));
    }

    @Test
    void rechazaSolicitudConPacienteSinIdentificador() {
        Paciente sinId = new Paciente();
        sinId.setEmail("sinid@example.invalid");
        SolicitudPrueba guardada = solicitudRepository.save(solicitud(sinId,
                new TipoPrueba(14L, "TAC", null, "Sala", 30, "Ayuno", false, false, null,
                        Prioridad.ORDINARIA, false), "Ayuno"));

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.enviarPreparacion(medico, guardada.getId()));
    }

    @Test
    void requiereRolMedicoOAdministrativo() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.enviarPreparacion(administradorSistema,
                        solicitudConPreparacion.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.enviarPreparacion(usuarioPaciente,
                        solicitudConPreparacion.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.enviarPreparacion(null, solicitudConPreparacion.getId()));
    }
}
