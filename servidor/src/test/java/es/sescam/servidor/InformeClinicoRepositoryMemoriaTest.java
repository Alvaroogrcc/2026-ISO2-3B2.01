package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.repository.InformeClinicoRepositoryMemoria;

class InformeClinicoRepositoryMemoriaTest {

    @Test
    void guardaBuscaYFiltraInformes() {
        InformeClinicoRepositoryMemoria repositorio = new InformeClinicoRepositoryMemoria();
        InformeClinico primero = informe(1L, 10L);
        InformeClinico segundo = informe(1L, 11L);
        InformeClinico tercero = informe(2L, 10L);
        tercero.setId(20L);

        repositorio.save(primero);
        repositorio.save(segundo);
        repositorio.save(tercero);

        assertEquals(3, repositorio.findAll().size());
        assertSame(primero, repositorio.findById(primero.getId()).orElseThrow());
        assertEquals(2, repositorio.findByPacienteId(1L).size());
        assertEquals(2, repositorio.findBySolicitudId(10L).size());
        assertEquals(20L, tercero.getId());
    }

    @Test
    void devuelveVacioYRechazaDatosNulos() {
        InformeClinicoRepositoryMemoria repositorio = new InformeClinicoRepositoryMemoria();

        assertTrue(repositorio.findById(null).isEmpty());
        assertTrue(repositorio.findById(99L).isEmpty());
        assertTrue(repositorio.findByPacienteId(null).isEmpty());
        assertTrue(repositorio.findBySolicitudId(null).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> repositorio.save(null));
        assertEquals(1L, repositorio.save(new InformeClinico()).getId());
    }

    private InformeClinico informe(Long pacienteId, Long solicitudId) {
        InformeClinico informe = new InformeClinico();
        informe.setPaciente(new Paciente(pacienteId, "Ana", "Lopez", "123", null, null, null, null, null));
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setId(solicitudId);
        informe.setSolicitud(solicitud);
        return informe;
    }
}
