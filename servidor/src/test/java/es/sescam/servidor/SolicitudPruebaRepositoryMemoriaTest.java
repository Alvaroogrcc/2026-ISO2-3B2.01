package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;

class SolicitudPruebaRepositoryMemoriaTest {

    @Test
    void guardaBuscaYFiltraSolicitudes() {
        SolicitudPruebaRepositoryMemoria repositorio = new SolicitudPruebaRepositoryMemoria();
        SolicitudPrueba primera = solicitud(1L, EstadoSolicitud.PENDIENTE);
        SolicitudPrueba segunda = solicitud(1L, EstadoSolicitud.CITADA);
        SolicitudPrueba tercera = solicitud(2L, EstadoSolicitud.PENDIENTE);
        tercera.setId(10L);

        repositorio.save(primera);
        repositorio.save(segunda);
        repositorio.save(tercera);

        assertEquals(3, repositorio.findAll().size());
        assertSame(primera, repositorio.findById(primera.getId()).orElseThrow());
        assertEquals(2, repositorio.findByPacienteId(1L).size());
        assertEquals(1, repositorio.findByPacienteId(2L).size());
        assertEquals(2, repositorio.findByEstado(EstadoSolicitud.PENDIENTE).size());
        assertEquals(10L, tercera.getId());
    }

    @Test
    void devuelveVacioYRechazaDatosNulos() {
        SolicitudPruebaRepositoryMemoria repositorio = new SolicitudPruebaRepositoryMemoria();

        assertTrue(repositorio.findById(null).isEmpty());
        assertTrue(repositorio.findById(99L).isEmpty());
        assertTrue(repositorio.findByPacienteId(null).isEmpty());
        assertTrue(repositorio.findByEstado(null).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> repositorio.save(null));
        assertNotNull(repositorio.save(solicitud(null, null)).getId());
    }

    private SolicitudPrueba solicitud(Long pacienteId, EstadoSolicitud estado) {
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setPaciente(new Paciente(pacienteId, "Ana", "Lopez", "123", null, null, null, null, null));
        solicitud.setEstado(estado);
        solicitud.setPrioridad(Prioridad.ORDINARIA);
        return solicitud;
    }
}
