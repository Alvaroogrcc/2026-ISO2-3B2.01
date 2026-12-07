package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EstadoNotificacion;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Pruebas de {@link es.sescam.servidor.service.NotificacionServiceImpl#listarPorPaciente}
 * (CU-02).
 */
class NotificacionListarPorPacienteTest extends NotificacionServiceTestBase {

    @Test
    void permiteAlPacienteConsultarSuPropioHistorico() {
        Notificacion notificacion = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.ENVIADA, 1));

        List<Notificacion> historico = servicio.listarPorPaciente(usuarioPaciente,
                paciente.getId());

        assertEquals(List.of(notificacion.getId()),
                historico.stream().map(Notificacion::getId).toList());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("LECTURA")));
    }

    @Test
    void permiteAlAdministradorConsultarCualquierPaciente() {
        notificacionRepository.save(notificacion(otroPaciente, EstadoNotificacion.ENVIADA, 1));

        assertEquals(1, servicio.listarPorPaciente(administradorSistema,
                otroPaciente.getId()).size());
    }

    @Test
    void rechazaPacienteAjenoSinDniYSinRolAutorizado() {
        Usuario pacienteDeOtro = new Usuario("pac-5", "pac5", "Pac 5", "00000002B",
                EnumSet.of(Rol.PACIENTE));

        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(pacienteAjeno, paciente.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(pacienteDeOtro, paciente.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(pacienteSinDni, paciente.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(new Usuario("pac-4", "pac4", "Pac 4",
                        "88888888X", EnumSet.of(Rol.PACIENTE)), paciente.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(medico, paciente.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(null, paciente.getId()));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void rechazaIdentificadorNulo() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarPorPaciente(usuarioPaciente, null));
    }
}
