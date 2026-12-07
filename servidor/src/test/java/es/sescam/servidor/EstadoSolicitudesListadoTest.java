package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudEstado;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.Paciente;

/**
 * Pruebas de listado y detalle de solicitudes (CU-08).
 */
class EstadoSolicitudesListadoTest extends EstadoSolicitudesServiceTestBase {

    @Test
    void listaSoloLasSolicitudesDelMedicoOrdenadas() {
        List<SolicitudEstado> resultado = servicio.listarMisSolicitudes(medico);

        assertEquals(5, resultado.size());
        assertEquals(paraCancelar.getId(), resultado.get(0).getSolicitudId());
        assertEquals(sinPaciente.getId(), resultado.get(resultado.size() - 1).getSolicitudId());
        assertTrue(resultado.stream().noneMatch(
                s -> otraRealizada.getId().equals(s.getSolicitudId())));
        SolicitudEstado primera = resultado.stream()
                .filter(s -> pendiente.getId().equals(s.getSolicitudId()))
                .findFirst().orElseThrow();
        assertEquals(citaOcupada.getId(), primera.getCitaId());
        assertEquals(lunes, primera.getFechaCita());
        assertEquals(java.time.LocalTime.of(8, 0), primera.getHoraCita());
        assertEquals("CONFIRMADA", primera.getEstadoCita());
        SolicitudEstado sinDatos = resultado.stream()
                .filter(s -> sinPaciente.getId().equals(s.getSolicitudId()))
                .findFirst().orElseThrow();
        assertNull(sinDatos.getPacienteId());
        assertNull(sinDatos.getTipoPruebaId());
        assertNull(sinDatos.getTipoPruebaNombre());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|LECTURA")));
    }

    @Test
    void devuelveVacioParaUnMedicoSinSolicitudes() {
        assertTrue(servicio.listarMisSolicitudes(medicoTercero).isEmpty());
    }

    @Test
    void rechazaUsuariosNoMedicosOSinDni() {
        assertThrows(AccesoDenegado.class, () -> servicio.listarMisSolicitudes(medicoSinDni));
        assertThrows(AccesoDenegado.class, () -> servicio.listarMisSolicitudes(pacienteUser));
        assertThrows(AccesoDenegado.class, () -> servicio.listarMisSolicitudes(null));
    }

    @Test
    void obtieneDetallePropioYRechazaElAjeno() {
        SolicitudEstado detalle = servicio.obtenerDetalle(medico, pendiente.getId());
        assertEquals(pendiente.getId(), detalle.getSolicitudId());
        assertEquals("Paciente Demo", detalle.getPacienteNombre());

        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(medico, otraRealizada.getId()));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerDetalle(medico, null));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.obtenerDetalle(medico, 999L));
    }

    @Test
    void cubreCitasSinHoraYRegistrosSinCita() {
        citas.save(new es.sescam.servidor.model.Cita(null, lunes, null, "CONFIRMADA", pacienteUno, doctor));
        registros.save(new es.sescam.servidor.model.RegistroRealizacion(null, null, informada.getId(),
                pacienteUno.getId(), "REALIZADA", java.time.Instant.now(), null));

        List<SolicitudEstado> resultado = servicio.listarMisSolicitudes(medico);
        SolicitudEstado informadaDto = resultado.stream()
                .filter(s -> informada.getId().equals(s.getSolicitudId()))
                .findFirst().orElseThrow();
        assertNull(informadaDto.getCitaId());

        es.sescam.servidor.model.HuecoAgenda agenda = servicio.listarDisponibilidadAgenda(medico, lunes, lunes).get(0);
        assertEquals(2, agenda.getSlotsOcupados());
    }

    @Test
    void cubreSolicitudSinDoctorYPacienteSinNombre() {
        Paciente sinNombre = new Paciente();
        sinNombre.setId(9L);
        sinNombre.setDni("00000009Z");
        SolicitudPrueba sinNombreSolicitud = solicitud(doctor, sinNombre,
                EstadoSolicitud.PENDIENTE, "2026-11-30T09:00:00Z", Prioridad.ORDINARIA);
        SolicitudPrueba sinDoctor = solicitud(null, pacienteUno, EstadoSolicitud.PENDIENTE,
                "2026-11-30T10:00:00Z", Prioridad.ORDINARIA);

        SolicitudEstado dto = servicio.listarMisSolicitudes(medico).stream()
                .filter(s -> sinNombreSolicitud.getId().equals(s.getSolicitudId()))
                .findFirst().orElseThrow();
        assertEquals("", dto.getPacienteNombre());
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(medico, sinDoctor.getId()));
    }
}
