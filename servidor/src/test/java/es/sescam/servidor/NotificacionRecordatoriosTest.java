package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.CanalNotificacion;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.EstadoNotificacion;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.TipoNotificacion;
import es.sescam.servidor.repository.CitaRepository;
import es.sescam.servidor.service.NotificacionServiceImpl;

/**
 * Pruebas de {@link es.sescam.servidor.service.NotificacionServiceImpl#procesarRecordatorios}
 * (CU-02).
 */
class NotificacionRecordatoriosTest extends NotificacionServiceTestBase {

    @Test
    void notificaSoloLasCitasNoCanceladasDeLaFechaObjetivo() {
        Cita valida = citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));
        citaRepository.save(cita(OBJETIVO, "CANCELADA", paciente));
        citaRepository.save(cita(OBJETIVO.plusDays(1), "CONFIRMADA", paciente));
        Cita otra = citaRepository.save(cita(OBJETIVO, "PENDIENTE", otroPaciente));

        List<Notificacion> procesadas = servicio.procesarRecordatorios(administrativo, HOY);

        assertEquals(2, procesadas.size());
        assertEquals(2, proveedor.getEnviadas().size());
        assertEquals(2, notificacionRepository.findAll().size());
        for (Notificacion notificacion : procesadas) {
            assertEquals(TipoNotificacion.RECORDATORIO_CITA, notificacion.getTipo());
            assertEquals(CanalNotificacion.EMAIL, notificacion.getCanal());
            assertEquals(EstadoNotificacion.ENVIADA, notificacion.getEstado());
            assertEquals(1, notificacion.getIntentos());
            assertNotNull(notificacion.getFechaCreacion());
            assertNotNull(notificacion.getFechaEnvio());
            assertNull(notificacion.getError());
        }
        assertEquals(List.of(valida.getId(), otra.getId()),
                procesadas.stream().map(Notificacion::getReferenciaId).sorted().toList());
        assertTrue(procesadas.get(0).getMensaje().contains("30/11/2026"));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("RECORDATORIOS")));
    }

    @Test
    void esIdempotentePorPacienteTipoYReferencia() {
        citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));

        assertEquals(1, servicio.procesarRecordatorios(administrativo, HOY).size());
        assertTrue(servicio.procesarRecordatorios(administrativo, HOY).isEmpty());
        assertEquals(1, notificacionRepository.findAll().size());
    }

    @Test
    void soloEvitaDuplicadosExactos() {
        Cita cita = citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));
        Notificacion otroTipo = notificacion(paciente, EstadoNotificacion.PENDIENTE, 0);
        otroTipo.setTipo(TipoNotificacion.PREPARACION_PRUEBA);
        otroTipo.setReferenciaId(cita.getId());
        notificacionRepository.save(otroTipo);
        Notificacion otraReferencia = notificacion(paciente, EstadoNotificacion.PENDIENTE, 0);
        otraReferencia.setReferenciaId(999L);
        notificacionRepository.save(otraReferencia);
        Notificacion sinPaciente = new Notificacion();
        sinPaciente.setTipo(TipoNotificacion.RECORDATORIO_CITA);
        sinPaciente.setReferenciaId(cita.getId());
        notificacionRepository.save(sinPaciente);

        assertEquals(1, servicio.procesarRecordatorios(administrativo, HOY).size());
        assertEquals(4, notificacionRepository.findAll().size());
    }

    @Test
    void requiereRolAdminYFecha() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.procesarRecordatorios(medico, HOY));
        assertThrows(AccesoDenegado.class,
                () -> servicio.procesarRecordatorios(null, HOY));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.procesarRecordatorios(administrativo, null));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void permiteAlAdministradorDelSistema() {
        citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));

        assertEquals(1, servicio.procesarRecordatorios(administradorSistema, HOY).size());
    }

    @Test
    void fallaSinPoliticaActiva() {
        desactivarPoliticas();

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.procesarRecordatorios(administrativo, HOY));
    }

    @Test
    void usaTelefonoCuandoLaPoliticaEsSms() {
        configurarPolitica(1, CanalNotificacion.SMS, 3, true);
        citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));

        Notificacion notificacion = servicio.procesarRecordatorios(administrativo, HOY).get(0);

        assertEquals("600000001", notificacion.getDestinatario());
        assertEquals(CanalNotificacion.SMS, notificacion.getCanal());
    }

    @Test
    void usaIdentificadorPushCuandoLaPoliticaEsPush() {
        configurarPolitica(1, CanalNotificacion.PUSH, 3, true);
        citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));

        Notificacion notificacion = servicio.procesarRecordatorios(administrativo, HOY).get(0);

        assertEquals("paciente-" + paciente.getId(), notificacion.getDestinatario());
        assertEquals(CanalNotificacion.PUSH, notificacion.getCanal());
    }

    @Test
    void conCanalYDiasNulosUsaEmailYElDiaActual() {
        configurarPolitica(null, null, 3, true);
        citaRepository.save(cita(HOY, "CONFIRMADA", paciente));

        Notificacion notificacion = servicio.procesarRecordatorios(administrativo, HOY).get(0);

        assertEquals(CanalNotificacion.EMAIL, notificacion.getCanal());
        assertEquals(paciente.getEmail(), notificacion.getDestinatario());
    }

    @Test
    void ignoraCitasSinPacienteYSinIdentificadorDePaciente() {
        citaRepository.save(cita(OBJETIVO, "CONFIRMADA", null));
        Paciente sinId = new Paciente();
        sinId.setEmail("sinid@example.invalid");
        citaRepository.save(cita(OBJETIVO, "CONFIRMADA", sinId));

        assertTrue(servicio.procesarRecordatorios(administrativo, HOY).isEmpty());
    }

    @Test
    void ignoraElementosNulosDelRepositorioDeCitas() {
        Cita valida = citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));
        NotificacionServiceImpl servicioConCitaNula = new NotificacionServiceImpl(
                notificacionRepository, politicaRepository,
                new CitaRepositoryConNulo(citaRepository, valida), solicitudRepository,
                informeRepository, pacienteRepository, proveedor, auditoria);

        assertEquals(1, servicioConCitaNula.procesarRecordatorios(administrativo, HOY).size());
    }

    @Test
    void marcaFallidaCuandoElProveedorNoEntrega() {
        proveedor.marcarDestinoFallido(paciente.getEmail());
        citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));

        Notificacion notificacion = servicio.procesarRecordatorios(administrativo, HOY).get(0);

        assertEquals(EstadoNotificacion.FALLIDA, notificacion.getEstado());
        assertEquals(1, notificacion.getIntentos());
        assertNotNull(notificacion.getError());
        assertNull(notificacion.getFechaEnvio());
    }
}
