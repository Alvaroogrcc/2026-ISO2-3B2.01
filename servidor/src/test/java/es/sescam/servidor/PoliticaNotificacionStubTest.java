package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.CanalNotificacion;
import es.sescam.servidor.model.PoliticaNotificacion;
import es.sescam.servidor.repository.PoliticaNotificacionStub;

/**
 * Pruebas del repositorio en memoria de políticas de notificación (CU-02).
 */
class PoliticaNotificacionStubTest {

    private PoliticaNotificacionStub repositorio;

    @BeforeEach
    void setUp() {
        repositorio = new PoliticaNotificacionStub();
    }

    @Test
    void arrancaConUnaPoliticaActivaDeDemostracion() {
        List<PoliticaNotificacion> politicas = repositorio.findAll();

        assertEquals(1, politicas.size());
        PoliticaNotificacion activa = repositorio.findActiva().orElseThrow();
        assertNotNull(activa.getId());
        assertEquals("Recordatorio de cita por correo", activa.getNombre());
        assertEquals(1, activa.getDiasAntelacion());
        assertEquals(CanalNotificacion.EMAIL, activa.getCanal());
        assertEquals(3, activa.getMaxIntentos());
        assertTrue(activa.getActiva());
    }

    @Test
    void guardaYRecuperaPoliticasPorIdentificador() {
        PoliticaNotificacion guardada = repositorio.save(new PoliticaNotificacion(null,
                "Aviso SMS", 2, CanalNotificacion.SMS, 2, true));

        assertNotNull(guardada.getId());
        assertEquals(guardada, repositorio.findById(guardada.getId()).orElseThrow());
        assertEquals(2, repositorio.findAll().size());
        assertTrue(repositorio.findById(null).isEmpty());
        assertTrue(repositorio.findById(999L).isEmpty());
    }

    @Test
    void guardarConIdentificadorActualizaLaSecuenciaYReemplazaLaPolitica() {
        PoliticaNotificacion existente = repositorio.findById(1L).orElseThrow();
        existente.setDiasAntelacion(5);
        existente.setNombre("Política actualizada");
        repositorio.save(existente);
        PoliticaNotificacion nueva = repositorio.save(new PoliticaNotificacion(20L, "Otra", 3,
                CanalNotificacion.PUSH, 4, false));

        assertEquals(20L, nueva.getId());
        assertEquals("Política actualizada", repositorio.findById(1L).orElseThrow().getNombre());
        assertEquals(5, repositorio.findById(1L).orElseThrow().getDiasAntelacion());
        assertEquals(21L, repositorio.save(new PoliticaNotificacion()).getId());
    }

    @Test
    void findActivaDevuelveVacioSiNoHayNingunaActiva() {
        for (PoliticaNotificacion politica : repositorio.findAll()) {
            politica.setActiva(false);
            repositorio.save(politica);
        }

        assertTrue(repositorio.findActiva().isEmpty());
        assertFalse(repositorio.findAll().get(0).getActiva());
    }

    @Test
    void rechazaPoliticasNulas() {
        assertThrows(IllegalArgumentException.class, () -> repositorio.save(null));
    }
}
