package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;

/**
 * Pruebas de los métodos de alta y validación de la lista de espera (CU-15).
 */
class ListaEsperaAgregarTest extends ListaEsperaServiceTestBase {

    @Test
    void soloElRolAdministrativoPuedeGestionarLaLista() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPendientes(medico, null));
        assertThrows(AccesoDenegado.class,
                () -> servicio.agregar(null, solicitud.getId(), citaPendiente.getId(), null));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void registraUnaEntradaEnEsperaYAudita() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), Prioridad.URGENTE);

        assertNotNull(entrada.getId());
        assertEquals(EstadoListaEspera.EN_ESPERA, entrada.getEstado());
        assertEquals(Prioridad.URGENTE, entrada.getPrioridad());
        assertEquals(paciente, entrada.getPaciente());
        assertEquals(solicitud, entrada.getSolicitud());
        assertEquals(tipoPrueba, entrada.getTipoPrueba());
        assertEquals(citaPendiente.getId(), entrada.getCitaId());
        assertNotNull(entrada.getFechaEntrada());
        assertNull(entrada.getFechaAsignacion());
        assertEquals(1, auditoria.getEventos().size());
        assertTrue(auditoria.getEventos().get(0).contains("adm-1"));
        assertTrue(auditoria.getEventos().get(0).contains("ALTA_LISTA_ESPERA"));
    }

    @Test
    void sinPrioridadUsaLaDeLaSolicitud() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), null);

        assertEquals(Prioridad.ORDINARIA, entrada.getPrioridad());
    }

    @Test
    void rechazaPrioridadesNoAdmitidas() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), citaPendiente.getId(),
                        Prioridad.BAJA));

        assertTrue(listaEsperaRepository.findAll().isEmpty());
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void evitaDuplicadosActivosPorSolicitud() {
        servicio.agregar(administrativo, solicitud.getId(), citaPendiente.getId(),
                Prioridad.URGENTE);
        Cita otraCita = citaRepository.save(nuevaCita("PENDIENTE", paciente));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), otraCita.getId(),
                        Prioridad.URGENTE));
        assertEquals(1, listaEsperaRepository.findAll().size());
    }

    @Test
    void rechazaCitaInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), 999L, null));
    }

    @Test
    void rechazaCitaNoPendiente() {
        Cita confirmada = citaRepository.save(nuevaCita("CONFIRMADA", paciente));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), confirmada.getId(), null));
    }

    @Test
    void rechazaCitaDeOtroPaciente() {
        Cita ajena = citaRepository.save(nuevaCita("PENDIENTE", otroPaciente));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), ajena.getId(), null));
    }

    @Test
    void rechazaSolicitudYCitaNulas() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, null, citaPendiente.getId(), null));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), null, null));
        assertTrue(listaEsperaRepository.findAll().isEmpty());
    }

    @Test
    void rechazaSolicitudInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.agregar(administrativo, 999L, citaPendiente.getId(), null));
    }

    @Test
    void rechazaSolicitudesSinTipoDePrueba() {
        SolicitudPrueba sinTipo = solicitudRepository.save(nuevaSolicitud(paciente,
                Prioridad.ORDINARIA, null, 210L));
        TipoPrueba tipoSinId = new TipoPrueba(null, "Sin id", null, "Sala", 15, null, false,
                false, null, Prioridad.ORDINARIA, false);
        SolicitudPrueba conTipoSinId = solicitudRepository.save(nuevaSolicitud(paciente,
                Prioridad.ORDINARIA, tipoSinId, 211L));

        assertThrows(EntidadNoEncontrada.class, () -> servicio.agregar(administrativo,
                sinTipo.getId(), citaPendiente.getId(), null));
        assertThrows(EntidadNoEncontrada.class, () -> servicio.agregar(administrativo,
                conTipoSinId.getId(), citaPendiente.getId(), null));
        assertTrue(listaEsperaRepository.findAll().isEmpty());
    }

    @Test
    void ignoraEntradasActivasSinSolicitudODeOtraSolicitud() {
        listaEsperaRepository.save(new ListaEspera(null, paciente, null, tipoPrueba,
                Prioridad.URGENTE, BASE, EstadoListaEspera.EN_ESPERA, null, 1L));
        SolicitudPrueba otraSolicitud = nuevaSolicitud(paciente, Prioridad.ORDINARIA,
                tipoPrueba, 300L);
        listaEsperaRepository.save(new ListaEspera(null, paciente, otraSolicitud, tipoPrueba,
                Prioridad.ORDINARIA, BASE, EstadoListaEspera.EN_ESPERA, null, 1L));

        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), Prioridad.PREFERENTE);

        assertEquals(solicitud.getId(), entrada.getSolicitud().getId());
        assertEquals(3, listaEsperaRepository.findAll().size());
    }

    @Test
    void validaElPacienteDeLaCitaYDeLaSolicitud() {
        Cita citaSinPaciente = citaRepository.save(new Cita(null, null, null, "PENDIENTE",
                null, doctor));
        Paciente pacienteSinId = new Paciente(null, "Sin", "Id", "000", null, "1", "x@y", "d",
                "HCX");
        Cita citaConPacienteSinId = citaRepository.save(new Cita(null, null, null, "PENDIENTE",
                pacienteSinId, doctor));
        SolicitudPrueba solicitudSinPaciente = solicitudRepository.save(nuevaSolicitud(null,
                Prioridad.ORDINARIA, tipoPrueba, 220L));
        SolicitudPrueba solicitudConPacienteSinId = solicitudRepository.save(nuevaSolicitud(
                pacienteSinId, Prioridad.ORDINARIA, tipoPrueba, 221L));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.agregar(administrativo,
                solicitud.getId(), citaSinPaciente.getId(), null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.agregar(administrativo,
                solicitud.getId(), citaConPacienteSinId.getId(), null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.agregar(administrativo,
                solicitudSinPaciente.getId(), citaPendiente.getId(), null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.agregar(administrativo,
                solicitudConPacienteSinId.getId(), citaPendiente.getId(), null));
        assertTrue(listaEsperaRepository.findAll().isEmpty());
    }
}
