package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EstadoInforme;
import es.sescam.servidor.model.EstadoNotificacion;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.TipoNotificacion;

/**
 * Pruebas de {@link es.sescam.servidor.service.NotificacionServiceImpl#notificarInformeDisponible}
 * (CU-02).
 */
class NotificacionInformeDisponibleTest extends NotificacionServiceTestBase {

    @Test
    void generaLaNotificacionYAudita() {
        Notificacion notificacion = servicio.notificarInformeDisponible(medico, informe.getId());

        assertEquals(TipoNotificacion.INFORME_DISPONIBLE, notificacion.getTipo());
        assertEquals(paciente.getEmail(), notificacion.getDestinatario());
        assertEquals(informe.getId(), notificacion.getReferenciaId());
        assertEquals(EstadoNotificacion.ENVIADA, notificacion.getEstado());
        assertTrue(notificacion.getMensaje().contains("informe"));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("INFORME_DISPONIBLE")));
    }

    @Test
    void permiteAlPersonalAdministrativo() {
        assertEquals(EstadoNotificacion.ENVIADA, servicio.notificarInformeDisponible(
                administrativo, informe.getId()).getEstado());
    }

    @Test
    void rechazaIdentificadoresYRolesNoValidos() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.notificarInformeDisponible(medico, null));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.notificarInformeDisponible(medico, 999L));
        assertThrows(AccesoDenegado.class,
                () -> servicio.notificarInformeDisponible(administradorSistema, informe.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.notificarInformeDisponible(null, informe.getId()));
    }

    @Test
    void rechazaInformeSinPaciente() {
        InformeClinico sinPaciente = informeRepository.save(new InformeClinico(null, Instant.now(),
                "Contenido", "Conclusión", EstadoInforme.BORRADOR, solicitudConPreparacion, null,
                doctor));

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.notificarInformeDisponible(medico, sinPaciente.getId()));
    }

    @Test
    void rechazaInformeConPacienteSinIdentificador() {
        Paciente sinId = new Paciente();
        InformeClinico guardado = informeRepository.save(new InformeClinico(null, Instant.now(),
                "Contenido", "Conclusión", EstadoInforme.BORRADOR, solicitudConPreparacion, sinId,
                doctor));

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.notificarInformeDisponible(medico, guardado.getId()));
    }
}
